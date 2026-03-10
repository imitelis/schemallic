(ns schemallic.integration.schemallic.core.functions-validate-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.fixtures.functions.core :refer [functions-sample]]
   [schemallic.integration.schemallic.aux.sandbox :refer [with-temp-ns]]))

(deftest functions-defn-validation-test

  (testing "Valid and invalid functions against defn macros"
    (doseq [[sym valid invalid] @functions-sample]

      (testing (str "Should compile: " sym)
        (with-temp-ns
          (is (try
                (eval valid)
                true
                (catch Exception e
                  (println "Valid function failed:" (.getMessage e))
                  false)))))

      (testing (str "Should fail: " sym)
        (with-temp-ns
          (is (thrown? Exception (eval invalid))))))))
