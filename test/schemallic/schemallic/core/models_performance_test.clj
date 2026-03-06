(ns schemallic.schemallic.core.models-performance-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.aux.core.models-performance :refer [timed-schema->malli]]
   [schemallic.fixtures.performance.core :refer [performance-sample]]))

(deftest models-performance-conversion-test

  (testing "schema->malli execution time within expected threshold"
    (doseq [[label schema max-ms] @performance-sample]

      (testing (str "Schema: " label)
        (let [elapsed (timed-schema->malli schema)]
          (is (< elapsed max-ms)
              (str "Performance threshold exceeded for " label ": "
                   (format "%.2f" elapsed) " ms (max " max-ms " ms)")))))))