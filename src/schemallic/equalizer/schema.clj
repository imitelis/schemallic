(ns schemallic.equalizer.schema
  (:require
   [schema.core :as s]
   [schemallic.types.malli :refer [MalliObject]]))

(s/defn regex-schema? :- s/Bool
  "Checks if schema is a Malli regex schema [:re pattern]"
  [schema :- MalliObject]
  (and (vector? schema) (= :re (first schema))))

(s/defn enum-schema? :- s/Bool
  "Checks if schema is a Malli enum schema [:enum value1 value2 ...]"
  [schema :- MalliObject]
  (and (vector? schema) (= :enum (first schema))))

(s/defn map-schema? :- s/Bool
  "Checks if schema is a Malli map schema [:map key-value-pairs...]"
  [schema :- MalliObject]
  (and (vector? schema) (= :map (first schema))))