(ns schemallic.internals.def-macro.detect)

(defn validated-var-form?
  "Check if args represent a validated variable form: (def name :- schema value) or (def name :- schema \"docstring\" value)"
  [args]
  (and (>= (count args) 4)
       (<= (count args) 5)
       (= ':- (second args))))

(defn schema-def-form?
  "Check if args represent a schema definition form: (def name schema)"
  [args]
  (= 2 (count args)))

(defn validated-var-with-docstring?
  "Check if args represent a validated variable form with docstring: (def name :- schema \"docstring\" value)"
  [args]
  (and (= 5 (count args))
       (= ':- (second args))
       (string? (nth args 3))))

(defn regular-def-with-docstring?
  "Check if args represent a regular def with docstring: (def name \"docstring\" value)"
  [args]
  (and (= 3 (count args))
       (string? (second args))
       (not (or (map? (nth args 2))
                (vector? (nth args 2))
                (set? (nth args 2))))))

(defn schema-def-with-docstring?
  "Check if args represent a schema definition with docstring:
   (def name \"docstring\" schema)"
  [args]
  (and (= 3 (count args))
       (string? (second args))
       (or (map? (nth args 2))
           (vector? (nth args 2))
           (set? (nth args 2)))))