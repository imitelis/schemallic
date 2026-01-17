(ns schemallic.validators.schema
  (:require
   [schema.core :as s]
   [schemallic.types.schema :refer [SchemaObject]])
  (:import
   [java.util.regex Pattern]))

(s/defn atomic-value? :- s/Bool
  "Returns true if `v` is an atomic EDN value.
   
   Atomic values include:
   - primitive types: string, integer, float, number, boolean
   - Clojure identifiers: keyword, symbol
   - other EDN atomic types: UUID, instants, sets, or nil
   
   Returns false for collections like vectors, maps, or lists."
  [v :- SchemaObject]
  (or (string? v)
      (integer? v)
      (float? v)
      (number? v)
      (boolean? v)
      (keyword? v)
      (symbol? v)
      (uuid? v)
      (inst? v)
      (set? v)
      (nil? v)))

(s/defn valid-element? :- s/Bool
  "Checks if an element is valid for Schema vector conversion.
   
   Returns true for keywords, collections, regex patterns, and Schema primitives.
   Used to determine if a vector should be converted to Malli tuple or vector schema."
  [e :- SchemaObject]
  (or (keyword? e)
      (vector? e)
      (map? e)
      (instance? Pattern e)
      (symbol? e)
      (= e s/Str)
      (= e s/Int)
      (= e s/Num)
      (= e s/Bool)
      (= e s/Uuid)
      (= e s/Keyword)))