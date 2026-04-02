(ns schemallic.checks.base
  (:require
   [schema.core :as s]
   [schemallic.checks.schema :refer [raw-function?]]
   [schemallic.types.schema :refer [SObject]]))

;; Forward declaration for recursive calls
(declare literal-collection?)

(s/def FooBar
  {:foo s/Str
   :bar s/Int})

(s/def FooBars
  {:foobars [FooBar]
   :status s/Bool})

(s/defn atomic-value? :- s/Bool
  "Returns true if value is an atomic EDN value.
   
   Atomic values include:
   - primitive types: string, integer, float, number, boolean
   - Clojure identifiers: keyword, symbol
   - other EDN atomic types: UUID, instants, sets, or nil
   
   Returns false for collections like vectors, maps, or lists."
  [v :- SObject]
  (and (not (coll? v))
       (or (string? v)
           (integer? v)
           (float? v)
           (number? v)
           (boolean? v)
           (keyword? v)
           (symbol? v)
           (uuid? v)
           (inst? v)
           (nil? v))))

(s/defn literal-value? :- s/Bool
  "Check if a value is a literal EDN value (string, number, boolean, keyword, symbol, nil)
   or a nested literal collection. Rejects anything that is a Schema object."
  [v :- s/Any]
  (and (not (s/Schema v))
       (not (raw-function? v))
       (or (atomic-value? v)
           (and (coll? v) (literal-collection? v)))))

(s/defn literal-collection? :- s/Bool
  "Check if a collection contains only literal EDN values, no Schema objects.
   Allows nested literal collections. Used to determine if collections should
   be converted to equality predicates."
  [coll :- s/Any]
  (every? literal-value? (if (map? coll) (vals coll) coll)))
