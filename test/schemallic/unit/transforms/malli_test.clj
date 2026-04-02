(ns schemallic.unit.transforms.malli-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [malli.core :as m]
   [schema.core :as s]
   [schemallic.transforms.malli :refer [branches->malli literal->malli primitives->malli]])
  (:import [java.io File]))

(deftest branches->malli-test
  (testing "branches->malli behavior"
    (is (= (branches->malli []) [:any]))
    (is (= (branches->malli [:int]) :int))
    (is (= (branches->malli [:int :string :boolean])
           [:or :int :string :boolean]))))

(deftest literal->malli-test
  (testing "scalar literals"
    (doseq [v [42 3.14 "hello" true false :foo 'bar]]
      (is (= (literal->malli v) [:= v]))))

  (testing "literal collections/maps"
    (doseq [v [[1 2 3] '(1 2 3) #{:x :y} ["a" "b"] {:name "john"}]]
      (is (m/validate (literal->malli v) v))))

  (testing "unsupported types throw"
    (doseq [v [(File. "test") [1 (atom 2)] {:a (fn [] 1)} (atom 42) (fn [x] (* x 2))]]
      (is (thrown? Exception (literal->malli v)))))

  (testing "literal sets"
    (is (= (literal->malli #{:admin :user}) [:= #{:admin :user}]))
    (is (thrown? Exception (literal->malli #{s/Str :literal})))))

(deftest primitives->malli-test
  (testing "unwrapping single-element primitives"
    (doseq [[input expected] [[[:string] [:string]]
                              [[:int] [:int]]
                              [[:boolean] [:boolean]]
                              [[:map [:name [:string]]] [:map [:name :string]]]
                              [[:vector [:string]] [:vector :string]]
                              [[:tuple [:int] [:boolean]] [:tuple :int :boolean]]
                              [[:maybe [:string]] [:maybe :string]]
                              [[:or [:string] [:int]] [:or :string :int]]
                              [[:and [:string] [:int]] [:and :string :int]]]]
      (is (= (primitives->malli input) expected))))

  (testing "nested structures"
    (let [input [:map
                 [:user [:map [:id [:int]] [:name [:string]]]]
                 [:roles [:vector [:string]]]
                 [:active [:maybe [:boolean]]]]
          expected [:map
                    [:user [:map [:id :int] [:name :string]]]
                    [:roles [:vector :string]]
                    [:active [:maybe :boolean]]]]
      (is (= (primitives->malli input) expected))))

  (testing "optional keys and metadata"
    (let [input [:map
                 [:name {:optional true} [:string]]
                 [:settings {:optional true} [:vector [:string]]]]
          expected [:map
                    [:name {:optional true} :string]
                    [:settings {:optional true} [:vector :string]]]]
      (is (= (primitives->malli input) expected))))

  (testing "empty collections remain"
    (doseq [v [[:map] [:vector] [:or]]]
      (is (= (primitives->malli v) v))))

  (testing "complex nested example"
    (let [input [:map
                 [:id [:int]]
                 [:profile [:map [:name [:string]] [:avatar {:optional true} [:string]]]]
                 [:settings {:optional true} [:map
                                              [:theme [:string]]
                                              [:notifications {:optional true} [:boolean]]
                                              [:privacy {:optional true} [:map-of :keyword [:boolean]]]]]
                 [:social {:optional true} [:vector [:maybe [:string]]]]]
          expected [:map
                    [:id :int]
                    [:profile [:map [:name :string] [:avatar {:optional true} :string]]]
                    [:settings {:optional true}
                     [:map
                      [:theme :string]
                      [:notifications {:optional true} :boolean]
                      [:privacy {:optional true} [:map-of :keyword :boolean]]]]
                    [:social {:optional true} [:vector [:maybe :string]]]]]
      (is (= (primitives->malli input) expected)))))
