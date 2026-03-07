(ns schemallic.unit.internals.def-macro.detect-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.internals.def-macro.detect :refer [regular-def-with-docstring?
                                                  schema-def-form?
                                                  schema-def-with-docstring?
                                                  validated-var-form?
                                                  validated-var-with-docstring?]]))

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

(deftest validated-var-with-docstring?-test
  (testing "Valid validated-var-with-docstring forms"
    (is (true?
         (validated-var-with-docstring?
          ['my-var ':- 's/Int "a docstring" 42]))
        "Should detect (def name :- schema \"docstring\" value) form"))

  (testing "Invalid validated-var-with-docstring forms"
    (is (false?
         (validated-var-with-docstring?
          ['my-var ':- 's/Int 42]))
        "Missing docstring should not be considered valid")

    (is (false?
         (validated-var-with-docstring?
          ['my-var ':- 's/Int "docstring"]))
        "Missing value should not be considered valid")

    (is (false?
         (validated-var-with-docstring?
          ['my-var 's/Int "docstring" 42]))
        "Missing :- should not be considered valid")

    (is (false?
         (validated-var-with-docstring?
          ['my-var ':- 's/Int 42 "docstring"]))
        "Docstring in wrong position should not be considered valid")

    (is (false?
         (validated-var-with-docstring? [])))))

(deftest regular-def-with-docstring?-test
  (testing "Valid regular def with docstring forms"
    (is (true?
         (regular-def-with-docstring?
          ['my-var "a docstring" 42]))
        "Should detect (def name \"docstring\" value) form"))

  (testing "Invalid regular def with docstring forms"
    (is (false?
         (regular-def-with-docstring?
          ['my-var 42]))
        "Missing docstring should not be considered valid")

    (is (false?
         (regular-def-with-docstring? ['my-var 's/Int 42]))
        "Second element must be a string")

    (is (false?
         (regular-def-with-docstring?
          ['my-var "docstring" 42 99]))
        "Extra elements should not be considered valid")

    (is (false?
         (regular-def-with-docstring? [])))))

(deftest schema-def-with-docstring?-test
  (testing "Valid schema-def-with-docstring forms"
    (is (true?
         (schema-def-with-docstring?
          ['User "A user schema" {:id 's/Int}]))
        "Should detect map schema with docstring")

    (is (true?
         (schema-def-with-docstring?
          ['User "Vector schema" ['s/Int]]))
        "Should detect vector schema with docstring")

    (is (true?
         (schema-def-with-docstring?
          ['User "Set schema" #{'s/Int}]))
        "Should detect set schema with docstring"))

  (testing "Invalid schema-def-with-docstring forms"
    (is (false?
         (schema-def-with-docstring?
          ['User {:id 's/Int}]))
        "Missing docstring should not be valid")

    (is (false?
         (schema-def-with-docstring?
          ['User "Docstring only"]))
        "Missing schema should not be valid")

    (is (false?
         (schema-def-with-docstring?
          ['User "Docstring" 42]))
        "Non-schema third argument should not be valid")

    (is (false?
         (schema-def-with-docstring?
          ['User ':- 's/Int "Doc" 42]))
        "Validated-var form should not be considered schema-def-with-docstring")

    (is (false?
         (schema-def-with-docstring?
          ['User "Doc" {:id 's/Int} 'extra]))
        "Extra elements should not be considered valid")

    (is (false?
         (schema-def-with-docstring? nil))
        "nil should return false")))

(deftest edge-cases-and-boundary-conditions-test
  (testing "Edge cases for validated-var-form?"
    (is (false? (validated-var-form? nil)) "nil should return false")
    (is (false? (validated-var-form? ['name ':- 'schema 'value 'extra 'args])) "Too many args should return false")
    (is (true? (validated-var-form? ['name ':- 'schema "docstring" 'value])) "5-arg form with docstring should be valid")
    (is (false? (validated-var-form? ['name 'not-colon 'schema 'value])) "Wrong separator should return false"))

  (testing "Edge cases for schema-def-form?"
    (is (false? (schema-def-form? nil)) "nil should return false")
    (is (false? (schema-def-form? ['single-arg])) "Single arg should return false")
    (is (false? (schema-def-form? ['name 'schema 'extra])) "Three args should return false"))

  (testing "Edge cases for validated-var-with-docstring?"
    (is (false? (validated-var-with-docstring? nil)) "nil should return false")
    (is (false? (validated-var-with-docstring? ['name ':- 'schema 42 'value])) "Non-string docstring should return false")
    (is (false? (validated-var-with-docstring? ['name 'wrong ':- 'schema "doc"])) "Wrong position of :- should return false"))

  (testing "Edge cases for regular-def-with-docstring?"
    (is (false? (regular-def-with-docstring? nil)) "nil should return false")
    (is (false? (regular-def-with-docstring? ['name 42 'value])) "Non-string docstring should return false")
    (is (false? (regular-def-with-docstring? ['name "doc"])) "Missing value should return false"))

  (testing "Interaction between detection functions"
    (let [args ['name "docstring" 'value]]
      (is (true? (regular-def-with-docstring? args)) "Should be detected as regular def with docstring")
      (is (false? (validated-var-form? args)) "Should not be detected as validated var")
      (is (false? (schema-def-form? args)) "Should not be detected as schema def")))

  (testing "Interaction with other detection functions"
    (let [args ['User "A schema" {:id 's/Int}]]
      (is (true? (schema-def-with-docstring? args))
          "Should detect as schema-def-with-docstring")
      (is (false? (regular-def-with-docstring? args))
          "Should not be detected as regular def with docstring")
      (is (false? (validated-var-form? args))
          "Should not be detected as validated var")
      (is (false? (schema-def-form? args))
          "Should not be detected as 2-arg schema def"))))