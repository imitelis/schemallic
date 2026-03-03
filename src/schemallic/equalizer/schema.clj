(ns schemallic.equalizer.schema
  (:require
   [schema.core :as s]
   [schemallic.types.malli :refer [MalliObject]]))

(s/defn regex-schema? :- s/Bool
  "Checks if schema is a well-formed Malli regex schema [:re pattern]"
  [schema :- MalliObject]
  (and (vector? schema)
       (= :re (first schema))
       (= 2 (count schema))))

(s/defn enum-schema? :- s/Bool
  "Checks if schema is a well-formed Malli enum schema [:enum value1 value2 ...]"
  [schema :- MalliObject]
  (and (vector? schema)
       (= :enum (first schema))
       (> (count schema) 1)))

(s/defn map-schema? :- s/Bool
  "Checks if schema is a Malli map schema [:map key-value-pairs...]"
  [schema :- MalliObject]
  (and (vector? schema) (= :map (first schema))))