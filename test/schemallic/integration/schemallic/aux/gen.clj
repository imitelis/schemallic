(ns schemallic.integration.schemallic.aux.gen
  (:require
   [malli.generator :refer [generator]])
  (:import
   [clojure.lang ExceptionInfo]))

(def not-generatable-types
  "Exception types from Malli's generator that mean a schema structurally
   cannot produce data (as opposed to runtime generation failures like
   such-that limits)."
  #{:malli.generator/no-generator
    :test-chuck-not-available})

(defn generatable?
  "Returns true if Malli can construct a generator for the given schema.
   Checks generator existence without running it, so such-that constraints
   never trigger — purely structural, fully deterministic."
  [schema]
  (try
    (generator schema)
    true
    (catch ExceptionInfo e
      (let [t (:type (ex-data e))]
        (if (not-generatable-types t)
          false
          (throw e))))))

(defn seed-preserved?
  "Checks that all seed keys/values appear in generated, recursively for maps.
   For sequences, checks each seed item is recursively preserved in at least one generated item.
   If the generated sequence is empty, seed preservation is skipped (gen-data may not deep-seed)."
  [seed generated]
  (cond
    (map? seed)
    (and (map? generated)
         (every? (fn [[k v]]
                   (and (contains? generated k)
                        (seed-preserved? v (get generated k))))
                 seed))
    (and (sequential? seed) (not (string? seed)))
    (or (empty? generated)
        (every? (fn [seed-item]
                  (some (fn [gen-item]
                          (seed-preserved? seed-item gen-item))
                        generated))
                seed))
    :else
    (= seed generated)))
