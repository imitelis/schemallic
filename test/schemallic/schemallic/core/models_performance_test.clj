(ns schemallic.schemallic.core.models-performance-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.fixtures.performance.core :refer [performance-sample]]
   [schemallic.utils.core.models-performance :refer [timed-schema->malli]]))

(deftest models-performance-conversion-test

  (testing "schema->malli execution time within expected threshold"
    (doseq [[label schema max-ms] @performance-sample]

      (testing (str "Schema: " label)
        (let [elapsed (timed-schema->malli schema)]
          (is (< elapsed max-ms)
              (str "Performance threshold exceeded for " label ": "
                   (format "%.2f" elapsed) " ms (max " max-ms " ms)")))))))
