(ns ^:no-doc schemallic.error
  "Error contract for Schemallic.

   Every error thrown by the library uses `raise`, which guarantees the
   exception's ex-data is a keyword map that always contains a
   machine-readable :code plus any module-specific context keys. The
   human-readable message lives on the exception itself (ex-info message).

   (try
     ...
     (catch clojure.lang.ExceptionInfo e
       (println (:code (ex-data e)))))

   Conversion errors include rich context: :stage, :path, :original-form, :schema-type."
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

(s/defn raise :- nil
  "Throw an `ex-info` with standardized ex-data. Never returns.

   The data map always gets `:code` assoc'd in, so `(:code (ex-data e))`
   is guaranteed for every Schemallic error. `context` carries the
   module-specific keys (e.g. `{:schema s}`), and `cause` optionally
   wraps the original exception."
  ([code :- s/Keyword
    msg :- s/Str]
   (raise code msg {}))
  ([code :- s/Keyword
    msg :- s/Str
    context :- {s/Keyword s/Any}]
   (throw (ex-info msg (assoc context :code code))))
  ([code :- s/Keyword
    msg :- s/Str
    context :- {s/Keyword s/Any}
    cause :- s/Any]
   (throw (ex-info msg (assoc context :code code) cause))))
