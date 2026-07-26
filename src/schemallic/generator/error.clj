(ns ^:no-doc schemallic.generator.error
  (:require
   [schema.core :as s]))

(s/defn validate-keys-and-depth :- (s/maybe {s/Keyword s/Any})
  "Validates that num-keys and depth are non-negative integers.
   Returns an error map if invalid, otherwise nil."
  [num-keys :- s/Int
   depth    :- s/Int]
  (when (or (neg? num-keys) (neg? depth))
    {:error "Both num-keys and depth must be non-negative integers."
     :context {:num-keys num-keys :depth depth}}))
