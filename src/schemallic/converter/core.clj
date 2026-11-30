(ns ^:no-doc schemallic.converter.core
  "Schema-to-Malli conversion pipeline.

   The `s->m` multimethod dispatches on `resolve-type` to the per-shape handlers
   in `converter.handlers`; `schema->malli` wraps it with error reporting, and
   `default-converter` installs the reusable implementation. The shape catalog
   and its ordering live in `converter.dispatch/handlers`."
  (:require
   [schema.core :as s]
   [schemallic.converter.cache :as cache]
   [schemallic.converter.dispatch :refer [resolve-type]]
   [schemallic.converter.handlers :refer [handle-both* handle-cond-pre*
                                          handle-conditional*
                                          handle-constrained* handle-either*
                                          handle-enum* handle-eq* handle-fn*
                                          handle-fn-schema* handle-fn-schema-vector*
                                          handle-map* handle-map-of*
                                          handle-maybe* handle-pred*
                                          handle-re* handle-recursive*
                                          handle-set* handle-vector*]]
   [schemallic.converter.protocol :as p]
   [schemallic.error.trail :refer [*trail-stage* raise-trail-error]]
   [schemallic.internals.def-macro.meta :refer [apply-meta]]
   [schemallic.transforms.malli :refer [literal->malli primitives->malli]]
   [schemallic.transforms.schema :refer [primitive->type]]
   [schemallic.types.malli :refer [MObject]]
   [schemallic.types.schema :refer [SObject]]))

(defmulti s->m
  "Converts Schema objects to their Malli equivalents using multimethod dispatch.
   Dispatch is determined by `resolve-type`, which returns a keyword tag.

   Ordering principle: passthrough forms first (already-Malli, primitives), then
   primitive handlers (`Predicate`, `EqSchema`, `EnumSchema`), composition wrappers
   (`Either`, `Both`, `Maybe`, `CondPre`, `ConditionalSchema`, `Constrained`), function
   schemas (bare fns, `FnSchema`, vectors of `FnSchema`), `Recursive`, then collections
   (`Pattern`, `Set`, `Vector`, `MapOf`, `Map`), and finally literal fallbacks.
   This mirrors the category order of the handlers in `converter.handlers`."
  resolve-type
  :default :fallback)

(defmethod s->m :malli [s]       s)
(defmethod s->m :primitive [s]   (primitive->type s))
(defmethod s->m :predicate [s]   (handle-pred* s))
(defmethod s->m :eq [s]          (handle-eq* s))
(defmethod s->m :enum [s]        (handle-enum* s))
(defmethod s->m :either [s]      (handle-either* s s->m))
(defmethod s->m :both [s]        (handle-both* s s->m))
(defmethod s->m :maybe [s]       (handle-maybe* s s->m))
(defmethod s->m :cond-pre [s]    (handle-cond-pre* s s->m))
(defmethod s->m :conditional [s] (handle-conditional* s s->m))
(defmethod s->m :constrained [s] (handle-constrained* s s->m))
(defmethod s->m :fn [s]          (handle-fn* s))
(defmethod s->m :fn-schema [s]   (handle-fn-schema* s s->m))
(defmethod s->m :fn-schema-vector [s] (handle-fn-schema-vector* s s->m))
(defmethod s->m :recursive [s]   (handle-recursive* s s->m))
(defmethod s->m :re [s]          (handle-re* s))
(defmethod s->m :set [s]         (handle-set* s s->m))
(defmethod s->m :vector [s]      (handle-vector* s s->m))
(defmethod s->m :map-of [s]      (handle-map-of* s s->m))
(defmethod s->m :map [s]         (apply-meta (meta s) (handle-map* s s->m)))
(defmethod s->m :fallback [s]    (literal->malli s))

(def ^:private convert-cache (cache/new-cache))

(s/defn schema->malli :- MObject
  "Converts a Schema object to its equivalent Malli schema representation.
   Wraps `s->m` with error handling for robust conversion. Results are
   cached by schema identity (bounded), so repeat conversions of the same
   schema are free; failed conversions are never cached.

   The original form for error context is provided via the dynamic var
   `*trail-original-form*`, which is bound by the `s/def` macro expansion."
  [s :- SObject]
  (binding [*trail-stage* :dispatch]
    (try
      (cache/cached convert-cache s->m s)
      (catch Exception e
        (raise-trail-error
         :converter/failed
         (str "Schema conversion failed: " (.getMessage e))
         {:schema s :cause e :type (type s)})))))

(def default-converter
  "Default SchemallicConverter implementation wrapping the core conversion pipeline."
  (reify p/SchemallicConverter
    (convert-schema [_ s]
      (schema->malli s))
    (wrap-primitives [_ m]
      (primitives->malli m))))

;; Register the default converter for use by internals
(when (nil? @p/default-converter)
  (reset! p/default-converter default-converter))
