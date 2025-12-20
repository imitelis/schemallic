(ns schemallic.generator.key-generators
  (:require
   [schema.core :as s]))

(s/defn random-key
  "Generates a random keyword like :k042"
  []
  (keyword (format "k%03d" (rand-int 1000))))

(s/defn maybe-optional-key
  "Wraps a key as optional 30% of the time"
  [k]
  (if (< (rand) 0.3)
    (s/optional-key k)
    k))