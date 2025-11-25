(ns schemallic.interop.malli-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [malli.core :as m]
   [schemallic.interop.malli :refer [literal->malli]]))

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
