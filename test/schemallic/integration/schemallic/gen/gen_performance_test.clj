(ns schemallic.integration.schemallic.gen.gen-performance-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.gen :as g]
   [schemallic.integration.schemallic.aux.gen :refer [data-fixed-schema edn-configs
                                                      fmt mean-ms schema-configs]]))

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
