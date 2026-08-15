(ns schemallic.integration.schemallic.aux.gen
  (:require
   [malli.generator :refer [generator]]
   [schemallic.core :as s]
   [schemallic.types.malli :refer [MNonGeneratable]]
   [schemallic.types.registry :as registry])
  (:import
   [clojure.lang ExceptionInfo]))

(defn generatable?
  "Returns true if Malli can construct a generator for the given schema.
   Checks generator existence without running it, so such-that constraints
   never trigger — purely structural, fully deterministic."
  [schema]
  (try
    (generator schema {:registry registry/default-malli-registry})
    true
    (catch ExceptionInfo e
      (let [t (:type (ex-data e))]
        (if (MNonGeneratable t)
          false
          (throw e))))))

(defn mean-ms
  "Return the mean wall-clock time of f in milliseconds over n timed iterations.
   Runs warmup warm-up calls first (default 5) to prime JIT."
  ([f n]
   (mean-ms f n 5))
  ([f n warmup]
   (dotimes [_ warmup] (f))
   (let [start (System/nanoTime)]
     (dotimes [_ n] (f))
     (/ (- (System/nanoTime) start) n 1e6))))

(defn fmt [ms] (format "%.3f" ms))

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

(def schema-configs
  [["5x3"    5   3  50   5   50]
   ["10x3"  10   3   5   3  500]
   ["5x5"    5   5  20   5   50]
   ["3x10"   3  10  20   5   30]])

(def edn-configs
  [["3x2"    3   2  20   5   50]
   ["5x2"    5   2  20   5   50]
   ["5x3"    5   3  10   5  200]
   ["3x3"    3   3  10   5  200]])

(def data-fixed-schema
  {:id s/Int :name s/Str :email (s/maybe s/Str)})
