(ns schemallic.predicates.malli
  (:require
   [schema.core :as s]))

(declare literal-collection?)

(s/defn literal-value?
  "Check if a value is a literal EDN value (string, number, boolean, keyword, symbol, nil)
   or a nested literal collection. Rejects anything that is a Schema object."
  [x]
  (and (not (s/Schema x))
       (or (string? x)
           (number? x)
           (boolean? x)
           (keyword? x)
           (symbol? x)
           (nil? x)
           (and (coll? x) (literal-collection? x)))))

(s/defn literal-collection?
  "Check if a collection contains only literal EDN values, no Schema objects.
   Allows nested literal collections. Used to determine if collections should
   be converted to equality predicates."
  [coll]
  (every? literal-value? (if (map? coll) (vals coll) coll)))

(s/defn malli-schema?
  "Detect if a symbol is a Malli schema."
  [sym]
  (and (symbol? sym)
       (or (.startsWith (str sym) "m/")
           (.contains (str sym) "malli"))))