(ns schemallic.unit.internals.def-macro.detect-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.internals.def-macro.detect :refer [regular-def-with-docstring?
                                                  schema-def-form?
                                                  schema-def-with-docstring?
                                                  validated-var-form?
                                                  validated-var-with-docstring?
                                                  validated-var-with-trailing-docstring?
                                                  with-meta-call?]]))

(deftest validated-var-form?-test
  (testing "validated-var-form? detects forms correctly"
    (doseq [[form expected] [[['my-var ':- 's/Int 42] true]
                             [['my-var 's/Int 42] false]
                             [['my-var ':- 's/Int] false]
                             [['my-var 42] false]
                             [[] false]]]
      (is (= expected (validated-var-form? form))))))

(deftest validated-var-with-trailing-docstring?-test
  (testing "detects 5-arg forms with a trailing docstring"
    (doseq [[form expected] [[['my-var ':- 's/Int "doc" 42] true]
                             [['my-var ':- 's/Int 42] false]
                             [['my-var "doc" ':- 's/Int 42] false]
                             [['my-var ':- 's/Int "doc"] false]
                             [nil false]]]
      (is (= expected (validated-var-with-trailing-docstring? form))))))

(deftest schema-def-form?-test
  (testing "schema-def-form? detects 2-arg schema defs"
    (doseq [[form expected] [[['my-schema 's/Int] true]
                             [['my-schema ':- 's/Int 42] false]
                             [['my-schema] false]
                             [[] false]]]
      (is (= expected (schema-def-form? form))))))

(deftest validated-var-with-docstring?-test
  (testing "validated-var-with-docstring? detects 5-arg forms with docstring"
    (doseq [[form expected] [[['my-var "doc" ':- 's/Int 42] true]
                             [['my-var ':- 's/Int 42] false]
                             [['my-var "doc" ':- 's/Int] false]
                             [['my-var 's/Int "doc" 42] false]
                             [['my-var "doc" ':- 42 's/Int] true]
                             [nil false]]]
      (is (= expected (validated-var-with-docstring? form))))))

(deftest with-meta-call?-test
  (testing "with-meta-call? detects (with-meta ...) calls"
    (doseq [[form expected] [['(with-meta {:x 's/Int} {:closed true}) true]
                             [['with-meta {:x 's/Int} {:closed true}] false]
                             ['(fn [x] x) false]
                             ['with-meta false]
                             [42 false]
                             [nil false]]]
      (is (= expected (with-meta-call? form))))))

(deftest regular-def-with-docstring?-test
  (testing "regular-def-with-docstring? detects forms with docstring"
    (doseq [[form expected] [[['my-var "doc" 42] true]
                             [['my-var 42] false]
                             [['my-var 's/Int 42] false]
                             [['my-var "doc" 42 99] false]
                             [nil false]]]
      (is (= expected (regular-def-with-docstring? form))))))

(deftest schema-def-with-docstring?-test
  (testing "schema-def-with-docstring? detects forms with docstring and schema"
    (doseq [[form expected] [[['User "doc" {:id 's/Int}] true]
                             [['User "doc" ['s/Int]] true]
                             [['User "doc" #{'s/Int}] true]
                             [['User {:id 's/Int}] false]
                             [['User "doc"] false]
                             [['User "doc" 42] false]
                             [['User ':- 's/Int "doc" 42] false]
                             [['User "doc" {:id 's/Int} 'extra] false]
                             [nil false]]]
      (is (= expected (schema-def-with-docstring? form))))))

(deftest edge-cases-test
  (testing "edge cases for validated-var-form? and schema-def-form?"
    (doseq [[f form expected] [[validated-var-form? nil false]
                               [validated-var-form? ['name ':- 'schema 'value 'extra 'args] false]
                               [validated-var-form? ['name ':- 'schema "doc" 'value] false]
                               [schema-def-form? nil false]
                               [schema-def-form? ['single-arg] false]
                               [schema-def-form? ['name 'schema 'extra] false]]]
      (is (= expected (f form)))))

  (testing "interaction between detection functions"
    (let [args1 ['name "docstring" 'value]
          args2 ['user "A schema" {:id 's/Int}]]

      (is (regular-def-with-docstring? args1))
      (is (not (validated-var-form? args1)))
      (is (not (schema-def-form? args1)))

      (is (schema-def-with-docstring? args2))
      (is (not (regular-def-with-docstring? args2)))
      (is (not (validated-var-form? args2)))
      (is (not (schema-def-form? args2))))))
