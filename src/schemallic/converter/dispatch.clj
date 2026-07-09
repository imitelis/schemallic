(ns schemallic.converter.dispatch
  (:require
   [schema.core :as s]
   [schemallic.checks.schema :refer [raw-function? single-element-set?
                                     valid-schema-vector?]]
   [schemallic.transforms.schema :refer [primitive->type]]
   [schemallic.types.malli :refer [MObject]]
   [schemallic.types.schema :refer [SObject]])
  (:import
   [java.util.regex Pattern]
   [schema.core ConditionalSchema CondPre Constrained
    EnumSchema EqSchema Maybe OptionalKey Predicate]))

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

(s/defn resolve-type :- s/Keyword
  "Determines the Schema type tag for the given value.
   This is the single source of truth for type dispatch in the converter.
   
   Ordering principle: most specific / schema-wrapper types first (Predicate, Constrained),
   then optional wrappers (Maybe, Conditional), then bare functions & regexes,
   followed by collections (Set, Vector, Map), and finally literal fallbacks.
   This ensures wrapped or nested schemas are detected correctly before generic checks."
  [s :- SObject]
  (cond
    (malli-schema? s)               :malli
    (primitive->type s)             :primitive
    (instance? Predicate s)         :predicate
    (instance? CondPre s)           :cond-pre
    (instance? Constrained s)       :constrained
    (instance? EqSchema s)          :eq
    (instance? EnumSchema s)        :enum
    (instance? Maybe s)             :maybe
    (instance? ConditionalSchema s) :conditional
    (raw-function? s)               :fn
    (instance? Pattern s)           :re
    (single-element-set? s)         :set
    (valid-schema-vector? s)        :vector
    (map-of-schema? s)              :map-of
    (map? s)                        :map
    :else                           :fallback))
