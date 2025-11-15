(ns schemallic.interop.malli-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.interop.malli :refer [literal->malli]]))

(deftest test-literal->malli
  (testing "integer literals"
    (is (= (literal->malli 42) [:int])))
  (testing "float literals"
    (is (= (literal->malli 3.14) [:float])))
  (testing "string literals"
    (is (= (literal->malli "hello") [:string])))
  (testing "boolean literals"
    (is (= (literal->malli true) [:boolean])))
  (testing "keyword literals"
    (is (= (literal->malli :foo) [:keyword])))
  (testing "symbol literals"
    (is (= (literal->malli 'bar) [:symbol])))
  (testing "fallback"
    (is (= (literal->malli {}) [:any]))))