(ns schemallic.checks.malli
  (:require
   [schema.core :as s]
   [schemallic.checks.schema :refer [atomic-value? bare-function?]]
   [schemallic.types.malli :refer [MalliObject]]))

(declare literal-collection?)

(s/defn literal-value? :- s/Bool
  "Check if a value is a literal EDN value (string, number, boolean, keyword, symbol, nil)
   or a nested literal collection. Rejects anything that is a Schema object."
  [x :- MalliObject]
  (and (not (s/Schema x))
       (not (bare-function? x))
       (or (atomic-value? x)
           (and (coll? x) (literal-collection? x)))))

(s/defn literal-collection? :- s/Bool
  "Check if a collection contains only literal EDN values, no Schema objects.
   Allows nested literal collections. Used to determine if collections should
   be converted to equality predicates."
  [coll :- MalliObject]
  (every? literal-value? (if (map? coll) (vals coll) coll)))

(s/defn malli-symbol? :- s/Bool
  "Detect if a symbol is a Malli schema."
  [sym :- s/Symbol]
  (and (symbol? sym)
       (or (.startsWith (str sym) "m/")
           (.contains (str sym) "malli"))))