(ns schemallic.internals.defn-macro.parse
  (:require
   [schema.core :as s]
   [schemallic.types.schema :refer [SLiteralMap STypedArg]]))

(s/defn parse-args-type :- [STypedArg]
  "Parse typed arguments from vector like [x :- s/Int y :- s/Str]"
  [arg-vec :- [SLiteralMap]]
  (loop [remain arg-vec
         specs []]
    (if (< (count remain) 3)
      specs
      (let [[sym arrow schema & tail] remain]
        (cond
          (= arrow :-)
          (recur tail (conj specs {:sym sym :schema schema}))

          (= sym '&)
          (recur (drop 1 remain) specs)

          :else
          (do (when (symbol? sym)
                (binding [*out* *err*]
                  (println "Warning: arg" sym "missing :- type annotation, skipping")))
              (recur (drop 1 remain) specs)))))))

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
