(ns schemallic.validators.schema-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schema.core :as s]
   [schemallic.validators.schema :refer [atomic-value?
                                         valid-element?]])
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