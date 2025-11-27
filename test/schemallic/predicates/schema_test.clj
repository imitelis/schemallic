(ns schemallic.predicates.schema-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schema.core :as s]
   [schemallic.predicates.schema :refer [valid-vector-element?]]))

(deftest test-valid-vector-element?
  (testing "keywords are valid"
    (is (valid-vector-element? :foo)))
  (testing "vectors are valid"
    (is (valid-vector-element? [1 2 3])))
  (testing "maps are valid"
    (is (valid-vector-element? {:a 1})))
  (testing "Pattern instances are valid"
    (is (valid-vector-element? (re-pattern "\\d+"))))
  (testing "schema types are valid"
    (doseq [typ [s/Str s/Int s/Num s/Bool s/Uuid s/Keyword s/Symbol]]
      (is (valid-vector-element? typ))))
  (testing "symbols are valid"
    (is (valid-vector-element? 'sym)))
  (testing "invalid types return false"
    (is (not (valid-vector-element? 3.14))) ; float not in the list
    (is (not (valid-vector-element? 42)))   ; integer not in the list
    (is (not (valid-vector-element? nil)))
    (is (not (valid-vector-element? Object)))))