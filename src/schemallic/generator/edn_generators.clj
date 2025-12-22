(ns schemallic.generator.edn-generators
  (:require
   [schemallic.generator.key-generators :refer [random-key]]
   [schemallic.generator.primitive-generators :refer [random-atomic-value]]))

(defn random-edn-value
  "Generate a random EDN value, possibly nested, depth-safe."
  [depth]
  (if (<= depth 0)
    (random-atomic-value)
    (let [atomic [(random-atomic-value)]
          nested (when (> depth 1)
                   [(vec (repeatedly (rand-int 4) #(random-edn-value (dec depth))))
                    (set (repeatedly (rand-int 4) #(random-edn-value (dec depth))))
                    (into {} (repeatedly (rand-int 4)
                                         #(vector (random-key)
                                                  (random-edn-value (dec depth)))))])]
      (rand-nth (concat atomic nested)))))

(defn random-edn
  "Generate a random EDN map with keyword keys and depth-safe nested values."
  [depth]
  (if (<= depth 0)
    {}
    (into {}
          (repeatedly (+ 1 (rand-int 5))
                      #(vector (random-key)
                               (random-edn-value (dec depth)))))))
