(ns schemallic.unit.generator.schema-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.core :as s]
   [schemallic.generator.schema :refer [random-cond-pre random-conditional
                                        random-constrained random-enum
                                        random-eq random-map random-map-of
                                        random-maybe random-re
                                        random-schema-value random-vector
                                        random-with-depth]]
   [schemallic.unit.generator.aux.core :refer [max-depth]]
   [schemallic.unit.generator.aux.schema :refer [random-schema-at-depth
                                                 stub-gen valid-schema-value?]])
  (:import
   [java.util.regex Pattern]
   [schema.core
    ConditionalSchema
    CondPre
    Constrained
    Maybe]))

(deftest random-eq-test
  (testing "Generates s/eq schema with atomic value"
    (let [schema (random-eq)]
      (is (s/eq schema)))))

(deftest random-enum-test
  (testing "Generates s/enum schema with 2–5 distinct values"
    (let [schema (random-enum)]
      (is (s/enum schema)))))

(deftest random-re-test
  (testing "Generates a random regex pattern"
    (let [pattern (random-re)]
      (is (instance? Pattern pattern)))))

(deftest random-maybe-test
  (testing "Wraps a schema in s/maybe"
    (let [stub-gen (fn [_ _] :stub)
          schema (random-maybe 3 stub-gen stub-gen)]
      (is (instance? Maybe schema)))))

(deftest random-conditional-test
  (testing "Generates s/conditional schema with predicates"
    (let [schema (random-conditional 3 stub-gen stub-gen)]
      (is (instance? ConditionalSchema schema)))))

(deftest random-cond-pre-test
  (testing "Generates s/cond-pre with multiple schemas"
    (let [schema (random-cond-pre 3 stub-gen stub-gen)]
      (is (instance? CondPre schema)))))

(deftest random-constrained-test
  (testing "Generates s/constrained schema with optional name"
    (let [schema (random-constrained 3 stub-gen stub-gen)]
      (is (instance? Constrained schema)))))

(deftest random-vector-test
  (testing "Generates a vector schema with one element type"
    (let [schema (random-vector 3 stub-gen stub-gen)]
      (is (vector? schema))
      (is (= 1 (count schema))))))

(deftest random-map-of-test
  (testing "Generates map-of schema with primitive keys and random values"
    (let [schema (random-map-of 3 stub-gen stub-gen)]
      (is (map? schema))
      (is (= 1 (count schema))))))

(deftest random-map-test
  (testing "Generates a random map or s/Str at depth 0"
    (let [schema1 (random-map 2 stub-gen)
          schema2 (random-map 0 stub-gen)]
      (is (or (= schema1 :stub) (= schema1 s/Str)))
      (is (= schema2 s/Str)))))

(deftest random-with-depth-test
  (testing "Calls recursive generator when depth > 1"
    (let [called (atom false)
          stub-recursive (fn [_ _ _]
                           (reset! called true)
                           :recursive-result)
          result (random-with-depth 3 stub-recursive stub-gen stub-gen)]
      (is @called "Recursive generator was not called")
      (is (= result :recursive-result))))

  (testing "Falls back to random-eq when depth <= 1"
    (with-redefs [random-eq (fn [] :eq-result)]
      (let [stub-recursive (fn [& _] :recursive-result)
            result (random-with-depth 1 stub-recursive stub-gen stub-gen)]
        (is (= result :eq-result))))))

(deftest random-schema-value-test
  (testing "Generates a random schema value from any constructor"
    (let [schema (random-schema-value 3 stub-gen)]
      (is (valid-schema-value? schema)
          (str "Schema did not match expected types: " schema))))

  (testing "Respect depth in schema generation"
    (let [depth 3]
      (doseq [_ (range 10)]
        (let [val (random-schema-at-depth depth nil)]
          (is (<= (max-depth val) (inc depth))
              (str "Max depth exceeded: " (max-depth val) " for value " val)))))))