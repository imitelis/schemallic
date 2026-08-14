(ns ^:no-doc schemallic.generator.depth
  "Nested-depth map generation for random-edn.

   Builds maps where exactly one key is forced to the requested depth (so the
   max nesting is actually reached) and the rest are weighted shallow.
   Consumed by generator.core/random-edn."
  (:require
   [schema.core :as s]
   [schemallic.generator.edn :refer [random-edn-value]]
   [schemallic.generator.key :refer [distinct-random-keys]]))

(s/defn key->depth :- s/Int
  "Determines the depth for a given key, ensuring one key
    is forced to the max depth.
   Returns [map-key depth] -- depth->random-value destructures this pair directly."
  [forced-key :- s/Keyword
   depth      :- s/Int
   map-key    :- s/Keyword]
  [map-key (if (= map-key forced-key)
             depth
             (rand-int (inc depth)))])

(s/defn depth->random-value :- s/Any
  "Generates a random value based on the depth for a given key.
   The key forced to max-depth always recurses via rand-edn, so the
   requested depth is actually reached. At depth 0, produces an atomic
   value. Other depth > 0 keys randomly mix between sub-maps via
   recursive rand-edn and collection/atomic values via random-edn-value."
  [rand-edn :- (s/=> s/Any s/Int s/Int)
   num-keys   :- s/Int
   max-depth  :- s/Int
   [map-key depth]      :- [s/Keyword s/Int]]
  [map-key (cond
             (zero? depth)      (random-edn-value 0)
             (= depth max-depth) (rand-edn num-keys (dec depth))
             :else              (if (< (rand) 0.5)
                                  (rand-edn num-keys (dec depth))
                                  (random-edn-value depth)))])

(s/defn random-depth-map :- {s/Keyword s/Any}
  "Generates a map with num-keys entries. One key gets full depth,
   others are weighted toward shallow (0-1, occasionally 2, rarely 3).
   rand-edn is called as (rand-edn num-keys depth) to generate values."
  [num-keys :- s/Int
   depth    :- s/Int
   rand-edn :- (s/=> s/Any s/Int s/Int)]
  (let [map-keys (distinct-random-keys num-keys)
        forced-key (rand-nth map-keys)
        depth-map (map (partial key->depth forced-key depth) map-keys)]
    (into {}
          (map #(depth->random-value rand-edn num-keys depth %)
               depth-map))))
