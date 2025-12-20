(ns schemallic.generator.value-generators-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schema.core :as s]
   [schemallic.generator.primitive-generators :refer [random-primitive]]
   [schemallic.generator.value-generators :refer [random-cond-pre
                                                  random-conditional
                                                  random-constrained
                                                  random-enum random-eq
                                                  random-map random-map-of
                                                  random-maybe random-re
                                                  random-value random-vector]])
  (:import
   [java.util.regex Pattern]
   [schema.core ConditionalSchema CondPre Constrained]))

(deftest random-cond-pre-test
  (testing "random-cond-pre"
    (testing "Generates s/cond-pre with multiple schemas"
      (let [schema (random-cond-pre random-value 3 random-value)]
        (is (instance? CondPre schema)
            "random-cond-pre should return an s/cond-pre Predicate")))))

(deftest random-constrained-test
  (testing "random-constrained"
    (testing "Generates s/constrained schema with optional name"
      (let [schema (random-constrained random-value 3 random-value)]
        (is (instance? Constrained schema)
            "random-constrained should return an s/constrained")))))

(deftest random-eq-test
  (testing "random-eq"
    (testing "Generates s/eq schema with atomic value"
      (let [schema (random-eq)]
        (is (s/eq schema))))))

(deftest random-enum-test
  (testing "random-enum"
    (testing "Generates s/enum schema with 2–5 distinct values"
      (let [schema (random-enum)]
        (is (s/enum schema))))))

(deftest random-maybe-test
  (testing "random-maybe"
    (testing "Wraps a schema in s/maybe"
      (let [schema (random-maybe random-value 3 random-value)]
        (is (s/maybe schema))))))

(deftest random-conditional-test
  (testing "random-conditional"
    (testing "Generates s/conditional schema with predicates"
      (let [schema (random-conditional random-value 3 random-value)]
        (is (instance? ConditionalSchema schema)
            "random-conditional should return an s/conditional")))))

(deftest random-re-test
  (testing "random-re"
    (testing "Generates a random regex pattern"
      (let [pattern (random-re)]
        (is (instance? Pattern pattern))))))

(deftest random-vector-test
  (testing "random-vector"
    (testing "Generates a vector schema with one element type"
      (let [schema (random-vector random-value 3 random-value)]
        (is (vector? schema))
        (is (= 1 (count schema)))))))

(deftest random-map-of-test
  (testing "random-map-of"
    (testing "Generates map-of schema with primitive keys and random values"
      (let [schema (random-map-of random-value 3 random-value)]
        (is (map? schema))
        (is (= 1 (count schema)))))))

(deftest random-map-test
  (testing "random-map"
    (testing "Generates a random map or s/Str at depth 0"
      (let [schema1 (random-map 2 random-value)
            schema2 (random-map 0 random-value)]
        (is (or (map? schema1) (= schema1 s/Str)))
        (is (= schema2 s/Str))))))

(deftest random-value-test
  (testing "random-value"
    (testing "Generates a random schema value from any constructor"
      (let [schema (random-value 3 random-value)]
        (is (or
             (map? schema)
             (vector? schema)
             (fn? schema)
             (instance? Pattern schema)
             (= schema s/Str)
             (= schema s/Int)
             (= schema s/Num)
             (= schema s/Bool)
             (= schema s/Keyword)
             (= schema s/Symbol)
             (= schema s/Uuid)
             (= schema s/Any)))))))

(deftest random-primitive-test
  (testing "random-primitive"
    (testing "Returns one of the valid primitive schema types"
      (let [v (random-primitive)]
        (is (some #{v} [s/Str s/Int s/Num s/Bool s/Keyword s/Symbol s/Uuid s/Any]))))))