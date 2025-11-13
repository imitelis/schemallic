(ns schemallic.converters
  (:import [schema.core OptionalKey RequiredKey]))

;; Converts a schema.core key to a Malli-compatible key vector.
;; Handles OptionalKey and RequiredKey, attaching metadata if present.
(defn convert-key-with-meta
  [k malli-val field-meta]
  (cond
    (instance? OptionalKey k)
    [(.-k ^OptionalKey k) {:optional true} malli-val]

    (instance? RequiredKey k)
    [(.-k ^RequiredKey k) malli-val]

    :else
    [k (if (seq field-meta) [malli-val field-meta] malli-val)]))
