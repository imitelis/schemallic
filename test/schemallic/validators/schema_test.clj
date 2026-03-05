(ns schemallic.validators.schema-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schema.core :as s]
   [schemallic.validators.schema :refer [atomic-value? bare-function?
                                         single-element-set? valid-element?
                                         valid-schema-vector?]])
  (:import
   [java.util Date UUID]))

(deftest atomic-value?-test
  (testing "strings are atomic"
    (is (atomic-value? "hello")))

  (testing "numbers are atomic"
    (is (atomic-value? 42))
    (is (atomic-value? 3.14))
    (is (atomic-value? 0N)))

  (testing "booleans are atomic"
    (is (atomic-value? true))
    (is (atomic-value? false)))

  (testing "keywords and symbols are atomic"
    (is (atomic-value? :kw))
    (is (atomic-value? 'sym)))

  (testing "UUID and inst are atomic"
    (is (atomic-value? (UUID/randomUUID)))
    (is (atomic-value? (Date.))))

  (testing "sets and nil are atomic"
    (is (atomic-value? #{1 2 3}))
    (is (atomic-value? nil)))

  (testing "collections that are not atomic return false"
    (is (not (atomic-value? [1 2 3])))
    (is (not (atomic-value? '(1 2 3))))
    (is (not (atomic-value? {:a 1})))))

(deftest valid-element?-test
  (testing "Keywords are valid"
    (is (valid-element? :foo)))

  (testing "Vectors are valid"
    (is (valid-element? [1 2 3])))

  (testing "Maps are valid"
    (is (valid-element? {:a 1})))

  (testing "Pattern instances are valid"
    (is (valid-element? (re-pattern "\\d+"))))

  (testing "Schema types are valid"
    (doseq [typ [s/Str s/Int s/Num s/Bool s/Uuid s/Keyword s/Symbol]]
      (is (valid-element? typ))))

  (testing "Symbols are valid"
    (is (valid-element? 'sym)))

  (testing "Invalid types return false"
    (is (not (valid-element? 3.14)))
    (is (not (valid-element? 42)))
    (is (not (valid-element? nil)))
    (is (not (valid-element? Object)))))

(deftest single-element-set?-test
  (testing "True for sets with exactly one element"
    (is (single-element-set? #{s/Str}))
    (is (single-element-set? #{42}))
    (is (single-element-set? #{:keyword}))
    (is (single-element-set? #{"string"})))

  (testing "False for empty sets"
    (is (not (single-element-set? #{}))))

  (testing "False for sets with multiple elements"
    (is (not (single-element-set? #{s/Str s/Int})))
    (is (not (single-element-set? #{1 2 3}))))

  (testing "False for non-sets"
    (is (not (single-element-set? [])))
    (is (not (single-element-set? {})))
    (is (not (single-element-set? "string")))
    (is (not (single-element-set? 42))))

  (testing "Handles complex schema elements"
    (is (single-element-set? #{[s/Int]}))
    (is (single-element-set? #{{:name s/Str}}))))

(deftest valid-schema-vector?-test
  (testing "True for vectors with all valid schema elements"
    (is (valid-schema-vector? [s/Str]))
    (is (valid-schema-vector? [s/Int s/Bool])))

  (testing "True for empty vectors"
    (is (valid-schema-vector? [])))

  (testing "False for vectors with invalid elements"
    (is (not (valid-schema-vector? [nil])))
    (is (not (valid-schema-vector? [:keyword "string" 42]))))

  (testing "False for non-vectors"
    (is (not (valid-schema-vector? {})))
    (is (not (valid-schema-vector? #{})))
    (is (not (valid-schema-vector? "string")))
    (is (not (valid-schema-vector? 42))))

  (testing "Handles nested schema vectors"
    (is (valid-schema-vector? [[s/Int s/Str]]))
    (is (valid-schema-vector? [{:name s/Str} {:id s/Int}]))))

(deftest bare-function?-test
  (testing "True for plain functions"
    (is (bare-function? inc))
    (is (bare-function? dec))
    (is (bare-function? pos?))
    (is (bare-function? even?)))

  (testing "True for anonymous functions"
    (is (bare-function? #(+ % 1)))
    (is (bare-function? (fn [x] (* x 2)))))

  (testing "True for multi-arity functions"
    (let [multi-fn (fn
                     ([x] x)
                     ([x y] (+ x y)))]
      (is (bare-function? multi-fn))))

  (testing "False for Schema wrapper instances"
    (is (not (bare-function? s/Str)))
    (is (not (bare-function? s/Int)))
    (is (not (bare-function? (s/pred pos?)))))

  (testing "False for non-functions"
    (is (not (bare-function? {})))
    (is (not (bare-function? [])))
    (is (not (bare-function? #{})))
    (is (not (bare-function? "string")))
    (is (not (bare-function? 42)))
    (is (not (bare-function? :keyword))))

  (testing "Works with custom predicates"
    (let [custom-pred (fn [x] (> x 10))]
      (is (bare-function? custom-pred)))))