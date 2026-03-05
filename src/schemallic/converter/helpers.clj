(ns schemallic.converter.helpers
  (:require
   [schema.core :as s]
   [schemallic.types.malli :refer [MalliObject MalliPrimitiveKeywords]]
   [schemallic.types.schema :refer [SchemaObject]]
   [schemallic.validators.schema :refer [valid-element?]])
  (:import
   [schema.core Schema]))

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

(s/defn single-element-set? :- s/Bool
  "True if schema is a set with exactly one element"
  [s :- SchemaObject]
  (and (set? s) (= 1 (count s))))

(s/defn valid-schema-vector? :- s/Bool
  "True if schema is a vector where all elements are valid schema elements"
  [s :- SchemaObject]
  (and (vector? s) (every? valid-element? s)))

(s/defn bare-function? :- s/Bool
  "True if schema is a plain function (not a Schema wrapper)"
  [s :- SchemaObject]
  (and (fn? s) (not (instance? Schema s))))

(s/defn wrap-bare-type? :- s/Bool
  "True if the converted result should be wrapped in a vector."
  [s :- SchemaObject
   m :- MalliObject]
  (and (keyword? m)
       (not (and (keyword? s)
                 (MalliPrimitiveKeywords s)))))