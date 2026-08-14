(ns ^:no-doc schemallic.comparator.schema
  "Predicates that recognize Malli schema shapes.

   Well-formedness checks for [:re ...], [:enum ...], and [:map ...] vector
   forms, used by the comparator dispatchers to pick the right comparison."
  (:require
   [schema.core :as s]
   [schemallic.types.malli :refer [MObject]]))

(s/defn regex-schema? :- s/Bool
  "Checks if schema is a well-formed Malli regex schema [:re pattern]"
  [m :- MObject]
  (and (vector? m)
       (= :re (first m))
       (= 2 (count m))))

(s/defn enum-schema? :- s/Bool
  "Checks if schema is a well-formed Malli enum schema [:enum value1 value2 ...]"
  [m :- MObject]
  (and (vector? m)
       (= :enum (first m))
       (> (count m) 1)))

(s/defn map-schema? :- s/Bool
  "Checks if schema is a Malli map schema [:map key-value-pairs...]"
  [m :- MObject]
  (and (vector? m) (= :map (first m))))
