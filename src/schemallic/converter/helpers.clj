(ns schemallic.converter.helpers
  (:require
   [schema.core :as s]
   [schemallic.types.malli :refer [MalliObject MalliPrimitiveKeywords]]
   [schemallic.types.schema :refer [SchemaObject]]))

(s/defn malli-schema? :- s/Bool
  "True if the value is already a Malli schema (vector starting with a keyword)."
  [malli :- MalliObject]
  (and (vector? malli)
       (keyword? (first malli))))

(s/defn map-of-schema? :- s/Bool
  "True if schema represents a map-of pattern: {KeySchema ValueSchema}"
  [schema :- SchemaObject]
  (and (map? schema)
       (= 1 (count schema))
       (not (keyword? (ffirst schema)))))

(s/defn wrap-bare-type? :- s/Bool
  "True if the converted result should be wrapped in a vector."
  [schema :- SchemaObject
   malli :- MalliObject]
  (and (keyword? malli)
       (not (and (keyword? schema)
                 (MalliPrimitiveKeywords schema)))))