(ns ^:no-doc schemallic.error.conversion
  "Internal conversion error handling.

   Provides dynamic context tracking and rich error reporting for the
   Schema-to-Malli conversion pipeline. Not intended for direct use;
   public error API is in schemallic.error.core."
  (:require
    [schema.core :as s]))

(def ^:dynamic *conversion-path*
  "Current path in the schema tree during conversion. Vector of keys/indices
   representing the location of the sub-schema being converted. Used to
   enrich conversion errors with precise location information."
  [])

(def ^:dynamic *conversion-original-form*
  "Original user form (from macro metadata) for the schema being converted.
   Set by the converter entry point when macro metadata is available."
  nil)

(def ^:dynamic *conversion-stage*
  "Current conversion stage: :dispatch, :handler, :transform, :post-process."
  :unknown)

(defn with-conversion-context
  "Evaluate body with extended conversion path. Returns body's value.
   Used by handlers to track location in schema tree."
  [path-segment body]
  (binding [*conversion-path* (conj *conversion-path* path-segment)]
    body))

(s/defn raise-conversion-error :- nil
  "Raise a conversion error enriched with current path, stage, and original form.
   Never returns."
  [code :- s/Keyword
   msg :- s/Str
   opts :- {s/Keyword s/Any}]
  (let [{:keys [schema cause explicit-type]} opts
        schema-type (or explicit-type (type schema))
        ctx {:schema schema
             :type schema-type
             :schema-type schema-type
             :schema-class (str schema-type)
             :stage *conversion-stage*
             :path (vec *conversion-path*)
             :original-form *conversion-original-form*
             :timestamp (java.time.Instant/now)
             :message msg}]
    (throw (ex-info msg (assoc ctx :code code) cause))))