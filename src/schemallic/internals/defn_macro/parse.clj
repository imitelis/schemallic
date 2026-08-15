(ns ^:no-doc schemallic.internals.defn-macro.parse
  "Defn-macro argument parsing.

   Parses arg vectors into typed specs, splits return type and docstring
   from the arity bodies, and normalizes arities for the macro."
  (:require
   [schema.core :as s]
   [schemallic.checks.base :refer [destructuring-form?]]
   [schemallic.internals.defn-macro.form :refer [normalize-arities-form]]
   [schemallic.types.schema :refer [DefnArgs SLiteralMap STypedArg]]))

(s/defn parse-args-type :- [STypedArg]
  "Parse typed arguments from vector like [x :- s/Int y :- s/Str].
   Supports destructuring forms: {:keys [a] :as m} :- Schema, [x y] :- Schema.
   Supports rest args with destructuring: & {:keys [a]} :- Schema."
  [arg-vec :- [SLiteralMap]]
  (loop [remain arg-vec
         specs []]
    (cond
      ;; & rest marker: handle rest arg (checked before the count guard so a
      ;; trailing unannotated rest arg like [x :- s/Int & xs] is not dropped)
      (= (first remain) '&)
      (let [after-rest (rest remain)]
        (cond
          ;; & destructuring-form :- schema
          (and (>= (count after-rest) 3)
               (destructuring-form? (first after-rest))
               (= (second after-rest) :-))
          (let [rest-form (first after-rest)
                rest-schema (nth after-rest 2)
                tail (drop 3 after-rest)]
            (recur tail (conj specs {:rest true
                                     :destructuring rest-form
                                     :temp-sym (gensym "rest__")
                                     :schema rest-schema})))

          ;; & sym :- schema
          (and (>= (count after-rest) 3)
               (symbol? (first after-rest))
               (= (second after-rest) :-))
          (let [rest-sym (first after-rest)
                rest-schema (nth after-rest 2)
                tail (drop 3 after-rest)]
            (recur tail (conj specs {:rest true
                                     :sym rest-sym
                                     :schema rest-schema})))

          ;; & sym (no annotation)
          (and (>= (count after-rest) 1)
               (symbol? (first after-rest)))
          (let [rest-sym (first after-rest)
                tail (rest after-rest)]
            (recur tail (conj specs {:rest true
                                     :sym rest-sym})))

          ;; & destructuring-form (no annotation)
          (and (>= (count after-rest) 1)
               (destructuring-form? (first after-rest)))
          (let [rest-form (first after-rest)
                tail (rest after-rest)]
            (recur tail (conj specs {:rest true
                                     :destructuring rest-form
                                     :temp-sym (gensym "rest__")})))

          :else
          (recur after-rest specs)))

      ;; Done: fewer than 3 elements left
      (< (count remain) 3)
      specs

      ;; Standard triple: first-element :- schema
      (= (second remain) :-)
      (let [arg-form (first remain)
            schema   (nth remain 2)
            tail     (drop 3 remain)]
        (if (destructuring-form? arg-form)
          ;; Destructured arg: map or vector binding
          (recur tail (conj specs {:destructuring arg-form
                                   :temp-sym      (gensym "arg__")
                                   :schema        schema}))
          ;; Simple arg: symbol binding
          (recur tail (conj specs {:sym    arg-form
                                   :schema schema}))))

      ;; No :- after first element: skip with warning
      :else
      (let [arg-form (first remain)]
        (when (or (symbol? arg-form) (map? arg-form) (vector? arg-form))
          (binding [*out* *err*]
            (println "Warning: arg" (pr-str arg-form) "missing :- type annotation, skipping")))
        (recur (rest remain) specs)))))

(s/defn parse-return-type :- [(s/maybe SLiteralMap) [SLiteralMap]]
  "Parse return type annotation and separate it from function forms.
   Now handles optional docstring.

   Examples:
   (parse-return-type '(:- s/Int [x] (+ x 1)))
   ;; => [s/Int '([x] (+ x 1))]

   (parse-return-type '(:- s/Int \"Adds one\" [x] (+ x 1)))
   ;; => [s/Int '(\"Adds one\" [x] (+ x 1))]

   (parse-return-type '(\"Just a docstring\" [x] (+ x 1)))
   ;; => [nil '(\"Just a docstring\" [x] (+ x 1))]"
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

   Handles all supported shapes:
   - (defn name [args] body...)                          ; plain
   - (defn name \"docstring\" [args] body...)            ; with docstring
   - (defn name :- Ret [args] body...)                   ; typed return
   - (defn name :- Ret \"docstring\" [args] body...)     ; typed + docstring
   - (defn name :- Ret ([args1] body1) ([args2] body2))  ; multi-arity
   - (defn name \"docstring\" ([args1] body1) ([args2] body2))

   Returns one map with :name, :sym-meta, :doc, :return-type and normalized
   :arities. Each arity carries its parsed :specs so the macro never re-parses."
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
