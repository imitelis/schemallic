(ns schemallic.generator.core
  (:require
   [clojure.test.check.generators :refer [generate]]
   [malli.generator :refer [generator]]
   [schema.core :as s]
   [schemallic.generator.edn :refer [random-edn-value]]
   [schemallic.generator.key :refer [maybe-optional-key random-key]]
   [schemallic.generator.schema :refer [random-schema-value]]))

(s/defn random-schema :- s/Schema
  "Generates a random schema map with given number of keys and depth.
   Optionally takes number of keys and depth."
  ([]
   (random-schema 5 3))
  ([num-keys :- s/Int]
   (random-schema num-keys 3))
  ([num-keys :- s/Int
    depth    :- s/Int]
   (if (<= depth 0)
     (random-schema-value 0 random-schema)
     (let [n (if (pos? num-keys)
               (inc (rand-int num-keys))
               (inc (rand-int 5)))
           ks (repeatedly n random-key)]
       (into {}
             (concat
              [[(maybe-optional-key (first ks))
                (random-schema num-keys (dec depth))]]
              (for [k (rest ks)]
                [(maybe-optional-key k)
                 (random-schema-value (dec depth) random-schema)])))))))

(s/defn random-edn :- {s/Keyword s/Any}
  "Generate a random EDN map with keyword keys and depth-safe nested values."
  ([]
   (random-edn 3 3))
  ([num-keys :- s/Int]
   (random-edn num-keys 3))
  ([num-keys :- s/Int
    depth    :- s/Int]
   (if (<= depth 0)
     (random-edn-value 0)
     (let [n (if (pos? num-keys)
               (inc (rand-int num-keys))
               (inc (rand-int 5)))
           ks (repeatedly n random-key)]
       (into {}
             (for [k ks]
               [k (random-edn-value (dec depth))]))))))

(s/defn random-data :- s/Any
  "Generate a single random value that conforms to the given Malli schema."
  [schema :- s/Schema]
  (generate (generator schema)))
