(ns schemallic.generative.core
  (:require
   [schema.core :as s]
   [schemallic.generative.key-generators :refer [maybe-optional-key random-key]]
   [schemallic.generative.value-generators :refer [random-value]]))

;; Generate a random Schema with specified key count and depth
(s/defn random-schema
  ([]
   (random-schema 5 3))
  ([num-keys]
   (random-schema num-keys 3))
  ([num-keys depth]
   (if (zero? depth)
     (random-value 0 random-schema)
     (let [n (if (pos? num-keys)
               (+ 1 (rand-int num-keys))
               (+ 1 (rand-int 5)))
           ks (repeatedly n random-key)]
       (into {}
             (concat
              [[(maybe-optional-key (first ks))
                (random-schema num-keys (dec depth))]]
              (for [k (rest ks)]
                [(maybe-optional-key k)
                 (random-value depth random-schema)])))))))