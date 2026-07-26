(ns schemallic.integration.schemallic.core.defn-data-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.fixtures.functions-data.core :refer [functions-data-sample]]))

(deftest defn-data-test
  (testing "valid and invalid function executions with test data"
    (doseq [[sym func valid-input expected-output _unused] @functions-data-sample]

      (testing (str "Valid execution: " sym)
        (try
          (let [actual-output (if (vector? valid-input)
                                (apply func valid-input)
                                (func valid-input))]
            (is (= actual-output expected-output)
                (str sym " should return " expected-output
                     " but returned " actual-output
                     " for input " valid-input)))
          (catch Exception e
            (is false (str "ERROR in " sym ": " (.getMessage e)
                           "\n  Input: " valid-input
                           "\n  Expected: " expected-output))))))))
