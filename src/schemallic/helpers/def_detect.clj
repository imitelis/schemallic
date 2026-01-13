(ns schemallic.helpers.def-detect)

(defn validated-var-form?
  "Check if args represent a validated variable form: (def name :- schema value)"
  [args]
  (and (= 4 (count args))
       (= ':- (second args))))

(defn schema-def-form?
  "Check if args represent a schema definition form: (def name schema)"
  [args]
  (= 2 (count args)))