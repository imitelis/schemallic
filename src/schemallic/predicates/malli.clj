(ns schemallic.predicates.malli
  (:require
   [schema.core :as s]))

(s/defn literal-collection? [coll]
  "Check if collection contains only literal EDN values, no Schema objects.
     
   Allows nested literal collections, but rejects anything that is a Schema object.
   Used to determine if collections should be converted to equality predicates."
  (letfn [(literal-value? [x]
            (and (not (s/Schema x))
                 (or (string? x)
                     (number? x)
                     (boolean? x)
                     (keyword? x)
                     (symbol? x)
                     (nil? x)
                     (and (coll? x) (literal-collection? x)))))]
    (every? literal-value? (if (map? coll) (vals coll) coll))))

(s/defn malli-schema?
  "Detect if a symbol is a Malli schema."
  [sym]
  (and (symbol? sym)
       (or (.startsWith (str sym) "m/")
           (.contains (str sym) "malli"))))