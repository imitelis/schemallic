(ns schemallic.predicates.schema
  (:require
   [schema.core :as s])
  (:import
   [java.util.regex Pattern]))

(s/defn valid-vector-element? [e]
  "Checks if an element is valid for Schema vector conversion.
  Returns true for keywords, collections, regex patterns, and Schema primitives.
  Used to determine if a vector should be converted to Malli tuple or vector schema."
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