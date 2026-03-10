(ns schemallic.generator.edn
  (:require
   [schema.core :as s]
   [schemallic.generator.key :refer [random-key]]
   [schemallic.generator.primitive :refer [random-atomic-value]]))

(s/defn random-edn-value :- s/Any
  "Generate a random EDN value, depth-safe.
   - depth <= 0: only atomic values
   - depth == 1: only collections of atomic values
   - depth > 1: collections can contain nested collections"
  [depth :- s/Int]
  (cond
    (<= depth 0)
    (random-atomic-value)

    (= depth 1)
    (random-atomic-value)

    :else
    (let [gen-child #(random-edn-value (dec depth))
          n (inc (rand-int 3))
          vec-val (vec (repeatedly n gen-child))
          map-val (into {} (repeatedly n #(vector (random-key) (gen-child))))
          set-val (set (repeatedly n random-atomic-value))]
      (rand-nth [(random-atomic-value) vec-val map-val set-val]))))
