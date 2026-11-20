(ns schemallic.integration.schemallic.core.core-defn-data-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.fixtures.functions-data.core :refer [functions-data-sample]]))

(deftest core-defn-data-valid-execution-test
  (testing "valid and invalid function executions with test data"
    (doseq [{:keys [label function valid-input expected-output]} @functions-data-sample]

      (testing (str "Valid execution: " label)
        (try
          (let [actual-output (if (vector? valid-input)
                                (apply function valid-input)
                                (function valid-input))]
            (is (= actual-output expected-output)
                (str label " should return " expected-output
                     " but returned " actual-output
                     " for input " valid-input)))
          (catch Exception e
            (is false (str "ERROR in " label ": " (.getMessage e)
                           "\n  Input: " valid-input
                           "\n  Expected: " expected-output))))))))
