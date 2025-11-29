(ns schemallic.performance-test
  (:require
   [clojure.test :refer [deftest testing]]
   [schemallic.fixtures.performance.core :refer [performance-sample]]
   [schemallic.utils.performance :refer [timed-schema->malli]]))

(deftest schema->malli-performance-test
  (testing "schema->malli execution time within expected threshold"
    (doseq [[label schema max-ms] performance-sample]
      (testing (str "Schema: " label)
        ;; Assert that conversion is faster than the threshold
        (let [elapsed (timed-schema->malli schema)]
          (when (>= elapsed max-ms)
            (throw (ex-info
                    (str "Performance threshold exceeded for " label ": " (format "%.2f" elapsed) " ms (max " max-ms " ms)")
                    {:label label
                     :elapsed-ms elapsed
                     :max-ms max-ms}))))))))
