(ns schemallic.converter.core
  (:require
   [schema.core :as s]
   [schemallic.converter.handlers :refer [handle-cond-pre handle-conditional
                                          handle-constrained handle-enum
                                          handle-eq handle-fn handle-map
                                          handle-map-of handle-maybe
                                          handle-pred handle-re handle-set
                                          handle-vector]]
   [schemallic.transformers.malli :refer [literal->malli]]
   [schemallic.transformers.schema :refer [schema->type]]
   [schemallic.types.malli :refer [MalliObject MalliPrimitiveKeywords]]
   [schemallic.types.schema :refer [SchemaObject]]
   [schemallic.validators.schema :refer [valid-element?]])
  (:import
   [java.util.regex Pattern]
   [schema.core
    ConditionalSchema
    CondPre
    Constrained
    EnumSchema
    EqSchema
    Maybe
    Predicate
    Schema]))

(s/defn s->m :- MalliObject
  "Converts Schema objects to their Malli equivalents using pattern matching
   Handles primitive types, composite structures, and falls back to literal conversion
   
   Ordering principle: most specific / schema-wrapper types first (Predicate, Constrained),
   then optional wrappers (Maybe, Conditional), then bare functions & regexes,
   followed by collections (Set, Vector, Map), and finally literal fallbacks.
   This ensures wrapped or nested schemas are converted correctly before generic checks."
  [s :- SchemaObject]
  (or
   ;; === Malli schemas ===
   ;; Return malli schema as it is
   (when (and (vector? s) (keyword? (first s)))
     s)

   ;; === Primitive types ===
   ;; clojure.spec type
   (schema->type s)
   (cond
     ;; === Predicate type ===
     ;; Schema predicates
     (instance? Predicate s)
     (handle-pred s)

     ;; === Conditional pre schemas ===
     (instance? CondPre s)
     (handle-cond-pre s->m s)

     ;; === Schema types ===
     ;; schema.core s/constrained
     (instance? Constrained s)
     (handle-constrained s->m s)

     ;; schema.core s/eq
     (instance? EqSchema s)
     (handle-eq s)

     ;; schema.core s/enum
     (instance? EnumSchema s)
     (handle-enum s)

     ;; schema.core s/maybe
     (instance? Maybe s)
     (handle-maybe s->m s)

     ;; schema.core s/conditional
     (instance? ConditionalSchema s)
     (handle-conditional s->m s)

     ;; === Function types ===
     ;; Function predicates
     (and (fn? s) (not (instance? Schema s)))
     (handle-fn s)

     ;; Regex patterns
     (instance? Pattern s)
     (handle-re s)

     ;; === Collection types ===
     ;; Single-element set -> treat as general set type
     (and (set? s) (= 1 (count s)))
     (handle-set s->m s)

     ;; Vector literal of specs -> tuple or vector
     (and (vector? s) (every? valid-element? s))
     (handle-vector s->m s)

     ;; Map with schema keys -> map-of
     (and (map? s) (= 1 (count s)) (not (keyword? (ffirst s))))
     (handle-map-of s->m s)

     ;; Map -> recursively convert values (inner values are atoms or schemas)
     (map? s)
     (handle-map s->m s)

     ;; Literal value -> convert
     :else (literal->malli s))))

(s/defn schema->malli :- MalliObject
  "Converts a Schema object to its equivalent Malli schema representation
   Wraps bare types in vectors and provides detailed error information on failure"
  [s :- SchemaObject]
  (try
    (let [m (s->m s)]
      ;; Wrap top-level bare types in vector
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