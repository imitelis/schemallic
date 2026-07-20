(ns schemallic.internals.def-macro.expand
  (:require
   [malli.core :as m]
   [schema.core :as s]
   [schemallic.internals.def-macro.error :refer [format-validation-error]]
   [schemallic.internals.def-macro.meta :refer [apply-meta]]
   [schemallic.internals.def-macro.registry :refer [store-schema]]
   [schemallic.protocol :as p]
   [schemallic.types.schema :refer [SObject]])
  (:import
   [clojure.lang ISeq]))

(s/defn validated-var-expansion :- ISeq
  "Generate expansion for validated variable case: 
   (def name :- schema value) or (def name :- schema \"docstring\" value)"
  ([sym :- s/Symbol
    schema :- SObject
    value :- SObject]
   (validated-var-expansion sym schema nil value))
  ([sym :- s/Symbol
    schema :- SObject
    docstring :- s/Str
    value :- SObject]
   `(let [schema# ~schema
          value# ~value
          malli-schema# (schemallic.protocol/convert schema#)]

      ;; Validate the value against the schema
      (when-not (m/validate malli-schema# value#)
        (let [explanation# (m/explain malli-schema# value#)
              err-msg# (format-validation-error '~sym schema# value# explanation#)]
          (throw (ex-info err-msg#
                          {:variable-name '~sym
                           :expected-schema schema#
                           :actual-value value#
                           :validation-explanation explanation#
                           :error-type :schema-validation-failed}))))

      ;; Create the validated def with optional docstring.
      ;; vary-meta preserves reader metadata (e.g. ^{:author "team"})
      ;; already on the symbol while adding schemallic-specific entries.
      (def ~(-> sym
                (vary-meta merge {:schemallic/validated-var true
                                  :schemallic/schema `(quote ~schema)})
                (cond-> docstring (vary-meta assoc :doc docstring)))
        ~@(when docstring [docstring])
        ~value))))

(s/defn extract-entry-metadata :- s/Any
  "Extract ^{} entry-level metadata from map entry values at MACRO TIME.

   Reader metadata on leaf symbols (like ^{:required true} s/Str) is lost once
   the symbol resolves to its runtime value (e.g. java.lang.String) because
   Class objects don't implement IObj. We extract the metadata here while the
   original symbol forms are still available, then embed it in the map's own
   ^{} under :schemallic/entry-meta, which survives eval since maps are IObj.

   At conversion time, handle-map* reads :schemallic/entry-meta from the map's
   metadata and passes it to entry->malli, which uses it as a fallback when
   (meta v) returns nil for non-IObj values.

   Container values (maps, sets) are left alone -- their metadata survives eval
   since they implement IObj, and handle-map*/entry->malli reads (meta v)
   directly for those."
  [form :- s/Any]
  (if (map? form)
    (let [form-meta (meta form)
          [clean-map entry-meta]
          (reduce-kv
           (fn [[acc-map acc-meta] k v]
             (if (or (map? v) (set? v))
               ;; containers keep their own metadata -- survives eval as IObj
               [(assoc acc-map k v) acc-meta]
               (if-let [m (not-empty (meta v))]
                 ;; non-IObj values: strip ^{} from the form and stash in entry-meta
                 [(assoc acc-map k (with-meta v nil))
                  (assoc acc-meta k m)]
                 [(assoc acc-map k v) acc-meta])))
           [{} {}]
           form)
          merged-meta (cond-> form-meta
                        (seq entry-meta) (assoc :schemallic/entry-meta entry-meta))]
      (if (seq merged-meta)
        (with-meta clean-map merged-meta)
        clean-map))
    form))

(s/defn schema-def-expansion :- ISeq
  "Generate expansion for schema definition case:
   (def name schema) or (def name \"docstring\" schema)

   Pipeline:
   1. extract-entry-metadata -- saves ^{} from leaf symbols into
      :schemallic/entry-meta (they'd vanish once resolved to Class objects)
    2. store-schema -- resolves symbol refs, converts Schema -> Malli via
       schema->malli/handle-map*, and registers the result in default-registry.
      Note: resolve-schema uses postwalk which strips map metadata, so the
      Malli form comes out bare -- no ^{:closed true} etc.
   3. apply-meta -- re-applies whatever ^{} was on the original schema value
      back onto the Malli form as map properties.

   Schema-level ^{} is accessible via (meta s) at runtime since maps are IObj.
   Entry-level ^{} on leaf symbols is handled by extract-entry-metadata above.
   Var metadata comes from alter-meta! below, not from the def form itself."
  ([sym :- s/Symbol
    schema :- SObject]
   (schema-def-expansion sym nil schema))
  ([sym :- s/Symbol
    docstring :- (s/maybe s/Str)
    schema :- SObject]
   (let [;; step 1: save ^{} from leaf symbols before they resolve to Classes
         cleaned (extract-entry-metadata schema)
         ;; keep a quoted copy of the original form for var metadata
         lit `(quote ~(if docstring (vary-meta cleaned dissoc :doc) cleaned))]
     `(let [schema-val# ~(if docstring
                           `(vary-meta ~cleaned assoc :doc ~docstring)
                           cleaned)
            ;; step 2: capture metadata BEFORE store-schema strips it
            schema-meta# (meta schema-val#)
            ;; store-schema calls resolve-schema first (postwalk strips metadata),
            ;; then schema->malli turns the Schema object into a bare Malli vector.
            raw-schema# (store-schema '~sym schema-val#)
            ;; step 3: re-apply metadata as Malli map properties
            result# (apply-meta schema-meta# raw-schema#)]

        ;; Store the original Schema object in the var (like schema.core/def does),
        ;; not the Malli form. This ensures compatibility with schema.core/defn
        ;; which expects Schema objects when building checkers.
        ;; The Malli form is still in the registry via store-schema.
        (def ~sym schema-val#)

        ;; reflect :doc from schema metadata onto the var for tooling
        (alter-meta! #'~sym merge
                     (cond-> {:schemallic/schema ~lit
                              :schemallic/malli-schema result#}
                       (some? (:doc schema-meta#)) (assoc :doc (:doc schema-meta#))))

        result#))))

(s/defn regular-def-expansion :- ISeq
  "Generate expansion for regular def: 
   (def name value) or (def name \"docstring\" value)"
  ([sym :- s/Symbol
    value :- SObject]
   (regular-def-expansion sym nil value))
  ([sym :- s/Symbol
    docstring :- s/Str
    value :- SObject]
   `(def ~(cond-> sym
            ;; If a docstring is provided, attach it to the var metadata
            docstring (with-meta (assoc (meta sym) :doc docstring)))

      ;; When present, emit the docstring in the def form to preserve standard semantics
      ~@(when docstring [docstring])
      ~value)))
