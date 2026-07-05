(ns schemallic.converter.shapes
  (:require
   [schema.core :as s]
   [schemallic.types.malli :refer [MObject]]
   [schemallic.types.schema :refer [SObject]])
  (:import
   [schema.core OptionalKey]))

(s/defn malli-schema? :- s/Bool
  "True if the value is already a Malli schema (vector starting with a keyword)."
  [m :- MObject]
  (and (vector? m)
       (keyword? (first m))))

(s/defn map-of-schema? :- s/Bool
  "True if schema represents a map-of pattern: {KeySchema ValueSchema}
   Returns false for maps with optional-key entries (regular Schema maps)."
  [s :- SObject]
  (and (map? s)
       (= 1 (count s))
       (not (keyword? (ffirst s)))
       (not (instance? OptionalKey (ffirst s)))))


