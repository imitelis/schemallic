(ns schemallic.internals.defn-macro.parse
  (:require
   [schema.core :as s]
   [schemallic.checks.base :refer [destructuring-form?]]
   [schemallic.types.schema :refer [SLiteralMap STypedArg]]))

(s/defn parse-args-type :- [STypedArg]
  "Parse typed arguments from vector like [x :- s/Int y :- s/Str].
   Supports destructuring forms: {:keys [a] :as m} :- Schema, [x y] :- Schema.
   Rest args with destructuring (e.g. & {:keys [...]} :- Schema) are detected
   and a warning is emitted (not yet supported)."
  [arg-vec :- [SLiteralMap]]
  (loop [remain arg-vec
         specs []]
    (cond
      ;; Done: fewer than 3 elements left
      (< (count remain) 3)
      specs

      ;; & rest marker: skip and continue
      (= (first remain) '&)
      (let [after-rest (rest remain)]
        (cond
          ;; & destructuring-form :- schema — not yet supported, warn and skip
          (and (>= (count after-rest) 3)
               (destructuring-form? (first after-rest))
               (= (second after-rest) :-))
          (do (binding [*out* *err*]
                (println "Warning: rest arg with destructuring not yet supported, skipping:"
                         (pr-str (take 3 after-rest))))
              (recur (drop 3 after-rest) specs))

          ;; & sym :- schema or & sym (no annotation) — skip & and handle normally
          :else
          (recur after-rest specs)))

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
