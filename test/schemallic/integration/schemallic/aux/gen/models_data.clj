(ns schemallic.integration.schemallic.aux.gen.models-data
  (:require
   [schemallic.generator.core :refer [random-data]])
  (:import
   [clojure.lang ExceptionInfo]))

(defn generatable?
  "Returns true if the given Malli schema can be used to generate random
  data via `random-data`, false otherwise."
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
