(ns ^:no-doc schemallic.generator.error
  "Argument validation for the random-generation API.

   Small shared helper that checks num-keys/depth are non-negative and returns
   the error map raised as :generator/invalid-args by generator.core."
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
