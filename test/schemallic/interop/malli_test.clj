(ns schemallic.interop.malli-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [malli.core :as m]
   [schemallic.interop.malli :refer [literal->malli unwrap-primitives]]))

(deftest test-literal->malli
  (testing "simple scalar literals"
    (is (= (literal->malli 42) [:= 42]))
    (is (= (literal->malli 3.14) [:= 3.14]))
    (is (= (literal->malli "hello") [:= "hello"]))
    (is (= (literal->malli true) [:= true]))
    (is (= (literal->malli false) [:= false]))
    (is (= (literal->malli :foo) [:= :foo]))
    (is (= (literal->malli 'bar) [:= 'bar])))

  (testing "pure literal collections allowed"
    (doseq [v [[1 2 3]
               {:a 1 :b 2}
               #{:x :y}
               '(1 2 3)]]
      (is (m/validate (literal->malli v) v))))

  (testing "unsupported types should throw"
    (is (thrown? Exception (literal->malli (java.util.Date.))))
    (is (thrown? Exception (literal->malli (java.io.File. "test"))))
    (is (thrown? Exception (literal->malli [1 (atom 2)])))
    (is (thrown? Exception (literal->malli {:a (fn [] 1)})))
    (is (thrown? Exception (literal->malli (atom 42))))
    (is (thrown? Exception (literal->malli (fn [x] (* x 2)))))))

(deftest unwrap-primitives-test
  (testing "top-level single-element primitive should remain"
    (is (= (unwrap-primitives [:string])
           [:string])))

  (testing "nested map value single-element primitive should unwrap"
    (is (= (unwrap-primitives [:map [:name [:string]]])
           [:map [:name :string]])))

  (testing "nested maps deeper"
    (is (= (unwrap-primitives
            [:map [:user [:map [:id [:int]] [:name [:string]]]]])
           [:map [:user [:map [:id :int] [:name :string]]]])))

  (testing "map-of unwrapping"
    (is (= (unwrap-primitives [:map-of :keyword [:string]])
           [:map-of :keyword :string])))

  (testing "vector of primitives"
    (is (= (unwrap-primitives [:vector [:string]])
           [:vector :string])))

  (testing "tuple with single-element primitives"
    (is (= (unwrap-primitives [:tuple [:int] [:boolean]])
           [:tuple :int :boolean])))

  (testing "set of single-element primitives"
    (is (= (unwrap-primitives [:set [:int]])
           [:set :int])))

  (testing "nested tuples and vectors"
    (is (= (unwrap-primitives
            [:vector [:tuple [:boolean] [:string]]])
           [:vector [:tuple :boolean :string]])))

  (testing "maybe unwrapping"
    (is (= (unwrap-primitives [:maybe [:string]])
           [:maybe :string])))

  (testing "or unwrapping"
    (is (= (unwrap-primitives [:or [:string] [:int]])
           [:or :string :int])))

  (testing "and unwrapping"
    (is (= (unwrap-primitives [:and [:string] [:int]])
           [:and :string :int])))

  (testing "combination of nested structures"
    (is (= (unwrap-primitives
            [:map
             [:user [:map [:id [:int]] [:name [:string]]]]
             [:roles [:vector [:string]]]
             [:active [:maybe [:boolean]]]])
           [:map
            [:user [:map [:id :int] [:name :string]]]
            [:roles [:vector :string]]
            [:active [:maybe :boolean]]]))))
