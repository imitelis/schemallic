(ns schemallic.internals.def-macro.expand
  (:require
   [malli.core :as m]
   [schema.core :as s]
   [schemallic.converter.core :refer [schema->malli]]
   [schemallic.internals.def-macro.clopen :refer [maybe-apply-clopen]]
   [schemallic.internals.def-macro.error :refer [format-validation-error]]
   [schemallic.internals.def-macro.registry :refer [store-schema]]
   [schemallic.types.schema :refer [SchemaObject]])
  (:import
   [clojure.lang ISeq]))

(s/defn validated-var-expansion :- ISeq
  "Generate expansion for validated variable case: (def name :- schema value) or (def name :- schema \"docstring\" value)"
  ([name :- s/Symbol
    schema :- SchemaObject
    value :- SchemaObject]
   (validated-var-expansion name schema nil value))
  ([name :- s/Symbol
    schema :- SchemaObject
    docstring :- s/Str
    value :- SchemaObject]
   `(let [schema# ~schema
          value# ~value
          malli-schema# (schema->malli schema#)]

      ;; Validate the value against the schema
      (when-not (m/validate malli-schema# value#)
        (let [explanation# (m/explain malli-schema# value#)
              error-msg# (format-validation-error '~name schema# value# explanation#)]
          (throw (ex-info error-msg#
                          {:variable-name '~name
                           :expected-schema schema#
                           :actual-value value#
                           :validation-explanation explanation#
                           :error-type :schema-validation-failed}))))

      ;; Create the validated def with optional docstring
      (def ~(with-meta name {:schemallic/validated-var true
                             :schemallic/schema `(quote ~schema)
                             :doc docstring})
        ~@(when docstring [docstring])
        ~value))))

(s/defn schema-def-expansion :- ISeq
  "Generate expansion for schema definition case: (def name schema) or (def name \"docstring\" schema)"
  ([name :- s/Symbol
    schema :- SchemaObject]
   (schema-def-expansion name nil schema))
  ([name :- s/Symbol
    docstring :- s/Str
    schema :- SchemaObject]
   (let [lit `(quote ~schema)]
     `(let [schema-val# ~schema
            schema-meta# (meta schema-val#)
            raw-schema# (store-schema '~name schema-val#)
            result# (maybe-apply-clopen '~name raw-schema#)
            final-result# (cond-> result#
                            schema-meta# (with-meta schema-meta#))]

        ;; Attach the schemallic/schema meta to track the original schema.core form
        ;; Also include docstring in metadata if provided
        (def ~(with-meta name (cond-> {:schemallic/schema lit}
                                docstring (assoc :doc docstring)))
          ~@(when docstring [docstring])
          final-result#)

        ;; Merge any original value metadata into the var itself
        (when schema-meta#
          (alter-meta! #'~name merge schema-meta#))

        ;; Return the var
        final-result#))))

(s/defn regular-def-expansion :- ISeq
  "Generate expansion for regular def: (def name value) or (def name \"docstring\" value)"
  ([name :- s/Symbol
    schema :- SchemaObject]
   ;; Normalize to the 3-arity form so docstring handling is centralized
   (regular-def-expansion name nil schema))
  ([name :- s/Symbol
    docstring :- s/Str
    schema :- SchemaObject]
   `(def ~(cond-> name

            ;; If a docstring is provided, attach it to the var metadata
            docstring (with-meta (assoc (meta name) :doc docstring)))

      ;; When present, emit the docstring in the def form to preserve standard semantics
      ~@(when docstring [docstring])
      ~schema)))