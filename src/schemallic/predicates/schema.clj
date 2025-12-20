(ns schemallic.predicates.schema
  (:require
   [schema.core :as s]
   [schemallic.types.schema :refer [SchemaObject]])
  (:import
   [java.util.regex Pattern]))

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