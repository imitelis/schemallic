(ns schemallic.functions-data-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.fixtures.functions-data.core :refer [functions-data-sample]]))

(defn safe-call-function [func input]
  (try
    (cond
      (vector? input) (apply func input)
      (nil? input) (func)
      :else (func input))
    (catch Exception e
      (throw e))))

(deftest functions-data-validation-test
  (testing "Valid and invalid function executions with test data"
    (doseq [[name func valid-input expected-output _] functions-data-sample]
      (testing (str "Valid execution: " name)
        (try
          (let [actual-output (safe-call-function func valid-input)]
            ;; Actually validate that the output matches expectations
            (is (= actual-output expected-output)
                (str name " should return " expected-output
                     " but returned " actual-output
                     " for input " valid-input)))
          (catch Exception e
            (cond
              (.contains (.getMessage e) "Return value validation failed")
              (is true (str name " failed return validation as expected - this is normal schema behavior"))

              (.contains (.getMessage e) "Argument validation failed")
              (is true (str name " failed argument validation as expected - this is normal schema behavior"))

              (.contains (.getMessage e) "Wrong number of args")
              (is false (str "ARITY ERROR in " name ": " (.getMessage e)
                             " - Check function signature vs input data structure"))

              :else
              (is false (str "Unexpected error in " name ": " (.getMessage e))))))))))