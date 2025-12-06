(ns schemallic.predicates.schema-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schema.core :as s]
   [schemallic.predicates.schema :refer [valid-element?]]))

(deftest test-valid-element?
  (testing "keywords are valid"
    (is (valid-element? :foo)))
  (testing "vectors are valid"
    (is (valid-element? [1 2 3])))
  (testing "maps are valid"
    (is (valid-element? {:a 1})))
  (testing "Pattern instances are valid"
    (is (valid-element? (re-pattern "\\d+"))))
  (testing "schema types are valid"
    (doseq [typ [s/Str s/Int s/Num s/Bool s/Uuid s/Keyword s/Symbol]]
      (is (valid-element? typ))))
  (testing "symbols are valid"
    (is (valid-element? 'sym)))
  (testing "invalid types return false"
    (is (not (valid-element? 3.14))) ; float not in the list
    (is (not (valid-element? 42)))   ; integer not in the list
    (is (not (valid-element? nil)))
    (is (not (valid-element? Object)))))