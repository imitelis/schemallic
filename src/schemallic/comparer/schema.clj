(ns schemallic.comparer.schema
  (:require
   [schema.core :as s]
   [schemallic.types.malli :refer [MalliObject]]))

(s/defn regex-schema? :- s/Bool
  "Checks if schema is a well-formed Malli regex schema [:re pattern]"
  [mal :- MalliObject]
  (and (vector? mal)
       (= :re (first mal))
       (= 2 (count mal))))

(s/defn enum-schema? :- s/Bool
  "Checks if schema is a well-formed Malli enum schema [:enum value1 value2 ...]"
  [mal :- MalliObject]
  (and (vector? mal)
       (= :enum (first mal))
       (> (count mal) 1)))

(s/defn map-schema? :- s/Bool
  "Checks if schema is a Malli map schema [:map key-value-pairs...]"
  [mal :- MalliObject]
  (and (vector? mal) (= :map (first mal))))