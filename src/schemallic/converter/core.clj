(ns schemallic.converter.core
  (:require
   [schema.core :as s]
   [schemallic.checks.schema :refer [raw-function? single-element-set?
                                     valid-schema-vector?]]
   [schemallic.converter.handlers :refer [handle-cond-pre* handle-conditional*
                                          handle-constrained* handle-enum*
                                          handle-eq* handle-fn* handle-map*
                                          handle-map-of* handle-maybe*
                                          handle-pred* handle-re*
                                          handle-set* handle-vector*]]
   [schemallic.converter.shapes :refer [malli-schema? map-of-schema?]]
   [schemallic.internals.def-macro.meta :refer [apply-meta]]
   [schemallic.protocol :as p]
   [schemallic.transforms.malli :refer [literal->malli primitives->malli]]
   [schemallic.transforms.schema :refer [primitive->type]]
   [schemallic.types.malli :refer [MObject]]
   [schemallic.types.schema :refer [SObject]])
  (:import
   [java.util.regex Pattern]
   [schema.core ConditionalSchema CondPre Constrained
    EnumSchema EqSchema Maybe Predicate]))

(s/defn s->m :- MObject
  "Converts Schema objects to their Malli equivalents using pattern matching
   Handles primitive types, composite structures, and falls back to literal conversion
   
   Ordering principle: most specific / schema-wrapper types first (Predicate, Constrained),
   then optional wrappers (Maybe, Conditional), then bare functions & regexes,
   followed by collections (Set, Vector, Map), and finally literal fallbacks.
   This ensures wrapped or nested schemas are converted correctly before generic checks."
  [s :- SObject]
  (cond
    ;; Return malli schema as it is
    (malli-schema? s)               s

    ;; Schema primitives unto malli keywords
    (primitive->type s)             (primitive->type s)

    ;; Schema wrapper types
    (instance? Predicate s)         (handle-pred* s)
    (instance? CondPre s)           (handle-cond-pre* s s->m)
    (instance? Constrained s)       (handle-constrained* s s->m)
    (instance? EqSchema s)          (handle-eq* s)
    (instance? EnumSchema s)        (handle-enum* s)
    (instance? Maybe s)             (handle-maybe* s s->m)
    (instance? ConditionalSchema s) (handle-conditional* s s->m)

    ;; Bare types
    (raw-function? s)               (handle-fn* s)
    (instance? Pattern s)           (handle-re* s)

    ;; Collections
    (single-element-set? s)         (handle-set* s s->m)
    (valid-schema-vector? s)        (handle-vector* s s->m)
    (map-of-schema? s)              (handle-map-of* s s->m)
    (map? s)                        (apply-meta (meta s) (handle-map* s s->m))

    ;; Fallback
    :else (literal->malli s)))

(s/defn schema->malli :- MObject
  "Converts a Schema object to its equivalent Malli schema representation.
   Wraps s->m with error handling for robust conversion."
  [s :- SObject]
  (try
    (s->m s)
    (catch Exception e
      (throw (ex-info (str "Schema conversion failed: " (.getMessage e))
                      {:schema s :type (type s)}
                      e)))))

(s/defn data->malli :- MObject
  "Converts raw data to a Malli schema form with [:= val] constraints.

   {:id 99, :name \"Alice\"} -> [:map [:id [:= 99]] [:name [:= \"Alice\"]]]
   [1 2 3]                   -> [:tuple [:= 1] [:= 2] [:= 3]]
   #{:a :b}                   -> [:set {:min 2 :max 2} [:enum :a :b]]

   Useful for converting seed data into constraints for schema patching."
  [data :- SObject]
  (cond
    ;; map        -> [:map [k constraint] ...], recurse into values
    (map? data)
    (into [:map {:closed true}] (map (fn [[k v]] [k (data->malli v)]) data))

    ;; sequential -> [:tuple constraint ...], one per element
    ;; covers vectors, lists, lazy seqs, and other seq types
    (sequential? data)
    (into [:tuple] (map data->malli data))

    ;; set        -> [:set {:min n :max n} [:enum vals...]]
    (set? data)
    (let [elems (seq data)
          n (count elems)]
      [:set {:min n :max n}
       (if (= 1 n) [:= (first elems)] (into [:enum] elems))])

    ;; nil        -> [:nil] (Malli rejects [:= nil])
    (nil? data)
    [:nil]

    ;; scalar     -> [:= val]
    :else
    [:= data]))

(def default-converter
  "Default SchemaConverter implementation wrapping the core conversion pipeline."
  (reify p/SchemaConverter
    (convert-schema [_ s]
      (schema->malli s))
    (wrap-primitives [_ m]
      (primitives->malli m))))

;; Register the default converter for use by internals
(reset! p/default-converter default-converter)
