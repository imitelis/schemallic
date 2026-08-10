(ns schemallic.performance.malli-bench-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.fixtures.models-data.core :refer [models-data-sample]]
   [schemallic.malli :as m]
   [schemallic.performance.aux.perf :refer [bench fmt]]))

(deftest validate-perf-test
  (testing "m/validate with hand-crafted valid data"
    (doseq [[label schema valid-data _invalid-data] @models-data-sample]

      (testing (str label)
        (let [stats (bench #(m/validate schema valid-data) 50 5)]
          (is (< (:mean stats) 100)
              (str label " mean " (fmt (:mean stats)) "ms >= 100ms")))))))

(deftest explain-perf-test
  (testing "m/explain with hand-crafted invalid data"
    (doseq [[label schema _valid-data invalid-data] @models-data-sample]

      (testing (str label)
        (let [stats (bench #(m/explain schema invalid-data) 50 5)]
          (is (< (:mean stats) 100)
              (str label " mean " (fmt (:mean stats)) "ms >= 100ms")))))))

(deftest humanize-perf-test
  (testing "m/humanize with hand-crafted invalid data"
    (doseq [[label schema _valid-data invalid-data] @models-data-sample]

      (testing (str label)
        (let [stats (bench #(m/humanize schema invalid-data) 50 5)]
          (is (< (:mean stats) 100)
              (str label " mean " (fmt (:mean stats)) "ms >= 100ms")))))))
