(ns schemallic.converter.helpers
  (:require
   [schema.core :as s]
   [schemallic.types.malli :refer [MObject MPrimSet]]
   [schemallic.types.schema :refer [SObject]]))

(s/defn malli-schema? :- s/Bool
  "True if the value is already a Malli schema (vector starting with a keyword)."
  [m :- MObject]
  (and (vector? m)
       (keyword? (first m))))

(s/defn map-of-schema? :- s/Bool
  "True if schema represents a map-of pattern: {KeySchema ValueSchema}"
  [s :- SObject]
  (and (map? s)
       (= 1 (count s))
       (not (keyword? (ffirst s)))))

(s/defn wrap-bare-type? :- s/Bool
  "True if the converted result should be wrapped in a vector."
  [s :- SObject
   m :- MObject]
  (and (keyword? m)
       (not (and (keyword? s)
                 (MPrimSet s)))))
