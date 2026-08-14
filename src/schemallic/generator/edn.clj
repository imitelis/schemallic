(ns ^:no-doc schemallic.generator.edn
  "Random EDN value and map generation with depth-safety.

   Depth <= 0 yields only atomic values, depth 1 collections of atomics, and
   deeper values can nest further. Builds on generator.primitive values and
   generator.key's distinct-random-keys."
  (:require
   [schema.core :as s]
   [schemallic.generator.key :refer [distinct-random-keys random-key]]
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
    (let [size (inc (rand-int 3))
          vec-val (vec (repeatedly size random-atomic-value))
          map-val (into {} (repeatedly size #(vector (random-key) (random-atomic-value))))
          set-val (set (repeatedly size random-atomic-value))]
      (rand-nth [vec-val map-val set-val]))

    :else
    (let [gen-child #(random-edn-value (dec depth))
          size (inc (rand-int 3))
          vec-val (vec (repeatedly size gen-child))
          map-val (into {} (repeatedly size #(vector (random-key) (gen-child))))
          set-val (set (repeatedly size gen-child))]
      (rand-nth [(random-atomic-value) vec-val map-val set-val]))))

(s/defn random-edn-map :- {s/Keyword s/Any}
  "Generate a random EDN map with the specified number of keys
   and depth-safe nested values."
  ([num-keys :- s/Int]
   (random-edn-map num-keys 0))
  ([num-keys :- s/Int
    depth :- s/Int]
   (into {}
         (map (fn [k]
                [k (random-edn-value depth)])
              (distinct-random-keys num-keys)))))
