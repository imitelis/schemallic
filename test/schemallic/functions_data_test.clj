(ns schemallic.functions-data-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.fixtures.functions-data.core :refer [functions-data-sample]]))

(deftest functions-data-validation-test
  (testing "Valid and invalid function executions with test data"
    (doseq [[name func valid-input expected-output _] functions-data-sample]
      (testing (str "Valid execution: " name)
        (try
          (let [actual-output (if (vector? valid-input)
                                (apply func valid-input)
                                (func valid-input))]
             ;; Validate that the output matches expectations
            (is (= actual-output expected-output)
                (str name " should return " expected-output
                     " but returned " actual-output
                     " for input " valid-input)))
          (catch Exception e
             ;; All exceptions are failures - we want everything to work
            (is false (str "ERROR in " name ": " (.getMessage e)
                           "\n  Input: " valid-input
                           "\n  Expected: " expected-output))))))))