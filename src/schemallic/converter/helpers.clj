(ns schemallic.converter.helpers
  (:require
   [schema.core :as s]
   [schemallic.types.malli :refer [MalliObject MalliPrimitiveKeywords]]
   [schemallic.types.schema :refer [SchemaObject]]))

(s/defn malli-schema? :- s/Bool
  "True if the value is already a Malli schema (vector starting with a keyword)."
  [s :- MalliObject]
  (and (vector? s)
       (keyword? (first s))))

(s/defn map-of-schema? :- s/Bool
  "True if schema represents a map-of pattern: {KeySchema ValueSchema}"
  [s :- SchemaObject]
  (and (map? s)
       (= 1 (count s))
       (not (keyword? (ffirst s)))))

(s/defn wrap-bare-type? :- s/Bool
  "True if the converted result should be wrapped in a vector."
  [s :- SchemaObject
   m :- MalliObject]
  (and (keyword? m)
       (not (and (keyword? s)
                 (MalliPrimitiveKeywords s)))))