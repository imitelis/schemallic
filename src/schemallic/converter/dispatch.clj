(ns ^:no-doc schemallic.converter.dispatch
  "Schema type dispatch for the converter.

   `resolve-type` tags a `schema.core` object with the keyword that `s->m`
   dispatches on. Ordering is critical: specific checks (`fn-schema-vector?`,
   `map-of-schema?`) must stay ahead of their generic fallbacks (`vector?`, `map?`)."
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

   Ordering principle: passthrough forms first (already-Malli, primitives), then
   primitive handlers (`Predicate`, `EqSchema`, `EnumSchema`), composition wrappers
   (`Either`, `Both`, `Maybe`, `CondPre`, `ConditionalSchema`, `Constrained`), function
   schemas (bare fns, `FnSchema`, vectors of `FnSchema`), `Recursive`, then collections
   (`Pattern`, `Set`, `Vector`, `MapOf`, `Map`), and finally literal fallbacks.
   Specific-before-generic checks must stay ordered: `fn-schema-vector?` precedes
   `valid-schema-vector?`, and `map-of-schema?` precedes `map?`."
  [s :- SObject]
  (cond
    (malli-schema? s)               :malli
    (primitive->type s)             :primitive
    (instance? Predicate s)         :predicate
    (instance? EqSchema s)          :eq
    (instance? EnumSchema s)        :enum
    (instance? Either s)            :either
    (instance? Both s)              :both
    (instance? Maybe s)             :maybe
    (instance? CondPre s)           :cond-pre
    (instance? ConditionalSchema s) :conditional
    (instance? Constrained s)       :constrained
    (raw-function? s)               :fn
    (instance? FnSchema s)          :fn-schema
    (fn-schema-vector? s)           :fn-schema-vector
    (instance? Recursive s)         :recursive
    (instance? Pattern s)           :re
    (single-element-set? s)         :set
    (valid-schema-vector? s)        :vector
    (map-of-schema? s)              :map-of
    (map? s)                        :map
    :else                           :fallback))
