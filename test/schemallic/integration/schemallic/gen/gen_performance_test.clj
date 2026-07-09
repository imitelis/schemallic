(ns schemallic.integration.schemallic.gen.gen-performance-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schema.core :as s]
   [schemallic.converter.core :refer [schema->malli]]
   [schemallic.gen :as g]
   [schemallic.integration.schemallic.aux.gen :refer [fmt mean-ms]]))

(def ^:private schema-configs
  [["5x3"    5   3  50   5   50]
   ["20x3"  20   3   5   3  500]
   ["5x5"    5   5  20   5   50]
   ["3x10"   3  10  20   5   30]])

(def ^:private edn-configs
  [["3x2"    3   2  20   5   50]
   ["5x2"    5   2  20   5   50]
   ["5x3"    5   3  10   5  200]
   ["3x3"    3   3  10   5  200]])

;; gen-data needs a Malli-generatable schema. Random schemas frequently
;; contain [:re ...] and [:fn ...] types that Malli's generator can't
;; handle without test.chuck and sci.  A fixed-known-good schema gives
;; reproducible, meaningful benchmarks instead.
(def ^:private data-fixed-schema {:id s/Int :name s/Str :email (s/maybe s/Str)})

;; ---------------------------------------------------------------------------
;; Tests
;; ---------------------------------------------------------------------------

(deftest gen-schema-perf-test
  (testing "gen-schema generation time per size/depth"
    (doseq [[label n d iters warmup threshold] schema-configs]
      (testing (str label)
        (let [ms (mean-ms #(g/gen-schema n d) iters warmup)]
          (is (< ms threshold)
              (str "Expected < " threshold " ms, got " (fmt ms) " ms")))))))

(deftest gen-edn-perf-test
  (testing "gen-edn generation time per size/depth"
    (doseq [[label n d iters warmup threshold] edn-configs]
      (testing (str label)
        (let [ms (mean-ms #(g/gen-edn n d) iters warmup)]
          (is (< ms threshold)
              (str "Expected < " threshold " ms, got " (fmt ms) " ms")))))))

(deftest gen-data-perf-test
  (testing "gen-data performance"
    (testing "from a fixed schema"
      (let [ms (mean-ms #(g/gen-data data-fixed-schema) 50 5)]
        (is (< ms 100)
            (str "Expected < 100 ms, got " (fmt ms) " ms"))))))

(deftest schema->malli-perf-test
  (testing "schema->malli conversion time per size/depth"
    (doseq [[label n d] [["5x3" 5 3] ["20x3" 20 3] ["5x5" 5 5] ["3x10" 3 10]]]
      (testing (str label)
        (let [schema (g/gen-schema n d)
              ms     (mean-ms #(schema->malli schema) 20 5)]
          (is (< ms 100)
              (str "Expected < 100 ms, got " (fmt ms) " ms")))))))
