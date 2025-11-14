(ns schemallic.converters)

;; Converts a schema.core key to a Malli-compatible key vector.
;; Handles OptionalKey and RequiredKey, attaching metadata if present.
(defn convert-key-with-meta
  [k malli-val field-meta]
  (let [optional? (:optional (meta k))]
    (cond
      optional? [(keyword k) {:optional true} malli-val]
      :else [k (if (seq field-meta) [malli-val field-meta] malli-val)])))
