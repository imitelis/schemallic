(ns schemallic.performance.core-bench-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.converter.core :refer [schema->malli]]
   [schemallic.gen :as g]
   [schemallic.performance.aux.config :refer [conversion-configs]]
   [schemallic.performance.aux.perf :refer [bench fmt]]))

(deftest conversion-perf-test
  (testing "schema->malli on generated schemas"
    (doseq [[label n d iters warmup threshold] conversion-configs]

      (testing (str label " (n=" n " d=" d ")")
        (let [schema (g/gen-schema n d)
              stats  (bench #(schema->malli schema) iters warmup)]
          (is (< (:mean stats) threshold)
              (str "Mean " (fmt (:mean stats)) "ms >= " threshold "ms "
                   "(p50=" (fmt (:p50 stats)) " p95=" (fmt (:p95 stats))
                   " p99=" (fmt (:p99 stats)) ")")))))))
