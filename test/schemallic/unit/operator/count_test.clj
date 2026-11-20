(ns schemallic.unit.operator.count-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.operator.count :refer [count-max-depth* count-nested-maps*
                                      count-total-nodes*]]))

(deftest count-total-nodes*-test
  (testing "counts leaf nodes"
    (is (= 1 (count-total-nodes* :string)))
    (is (= 1 (count-total-nodes* :int)))
    (is (= 1 (count-total-nodes* 42))))

  (testing "counts simple vector schemas"
    (is (= 1 (count-total-nodes* [:string])))
    (is (= 2 (count-total-nodes* [:vector :int]))))

  (testing "counts map schemas"
    (is (= 3 (count-total-nodes* [:map [:name :string]])))
    (is (= 5 (count-total-nodes* [:map [:name :string] [:age :int]]))))

  (testing "counts map properties"
    (is (= 1 (count-total-nodes* {:optional true})))
    (is (= 1 (count-total-nodes* {:min 5})))))

(deftest count-total-nodes*-nested-test
  (testing "counts nested schemas"
    (is (= 5 (count-total-nodes* [:map [:user [:map [:name :string]]]])))))

(deftest count-max-depth*-test
  (testing "counts leaf nodes"
    (is (= 1 (count-max-depth* :string)))
    (is (= 1 (count-max-depth* :int))))

  (testing "counts simple vector schemas"
    (is (= 2 (count-max-depth* [:vector :int])))
    (is (= 1 (count-max-depth* [:string])))))

(deftest count-max-depth*-map-schemas-test
  (testing "counts map schemas"
    (is (= 3 (count-max-depth* [:map [:name :string]])))))

(deftest count-max-depth*-nested-schemas-test
  (testing "counts nested schemas"
    (is (= 5 (count-max-depth* [:map [:user [:map [:name :string]]]])))))

(deftest count-max-depth*-map-props-test
  (testing "counts map properties"
    (is (= 1 (count-max-depth* {:optional true})))))

(deftest count-nested-maps*-test
  (testing "counts no maps"
    (is (= 0 (count-nested-maps* :string)))
    (is (= 0 (count-nested-maps* [:vector :int]))))

  (testing "counts nested maps"
    (is (= 2 (count-nested-maps* [:map [:user [:map [:name :string]]]])))
    (is (= 1 (count-nested-maps* [:vector [:map [:id :int]]]))))

  (testing "counts map properties"
    (is (= 0 (count-nested-maps* {:optional true})))))

(deftest count-nested-maps*-single-map-test
  (testing "counts single map"
    (is (= 1 (count-nested-maps* [:map [:name :string]])))))
