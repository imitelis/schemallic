(ns schemallic.integration.schemallic.gen.gen-performance-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.gen :as g]
   [schemallic.integration.schemallic.aux.gen :refer [fmt mean-ms]]))

(def ^:private configs
  "Test configurations: [label num-keys depth timed-iterations]"
  [["5x3"    5   3  50]
   ["20x5"  20   5  20]
   ["50x3"  50   3  20]
   ["5x10"   5  10   5]])

(def ^:private thresholds
  {:gen-schema 100.0
   :gen-edn    100.0
   :gen-data   200.0})

(deftest gen-schema-perf-test
  (testing "gen-schema generation time per size/depth"
    (doseq [[label n d iters] configs]
      (testing (str label)
        (let [ms (mean-ms #(g/gen-schema n d) iters)]
          (println (str "  gen-schema " label ": " (fmt ms) " ms (" iters " iters)"))
          (is (< ms (:gen-schema thresholds))
              (str "Expected < " (:gen-schema thresholds) " ms, got " (fmt ms) " ms")))))))

(deftest gen-edn-perf-test
  (testing "gen-edn generation time per size/depth"
    (doseq [[label n d iters] configs]
      (testing (str label)
        (let [ms (mean-ms #(g/gen-edn n d) iters)]
          (println (str "  gen-edn " label ": " (fmt ms) " ms (" iters " iters)"))
          (is (< ms (:gen-edn thresholds))
              (str "Expected < " (:gen-edn thresholds) " ms, got " (fmt ms) " ms")))))))

(deftest gen-data-perf-test
  (testing "gen-data from schemas produced by gen-schema"
    (doseq [[label n d iters] configs]
      (testing (str label)
        (let [schema (g/gen-schema n d)
              ms     (mean-ms #(g/gen-data schema) iters)]
          (println (str "  gen-data " label ": " (fmt ms) " ms (" iters " iters)"))
          (is (< ms (:gen-data thresholds))
              (str "Expected < " (:gen-data thresholds) " ms, got " (fmt ms) " ms")))))))
