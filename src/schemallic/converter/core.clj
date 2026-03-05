(ns schemallic.converter.core
  (:require
   [schema.core :as s]
   [schemallic.converter.handlers :refer [handle-cond-pre handle-conditional
                                          handle-constrained handle-enum
                                          handle-eq handle-fn handle-map
                                          handle-map-of handle-maybe
                                          handle-pred handle-re handle-set
                                          handle-vector]]
   [schemallic.converter.helpers :refer [bare-function? malli-schema?
                                         map-of-schema? single-element-set?
                                         valid-schema-vector?]]
   [schemallic.transform.malli :refer [literal->malli]]
   [schemallic.transform.schema :refer [schema->type]]
   [schemallic.types.malli :refer [MalliObject MalliPrimitiveKeywords]]
   [schemallic.types.schema :refer [SchemaObject]])
  (:import
   [java.util.regex Pattern]
   [schema.core
    ConditionalSchema
    CondPre
    Constrained
    EnumSchema
    EqSchema
    Maybe
    Predicate]))

(s/defn s->m :- MalliObject
  "Converts Schema objects to their Malli equivalents using pattern matching
   Handles primitive types, composite structures, and falls back to literal conversion
   
   Ordering principle: most specific / schema-wrapper types first (Predicate, Constrained),
   then optional wrappers (Maybe, Conditional), then bare functions & regexes,
   followed by collections (Set, Vector, Map), and finally literal fallbacks.
   This ensures wrapped or nested schemas are converted correctly before generic checks."
  [s :- SchemaObject]
  (cond
    ;; Return malli schema as it is
    (malli-schema? s)                  s

    ;; Schema primitives unto malli keywords
    (schema->type s)                   (schema->type s)

    ;; Schema wrapper types
    (instance? Predicate s)            (handle-pred s)
    (instance? CondPre s)              (handle-cond-pre s s->m)
    (instance? Constrained s)          (handle-constrained s s->m)
    (instance? EqSchema s)             (handle-eq s)
    (instance? EnumSchema s)           (handle-enum s)
    (instance? Maybe s)                (handle-maybe s s->m)
    (instance? ConditionalSchema s)    (handle-conditional s s->m)

    ;; Bare types
    (bare-function? s)                 (handle-fn s)
    (instance? Pattern s)              (handle-re s)

    ;; Collections
    (single-element-set? s)            (handle-set s s->m)
    (valid-schema-vector? s)           (handle-vector s s->m)
    (map-of-schema? s)                 (handle-map-of s s->m)
    (map? s)                           (handle-map s s->m)

    ;; Fallback
    :else (literal->malli s)))

(s/defn schema->malli :- MalliObject
  "Converts a Schema object to its equivalent Malli schema representation
   Wraps bare types in vectors and provides detailed error information on failure"
  [s :- SchemaObject]
  (try
    (let [m (s->m s)]
      (if (and (keyword? m)
               (not (vector? m))
               (not (map? m))
               (not (and (keyword? s)
                         (MalliPrimitiveKeywords s))))
        [m]
        m))
    (catch Exception e
      (throw (ex-info "Schema conversion failed"
                      {:schema s :error (.getMessage e)}
                      e)))))