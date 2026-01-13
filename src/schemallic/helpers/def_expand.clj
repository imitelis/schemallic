(ns schemallic.helpers.def-expand
  (:require
   [malli.core :as m]
   [schemallic.converter.core :refer [schema->malli]]
   [schemallic.helpers.def-error :refer [format-validation-error]]
   [schemallic.helpers.schema-clopen :refer [maybe-apply-clopen]]
   [schemallic.helpers.schema-registry :refer [store-schema]]))

(defn validated-var-expansion
  "Generate expansion for validated variable case: (def name :- schema value)"
  [name schema value]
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

     ;; Create the validated def
     (def ~(with-meta name {:schemallic/validated-var true
                            :schemallic/schema `(quote ~schema)})
       ~value)))

(defn schema-def-expansion
  "Generate expansion for schema definition case: (def name schema)"
  [name schema]
  (let [lit `(quote ~schema)]
    `(let [schema-val# ~schema
           schema-meta# (meta schema-val#)
           raw-schema# (store-schema '~name schema-val#)
           result# (maybe-apply-clopen '~name raw-schema#)
           final-result# (cond-> result#
                           schema-meta# (with-meta schema-meta#))]

       ;; Attach the schemallic/schema meta to track the original schema.core form
       (def ~(with-meta name {:schemallic/schema lit}) final-result#)

       ;; Merge any original value metadata into the var itself
       (when schema-meta#
         (alter-meta! #'~name merge schema-meta#))

       ;; Return the var
       final-result#)))