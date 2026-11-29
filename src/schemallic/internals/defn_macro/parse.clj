(ns ^:no-doc schemallic.internals.defn-macro.parse
  "Defn-macro argument parsing.

   Parses arg vectors into typed specs, splits return type and docstring
   from the arity bodies, and normalizes arities for the macro."
  (:require
   [schema.core :as s]
   [schemallic.checks.base :refer [destructuring-form?]]
   [schemallic.internals.defn-macro.form :refer [normalize-arities-form]]
   [schemallic.types.schema :refer [DefnArgs SLiteralMap STypedArg]]))

(s/defn rest-arg-spec :- (s/maybe s/Any)
  "Parse the suffix after `&`, returning [remaining-args spec] or nil."
  [after-rest :- [SLiteralMap]]
  (cond
    (and (>= (count after-rest) 3)
         (destructuring-form? (first after-rest))
         (= (second after-rest) :-))
    [(drop 3 after-rest)
     {:rest true
      :destructuring (first after-rest)
      :temp-sym (gensym "rest__")
      :schema (nth after-rest 2)}]

    (and (>= (count after-rest) 3)
         (symbol? (first after-rest))
         (= (second after-rest) :-))
    [(drop 3 after-rest)
     {:rest true
      :sym (first after-rest)
      :schema (nth after-rest 2)}]

    (and (>= (count after-rest) 1)
         (symbol? (first after-rest)))
    [(rest after-rest)
     {:rest true
      :sym (first after-rest)}]

    (and (>= (count after-rest) 1)
         (destructuring-form? (first after-rest)))
    [(rest after-rest)
     {:rest true
      :destructuring (first after-rest)
      :temp-sym (gensym "rest__")}]

    :else
    nil))

(s/defn typed-arg-spec :- STypedArg
  "Build the typed-argument spec for a standard `arg :- schema` triple."
  [arg-form :- SLiteralMap
   schema :- SLiteralMap]
  (if (destructuring-form? arg-form)
    {:destructuring arg-form
     :temp-sym      (gensym "arg__")
     :schema        schema}
    {:sym    arg-form
     :schema schema}))

(s/defn parse-args-type :- [STypedArg]
  "Parse typed arguments from an annotated argument vector.

   ## Examples

   ```clojure
   [x :- s/Int y :- s/Str]
   {:keys [a] :as m} :- Schema
   [x y] :- Schema
   & {:keys [a]} :- Schema
   ```

   The first line shows plain typed arguments. The next two show map and
   vector destructuring with a schema annotation. The last shows a rest
   argument with destructuring."
  [arg-vec :- [SLiteralMap]]
  (loop [remain arg-vec
         specs []]
    (cond
      ;; & rest marker: handle rest arg (checked before the count guard so a
      ;; trailing unannotated rest arg like [x :- s/Int & xs] is not dropped)
      (= (first remain) '&)
      (let [[tail spec] (rest-arg-spec (rest remain))]
        (if spec
          (recur tail (conj specs spec))
          (recur (rest remain) specs)))

      ;; Done: fewer than 3 elements left
      (< (count remain) 3)
      specs

      ;; Standard triple: first-element :- schema
      (= (second remain) :-)
      (let [arg-form (first remain)
            schema   (nth remain 2)
            tail     (drop 3 remain)]
        (recur tail (conj specs (typed-arg-spec arg-form schema))))

      ;; No :- after first element: skip with warning
      :else
      (let [arg-form (first remain)]
        (when (or (symbol? arg-form) (map? arg-form) (vector? arg-form))
          (binding [*out* *err*]
            (println "Warning: arg" (pr-str arg-form) "missing :- type annotation, skipping")))
        (recur (rest remain) specs)))))

(s/defn parse-return-type :- [(s/maybe SLiteralMap) [SLiteralMap]]
  "Parse return type annotation and separate it from function forms.
   Now handles an optional docstring.

   ## Examples

   ```clojure
   (parse-return-type '(:- s/Int [x] (+ x 1)))
   (parse-return-type '(:- s/Int \"Adds one\" [x] (+ x 1)))
   (parse-return-type '(\"Just a docstring\" [x] (+ x 1)))
   ```

   These return `[s/Int '([x] (+ x 1))]`,
   `[s/Int '(\"Adds one\" [x] (+ x 1))]` and
   `[nil '(\"Just a docstring\" [x] (+ x 1))]`, respectively."
  [forms :- [SLiteralMap]]
  (cond
    ;; Case: (:- ReturnType "docstring" [args] body...)
    (and (>= (count forms) 3)
         (= :- (first forms))
         (string? (nth forms 2)))
    [(second forms) (drop 2 forms)]  ; Include docstring in remaining forms

    ;; Case: (:- ReturnType [args] body...)
    (and (>= (count forms) 2)
         (= :- (first forms)))
    [(second forms) (drop 2 forms)]

    ;; Case: ("docstring" [args] body...)
    (and (>= (count forms) 1)
         (string? (first forms)))
    [nil forms]  ; No return type, but keep docstring

    ;; Case: ([args] body...)
    :else
    [nil forms]))

(s/defn parse-defn-args :- DefnArgs
  "Classify and normalize the raw arg list of the schemallic defn macro.

   ## Supported shapes

   ```clojure
   (defn name [args] body...)
   (defn name \"docstring\" [args] body...)
   (defn name :- Ret [args] body...)
   (defn name :- Ret \"docstring\" [args] body...)
   (defn name :- Ret ([args1] body1) ([args2] body2))
   (defn name \"docstring\" ([args1] body1) ([args2] body2))
   ```

   These cover a plain definition, one with a docstring, a typed return, a
   typed return with a docstring, a multi-arity definition, and a multi-arity
   definition with a docstring, respectively.

   Returns one map with `:name`, `:sym-meta`, `:doc`, `:return-type` and
   normalized `:arities`. Each arity carries its parsed `:specs` so the macro
   never re-parses."
  [fn-name :- s/Symbol
   args    :- [s/Any]]
  (let [[return-type forms] (parse-return-type args)
        [docstring remaining] (if (and (seq forms) (string? (first forms)))
                                [(first forms) (rest forms)]
                                [nil forms])
        arities (mapv (fn [[arg-vec & body]]
                        {:arg-vec arg-vec
                         :specs   (parse-args-type arg-vec)
                         :body    body})
                      (normalize-arities-form remaining))]
    {:name        fn-name
     :sym-meta    (meta fn-name)
     :doc         docstring
     :return-type return-type
     :arities     arities}))
