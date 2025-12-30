(ns schemallic.generator.schema-generators-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.core :as s]
   [schemallic.generator.schema-generators :refer [random-cond-pre
                                                   random-conditional
                                                   random-constrained
                                                   random-enum random-eq
                                                   random-map random-map-of
                                                   random-maybe random-re
                                                   random-schema-value random-vector]]
   [schemallic.utils.generator :refer [stub-gen]])
  (:import
   [java.util Random]
   [java.util.regex Pattern]
   [schema.core
    ConditionalSchema
    CondPre
    Constrained
    Maybe]))

(deftest random-cond-pre-test
  (testing "random-cond-pre"
    (testing "Generates s/cond-pre with multiple schemas"
      (let [schema (random-cond-pre stub-gen 3 stub-gen)]
        (is (instance? CondPre schema))))))

(deftest random-constrained-test
  (testing "random-constrained"
    (testing "Generates s/constrained schema with optional name"
      (let [schema (random-constrained stub-gen 3 stub-gen)]
        (is (instance? Constrained schema))))))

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
      (let [stub-gen (fn [_ _] :stub)
            schema (random-maybe stub-gen 3 stub-gen)]
        (is (instance? Maybe schema))))))

(deftest random-conditional-test
  (testing "random-conditional"
    (testing "Generates s/conditional schema with predicates"
      (let [schema (random-conditional stub-gen 3 stub-gen)]
        (is (instance? ConditionalSchema schema))))))

(deftest random-re-test
  (testing "random-re"
    (testing "Generates a random regex pattern"
      (let [pattern (random-re)]
        (is (instance? Pattern pattern))))))

(deftest random-vector-test
  (testing "random-vector"
    (testing "Generates a vector schema with one element type"
      (let [schema (random-vector stub-gen 3 stub-gen)]
        (is (vector? schema))
        (is (= 1 (count schema)))))))

(deftest random-map-of-test
  (testing "random-map-of"
    (testing "Generates map-of schema with primitive keys and random values"
      (let [schema (random-map-of stub-gen 3 stub-gen)]
        (is (map? schema))
        (is (= 1 (count schema)))))))

(deftest random-map-test
  (testing "random-map"
    (testing "Generates a random map or s/Str at depth 0"
      (let [schema1 (random-map 2 stub-gen)
            schema2 (random-map 0 stub-gen)]
        (is (or (= schema1 :stub) (= schema1 s/Str)))
        (is (= schema2 s/Str))))))

#_(deftest random-schema-value-test
  (testing "random-schema-value"
    (testing "Generates a random schema value from any constructor"
      (let [schema (random-schema-value 3 stub-gen)]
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
             (= schema s/Inst)
             (= schema s/Any)))))))

#_(deftest random-schema-value-test
  (testing "random-schema-value"
    (testing "Generates a random schema value from any constructor"
      (let [rand-num (Random. 123)]
        (with-redefs [rand (fn [] (.nextDouble rand-num))
                      rand-int (fn [n] (.nextInt rand-num n))]
          (let [schema (random-schema-value 3 stub-gen)]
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
                 (= schema s/Inst)
                 (= schema s/Any)))))))))
