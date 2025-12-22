(ns schemallic.generator.core
  (:require
   [schema.core :as s]
   [schemallic.generator.key-generators :refer [maybe-optional-key random-key]]
   [schemallic.generator.value-generators :refer [random-schema-value]]))

(s/defn random-schema
  "Generates a random schema map with given number of keys and depth"
  ([]
   (random-schema 5 3))
  ([num-keys]
   (random-schema num-keys 3))
  ([num-keys depth]
   (if (zero? depth)
     (random-schema-value 0 random-schema)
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
                 (random-schema-value depth random-schema)])))))))