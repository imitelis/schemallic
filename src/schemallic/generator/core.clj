(ns schemallic.generator.core
  (:require
   [clojure.test.check.generators :refer [generate]]
   [malli.generator :refer [generator]]
   [schemallic.generator.edn-generators :refer [random-edn-value]]
   [schemallic.generator.key-generators :refer [maybe-optional-key random-key]]
   [schemallic.generator.schema-generators :refer [random-schema-value]])
  (:import
   [clojure.lang ExceptionInfo]))

(defn random-schema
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

(defn random-edn
  "Generate a random EDN map with keyword keys and depth-safe nested values."
  ([]
   (random-edn 3 3))
  ([num-keys]
   (random-edn num-keys 3))
  ([num-keys depth]
   (if (<= depth 0)
     (random-edn-value 0)
     (let [n (if (pos? num-keys)
               (inc (rand-int num-keys))
               (inc (rand-int 5)))
           ks (repeatedly n random-key)]
       (into {}
             (for [k ks]
               [k (random-edn-value (dec depth))]))))))

(defn random-data
  "Generate a single random value that conforms to the given Malli schema."
  [schema]
  (generate (generator schema)))

(defn generatable?
  [schema]
  (try
    (random-data schema)
    true
    (catch ExceptionInfo e
      (let [t (:type (ex-data e))]
        (when-not (#{:malli.generator/no-generator
                     :test-chuck-not-available}
                   t)
          (throw e))
        false))))