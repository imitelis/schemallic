(ns schemallic.interop.malli-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [malli.core :as m]
   [schemallic.interop.malli :refer [combine-branches
                                     literal->malli
                                     unwrap-primitives]])
  (:import [java.io File]
           [java.util Date]))

(deftest combine-branches-test
  (testing "Empty vector returns [:any]"
    (is (= (combine-branches []) [:any])))
  (testing "Single-element vector returns the element itself"
    (is (= (combine-branches [:int]) :int)))
  (testing "Multiple elements are combined into [:or ...]"
    (is (= (combine-branches [:int :string :boolean])
           [:or :int :string :boolean]))))

(deftest literal->malli-test
  (testing "Simple scalar literals"
    (is (= (literal->malli 42) [:= 42]))
    (is (= (literal->malli 3.14) [:= 3.14]))
    (is (= (literal->malli "hello") [:= "hello"]))
    (is (= (literal->malli true) [:= true]))
    (is (= (literal->malli false) [:= false]))
    (is (= (literal->malli :foo) [:= :foo]))
    (is (= (literal->malli 'bar) [:= 'bar])))

  (testing "Pure literal collections allowed"
    (doseq [v [[1 2 3]
               {:a 1 :b 2}
               #{:x :y}
               '(1 2 3)]]
      (is (m/validate (literal->malli v) v))))

  (testing "Unsupported types should throw"
    (is (thrown? Exception (literal->malli (Date.))))
    (is (thrown? Exception (literal->malli (File. "test"))))
    (is (thrown? Exception (literal->malli [1 (atom 2)])))
    (is (thrown? Exception (literal->malli {:a (fn [] 1)})))
    (is (thrown? Exception (literal->malli (atom 42))))
    (is (thrown? Exception (literal->malli (fn [x] (* x 2)))))))

(deftest unwrap-primitives-test
  (testing "Top-level single-element primitive should remain"
    (is (= (unwrap-primitives [:string])
           [:string])))

  (testing "Nested map value single-element primitive should unwrap"
    (is (= (unwrap-primitives [:map [:name [:string]]])
           [:map [:name :string]])))

  (testing "Nested maps deeper"
    (is (= (unwrap-primitives
            [:map [:user [:map [:id [:int]] [:name [:string]]]]])
           [:map [:user [:map [:id :int] [:name :string]]]])))

  (testing "Map-of unwrapping"
    (is (= (unwrap-primitives [:map-of :keyword [:string]])
           [:map-of :keyword :string])))

  (testing "Vector of primitives"
    (is (= (unwrap-primitives [:vector [:string]])
           [:vector :string])))

  (testing "Tuple with single-element primitives"
    (is (= (unwrap-primitives [:tuple [:int] [:boolean]])
           [:tuple :int :boolean])))

  (testing "Set of single-element primitives"
    (is (= (unwrap-primitives [:set [:int]])
           [:set :int])))

  (testing "Nested tuples and vectors"
    (is (= (unwrap-primitives
            [:vector [:tuple [:boolean] [:string]]])
           [:vector [:tuple :boolean :string]])))

  (testing "Maybe unwrapping"
    (is (= (unwrap-primitives [:maybe [:string]])
           [:maybe :string])))

  (testing "Or unwrapping"
    (is (= (unwrap-primitives [:or [:string] [:int]])
           [:or :string :int])))

  (testing "And unwrapping"
    (is (= (unwrap-primitives [:and [:string] [:int]])
           [:and :string :int])))

  (testing "Combination of nested structures"
    (is (= (unwrap-primitives
            [:map
             [:user [:map [:id [:int]] [:name [:string]]]]
             [:roles [:vector [:string]]]
             [:active [:maybe [:boolean]]]])
           [:map
            [:user [:map [:id :int] [:name :string]]]
            [:roles [:vector :string]]
            [:active [:maybe :boolean]]]))))
