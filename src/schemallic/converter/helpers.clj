(ns schemallic.converter.helpers
  (:require
   [schema.core :as s]
   [schemallic.types.malli :refer [MalliObject MalliPrimitiveKeywords]]
   [schemallic.types.schema :refer [SchemaObject]]))

(s/defn malli-schema? :- s/Bool
  "True if the value is already a Malli schema (vector starting with a keyword)."
  [mal :- MalliObject]
  (and (vector? mal)
       (keyword? (first mal))))

(s/defn map-of-schema? :- s/Bool
  "True if schema represents a map-of pattern: {KeySchema ValueSchema}"
  [sch :- SchemaObject]
  (and (map? sch)
       (= 1 (count sch))
       (not (keyword? (ffirst sch)))))

(s/defn wrap-bare-type? :- s/Bool
  "True if the converted result should be wrapped in a vector."
  [sch :- SchemaObject
   mal :- MalliObject]
  (and (keyword? mal)
       (not (and (keyword? sch)
                 (MalliPrimitiveKeywords sch)))))