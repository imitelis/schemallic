(ns schemallic.predicates.schema-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schema.core :as s]
   [schemallic.predicates.schema :refer [valid-element?]]))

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