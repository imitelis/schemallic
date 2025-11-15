(ns schemallic.helpers.malli-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.helpers.malli :refer [combine-branches]]))

(deftest test-combine-branches
  (testing "empty vector returns [:any]"
    (is (= (combine-branches []) [:any])))
  (testing "single-element vector returns the element itself"
    (is (= (combine-branches [:int]) :int)))
  (testing "multiple elements are combined into [:or ...]"
    (is (= (combine-branches [:int :string :boolean])
           [:or :int :string :boolean]))))