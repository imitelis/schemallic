(ns schemallic.generator.core
  (:require
   [schema.core :as s]
   [schemallic.generator.edn-generators :refer [random-edn-value]]
   [schemallic.generator.key-generators :refer [maybe-optional-key random-key]]
   [schemallic.generator.schema-generators :refer [random-schema-value]]))

(s/defn random-schema
  "Generates a random schema map with given number of keys and depth.
   Optionally takes number of keys and depth."
  ([]
   (random-schema 5 3))
  ([num-keys]
   (random-schema num-keys 3))
  ([num-keys depth]
   (if (<= depth 0)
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
                 (random-schema-value (dec depth) random-schema)])))))))

#_(s/defn random-edn
    "Generate a random EDN map with keyword keys and depth-safe nested values.
   Optionally takes number of keys and depth."
    ([]
     (random-edn 3 3))
    ([num-keys]
     (random-edn num-keys 3))
    ([num-keys depth]
     (if (<= depth 0)
       (random-edn-value 0)
       (let [n (if (pos? num-keys)
                 (+ 1 (rand-int num-keys))
                 (+ 1 (rand-int 5)))
             ks (repeatedly n random-key)]
         (into {}
               (concat
                [[(first ks)
                  (random-edn num-keys (dec depth))]]
                (for [k (rest ks)]
                  [k (random-edn-value (dec depth))])))))))

(s/defn random-edn
  "Generate a random EDN map with keyword keys and depth-safe nested values."
  ([]
   (random-edn 3 3))
  ([num-keys]
   (random-edn num-keys 3))
  ([num-keys depth]
   (if (<= depth 0)
     (random-edn-value 0)
     (let [n (if (pos? num-keys)
               (+ 1 (rand-int num-keys))
               (+ 1 (rand-int 5)))
           ks (repeatedly n random-key)]
       (into {}
             (for [k ks]
               [k (random-edn-value (dec depth))]))))))
