(ns ^:no-doc schemallic.converter.dispatch
  (:require
   [schema.core :as s]
   [schemallic.checks.malli :refer [malli-schema?]]
   [schemallic.checks.schema :refer [fn-schema-vector? map-of-schema?
                                     raw-function? single-element-set?
                                     valid-schema-vector?]]
   [schemallic.transforms.schema :refer [primitive->type]]
   [schemallic.types.schema :refer [SObject]])
  (:import
   [java.util.regex Pattern]
   [schema.core Both ConditionalSchema CondPre Constrained
    Either EnumSchema EqSchema FnSchema Maybe Predicate Recursive]))

(s/defn resolve-type :- s/Keyword
  "Determines the Schema type tag for the given value.
   This is the single source of truth for type dispatch in the converter.
   
   Ordering principle: most specific / schema-wrapper types first (Predicate, Constrained, Both),
   then optional wrappers (Maybe, Either, Conditional), then bare functions & regexes,
   followed by collections (Set, Vector, Map), and finally literal fallbacks.
   This ensures wrapped or nested schemas are detected correctly before generic checks."
  [s :- SObject]
  (cond
    (malli-schema? s)               :malli
    (primitive->type s)             :primitive
    (instance? Predicate s)         :predicate
    (instance? CondPre s)           :cond-pre
    (instance? Constrained s)       :constrained
    (instance? Both s)              :both
    (instance? EqSchema s)          :eq
    (instance? EnumSchema s)        :enum
    (instance? Recursive s)         :recursive
    (instance? Maybe s)             :maybe
    (instance? Either s)            :either
    (instance? ConditionalSchema s) :conditional
    (instance? FnSchema s)          :fn-schema
    (fn-schema-vector? s)           :fn-schema-vector
    (raw-function? s)               :fn
    (instance? Pattern s)           :re
    (single-element-set? s)         :set
    (valid-schema-vector? s)        :vector
    (map-of-schema? s)              :map-of
    (map? s)                        :map
    :else                           :fallback))
