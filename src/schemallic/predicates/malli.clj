(ns schemallic.predicates.malli
  (:require
   [schema.core :as s]))

(s/defn pure-literal-collection? [coll]
  "Check if collection contains only literal EDN values, no Schema objects.
   Allows nested literal collections, but rejects anything that is a Schema object."
  (letfn [(literal-value? [x]
            (and (not (s/Schema x))
                 (or (string? x)
                     (number? x)
                     (boolean? x)
                     (keyword? x)
                     (symbol? x)
                     (nil? x)
                     (and (coll? x) (pure-literal-collection? x)))))]
    (every? literal-value? (if (map? coll) (vals coll) coll))))