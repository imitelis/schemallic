(ns ^:no-doc schemallic.generator.key
  (:require
   [clojure.string :refer [join]]
   [schema.core :as s]))

(s/defn random-key :- s/Keyword
  "Generates a random keyword of length 4-7, chosen equally likely.
   First character is always a letter; subsequent characters can be letters or digits"
  []
  (let [len (rand-nth (range 4 8))
        lead-chars (map char (range (int \a) (inc (int \z))))
        other-chars (concat lead-chars
                            (map char (range (int \0) (inc (int \9)))))
        parts (cons (rand-nth lead-chars)
                    (repeatedly (dec len) #(rand-nth other-chars)))]
    (keyword (join parts))))

(s/defn distinct-random-keys :- [s/Keyword]
  "Generates n distinct random keywords. random-key draws from a large but
   finite space, so raw batches can collide and collapse the map below the
   requested key count; this guarantees n unique keys."
  [n :- s/Int]
  (loop [acc #{}]
    (if (>= (count acc) n)
      (vec acc)
      (recur (conj acc (random-key))))))

(s/defn maybe-optional-key :- (s/cond-pre s/Keyword s/optional-key)
  "Wraps a key as optional 30% of the time. Returns nil if the input is nil."
  [sch-key :- (s/maybe s/Keyword)]
  (when-not (nil? sch-key)
    (if (< (rand) 0.3)
      (s/optional-key sch-key)
      sch-key)))
