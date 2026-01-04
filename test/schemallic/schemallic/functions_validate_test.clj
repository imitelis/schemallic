(ns schemallic.schemallic.functions-validate-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.fixtures.functions.core :refer [functions-sample]]))

(deftest functions-defn-validation-test
  (testing "Valid and invalid functions against defn macros"
    (doseq [[name valid invalid] @functions-sample]
      (testing (str "Should compile: " name)
        (is (try
              (eval valid)
              true
              (catch Exception e
                (println (str "Valid function " name " failed with: " (.getMessage e)))
                false))
            (str "Expected " name " valid form to compile successfully")))
      (testing (str "Should fail: " name)
        (is (thrown? Exception (eval invalid))
            (str "Expected " name " to throw an exception during compilation"))))))