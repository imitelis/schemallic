(ns schemallic.generative.key-generators
  (:require
   [schema.core :as s]))

;; Utility functions for random Schema generators
(s/defn random-key
  []
  (keyword (format "k%03d" (rand-int 1000))))

(s/defn maybe-optional-key
  [k]
  (if (< (rand) 0.3)
    (s/optional-key k)
    k))