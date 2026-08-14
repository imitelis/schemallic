(ns ^:no-doc schemallic.generator.key
  "Random keyword generation for schemas and EDN values.

   Produces random-key and distinct-random-keys (guaranteeing n unique keys
   despite the finite key space) plus maybe-optional-key for optional schema
   entries. Every fn accepts an optional java.util.Random so generation is
   seedable and deterministic for tests."
  (:require
   [clojure.string :refer [join]]
   [schema.core :as s])
  (:import
   [java.util Random]))

(s/defn random-key :- s/Keyword
  "Generates a random keyword of length 4-7, chosen equally likely.
   First character is always a letter; subsequent characters can be letters or digits.

   The optional rng (a java.util.Random) makes generation deterministic
   for testing; the no-arg arity seeds a fresh Random."
  ([]
   (random-key (Random.)))
  ([^Random rng :- s/Any]
   (let [len (+ 4 (.nextInt rng 4))
         lead-chars (mapv char (range (int \a) (inc (int \z))))
         other-chars (into lead-chars
                           (map char (range (int \0) (inc (int \9)))))
         parts (cons (nth lead-chars (.nextInt rng (count lead-chars)))
                     (repeatedly (dec len)
                                 #(nth other-chars (.nextInt rng (count other-chars)))))]
     (keyword (join parts)))))

(s/defn distinct-random-keys :- [s/Keyword]
  "Generates n distinct random keywords. random-key draws from a large but
   finite space, so raw batches can collide and collapse the map below the
   requested key count; this guarantees n unique keys.

   The optional rng (a java.util.Random) makes generation deterministic
   for testing; the no-arg arity seeds a fresh Random."
  ([n :- s/Int]
   (distinct-random-keys n (Random.)))
  ([n :- s/Int
    rng :- s/Any]
   (loop [acc #{}]
     (if (>= (count acc) n)
       (vec acc)
       (recur (conj acc (random-key rng)))))))

(s/defn maybe-optional-key :- (s/cond-pre s/Keyword s/optional-key)
  "Wraps a key as optional 30% of the time. Returns nil if the input is nil.

   The optional rng (a java.util.Random) makes the optionality deterministic
   for testing; the no-arg arity seeds a fresh Random."
  ([sch-key :- (s/maybe s/Keyword)]
   (maybe-optional-key sch-key (Random.)))
  ([sch-key :- (s/maybe s/Keyword)
    ^Random rng :- s/Any]
   (when-not (nil? sch-key)
     (if (< (.nextDouble rng) 0.3)
       (s/optional-key sch-key)
       sch-key))))
