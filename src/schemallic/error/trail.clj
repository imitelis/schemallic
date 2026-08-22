(ns ^:no-doc schemallic.error.trail
  "Breadcrumb-style context tracking for the definition pipeline.

   Macro expansion seeds the trail with the user's original form; the
   Schema-to-Malli converter then pushes path segments and stages as it
   walks the schema tree, so any raised error knows where it happened.
   Not intended for direct use; public error API is in schemallic.error.core."
  (:require
   [schema.core :as s]))

(def ^:dynamic *trail-path*
  "Current breadcrumb trail through the schema tree. Vector of keys/indices
   representing the location of the sub-schema being converted. Used to
   enrich errors with precise location information."
  [])

(def ^:dynamic *trail-original-form*
  "Original user form (from macro metadata) for the schema being converted.
   Seeded by s/def macro expansion before conversion begins."
  nil)

(def ^:dynamic *trail-stage*
  "Current pipeline stage: :dispatch, :handler, :transform, :post-process."
  :unknown)

(defn with-trail-context
  "Push a segment onto the breadcrumb trail while evaluating body.
   Used by handlers to track location in the schema tree."
  [path-segment body]
  (binding [*trail-path* (conj *trail-path* path-segment)]
    body))

(s/defn raise-trail-error :- nil
  "Raise an error enriched with the current trail: path, stage, and
   original form. Never returns."
  [code :- s/Keyword
   msg :- s/Str
   opts :- {s/Keyword s/Any}]
  (let [{:keys [schema cause explicit-type]} opts
        schema-type (or explicit-type (type schema))
        ctx {:schema schema
             :type schema-type
             :schema-type schema-type
             :schema-class (str schema-type)
             :stage *trail-stage*
             :path (vec *trail-path*)
             :original-form *trail-original-form*
             :timestamp (java.time.Instant/now)
             :message msg}]
    (throw (ex-info msg (assoc ctx :code code) cause))))