(ns schemallic.converter.helpers
  (:require
   [schema.core :as s]
   [schemallic.types.malli :refer [MObject MPrimitives]]
   [schemallic.types.schema :refer [SObject]]))

(s/defn malli-schema? :- s/Bool
  "True if the value is already a Malli schema (vector starting with a keyword)."
  [malli :- MObject]
  (and (vector? malli)
       (keyword? (first malli))))

(s/defn map-of-schema? :- s/Bool
  "True if schema represents a map-of pattern: {KeySchema ValueSchema}"
  [schema :- SObject]
  (and (map? schema)
       (= 1 (count schema))
       (not (keyword? (ffirst schema)))))

(s/defn wrap-bare-type? :- s/Bool
  "True if the converted result should be wrapped in a vector."
  [schema :- SObject
   malli :- MObject]
  (and (keyword? malli)
       (not (and (keyword? schema)
                 (MPrimitives schema)))))
