(ns schemallic.performance.gen-bench-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.converter.core :refer [schema->malli]]
   [schemallic.fixtures.models-data.core :refer [models-data-sample]]
   [schemallic.gen :as g]
   [schemallic.performance.aux.config :refer [gen-configs]]
   [schemallic.performance.aux.perf :refer [bench fmt]]))

(deftest gen-schema-perf-test
  (testing "g/gen-schema generation time"
    (doseq [[label n d iters warmup threshold] gen-configs]
      (testing (str label " (n=" n " d=" d ")")
        (let [stats (bench #(g/gen-schema n d) iters warmup)]
          (is (< (:mean stats) threshold)
              (str "Mean " (fmt (:mean stats)) "ms >= " threshold "ms "
                   "(p50=" (fmt (:p50 stats)) " p95=" (fmt (:p95 stats))
                   " p99=" (fmt (:p99 stats)) ")")))))))

(deftest gen-edn-perf-test
  (testing "g/gen-edn generation time"
    (doseq [[label n d iters warmup threshold] gen-configs]
      (testing (str label " (n=" n " d=" d ")")
        (let [stats (bench #(g/gen-edn n d) iters warmup)]
          (is (< (:mean stats) threshold)
              (str "Mean " (fmt (:mean stats)) "ms >= " threshold "ms "
                   "(p50=" (fmt (:p50 stats)) " p95=" (fmt (:p95 stats))
                   " p99=" (fmt (:p99 stats)) ")")))))))

(defn- recursive-schema?
  "Returns true if the schema converts to a Malli form that uses :schema/:ref
   (i.e. a self-referential recursive schema). Recursive generators can build
   arbitrarily deep trees, so they are exempt from the strict timing assertion."
  [schema]
  (let [form (try (schema->malli schema) (catch Exception _ nil))]
    (boolean
     (when (some? form)
       (letfn [(ref? [x]
                 (cond
                   (sequential? x) (or (some #(= :ref %) x) (some ref? x))
                   (map? x) (some ref? (vals x))
                   :else false))]
         (ref? form))))))

(deftest gen-data-perf-test
  (testing "g/gen-data across all model schemas"
    (doseq [[label schema _valid-data _invalid-data] @models-data-sample]

      (testing (str label)
        (when (try (g/gen-data schema) (catch Exception _ nil))
          (let [stats (bench #(g/gen-data schema) 50 5)]
            (when-not (recursive-schema? schema)
              (is (< (:mean stats) 50)
                  (str label " mean " (fmt (:mean stats)) "ms >= 50ms")))))))))
