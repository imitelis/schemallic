(ns schemallic.generator.key
  (:require
   [clojure.string :refer [join]]
   [schema.core :as s]))

(s/defn random-key :- s/Keyword
  "Generates a random keyword of length 1–7, chosen equally likely.
   First character is always a letter; subsequent characters can be letters or digits"
  []
  (let [len (rand-nth (range 1 8))
        letters (map char (range (int \a) (inc (int \z))))
        other-chars (concat letters
                            (map char (range (int \0) (inc (int \9)))))
        chars (cons (rand-nth letters)
                    (repeatedly (dec len) #(rand-nth other-chars)))]
    (keyword (join chars))))

(s/defn maybe-optional-key :- s/Schema
  "Wraps a key as optional 30% of the time"
  [key :- s/Keyword]
  (if (< (rand) 0.3)
    (s/optional-key key)
    key))