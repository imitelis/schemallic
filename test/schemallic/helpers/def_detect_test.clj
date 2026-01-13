(ns schemallic.helpers.def-detect-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.helpers.def-detect :refer [schema-def-form? validated-var-form?]]))

(deftest validated-var-form?-test
  (testing "Valid validated-var forms"
    (is (true? (validated-var-form? ['my-var ':- 's/Int 42]))
        "Should detect (def name :- schema value) form"))

  (testing "Invalid validated-var forms"
    (is (false? (validated-var-form? ['my-var 's/Int 42]))
        "Missing :- should not be considered a validated-var form")
    (is (false? (validated-var-form? ['my-var ':- 's/Int]))
        "Only 3 elements should not be considered valid")
    (is (false? (validated-var-form? ['my-var 42])))
    (is (false? (validated-var-form? [])))))

(deftest schema-def-form?-test
  (testing "Valid schema-def forms"
    (is (true? (schema-def-form? ['my-schema 's/Int]))
        "Should detect (def name schema) form"))

  (testing "Invalid schema-def forms"
    (is (false? (schema-def-form? ['my-schema ':- 's/Int 42]))
        "Validated-var form should not be considered a schema-def form")
    (is (false? (schema-def-form? ['my-schema])))
    (is (false? (schema-def-form? [])))))