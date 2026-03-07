(ns schemallic.unit.checks.schema-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schema.core :as s]
   [schemallic.checks.schema :refer [atomic-value? bare-function?
                                     schema-primitive? single-element-set?
                                     valid-element? valid-schema-vector?]])
  (:import
   [java.util Date UUID]))

(deftest schema-primitive?-test
  (testing "True for schema.core primitive types"
    (is (schema-primitive? s/Str))
    (is (schema-primitive? s/Int))
    (is (schema-primitive? s/Num))
    (is (schema-primitive? s/Bool))
    (is (schema-primitive? s/Keyword))
    (is (schema-primitive? s/Symbol))
    (is (schema-primitive? s/Uuid))
    (is (schema-primitive? s/Inst))
    (is (schema-primitive? s/Any)))

  (testing "True for Java classes that map to schema primitives"
    (is (schema-primitive? String))
    (is (schema-primitive? Boolean)))

  (testing "False for non-primitive schema types"
    (is (not (schema-primitive? (s/maybe s/Str))))
    (is (not (schema-primitive? (s/enum :a :b :c))))
    (is (not (schema-primitive? (s/pred pos?)))))

  (testing "False for regular values"
    (is (not (schema-primitive? "string")))
    (is (not (schema-primitive? 42)))
    (is (not (schema-primitive? :keyword)))
    (is (not (schema-primitive? true)))
    (is (not (schema-primitive? nil))))

  (testing "False for collections"
    (is (not (schema-primitive? [s/Str])))
    (is (not (schema-primitive? #{s/Int})))
    (is (not (schema-primitive? {:name s/Str}))))

  (testing "False for functions"
    (is (not (schema-primitive? inc)))
    (is (not (schema-primitive? pos?)))
    (is (not (schema-primitive? #(> % 0)))))

  (testing "False for other Java classes"
    (is (not (schema-primitive? Integer)))))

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

  (testing "nil is atomic"
    (is (atomic-value? nil)))

  (testing "collections that are not atomic return false"
    (is (not (atomic-value? [1 2 3])))
    (is (not (atomic-value? '(1 2 3))))
    (is (not (atomic-value? #{1 2 3})))
    (is (not (atomic-value? {:a 1})))))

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