(ns schemallic.interop.malli-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.interop.malli :refer [literal->malli]])
  (:import
   [java.io File]
   [java.util Date]))

(deftest test-literal->malli
  (testing "simple scalar literals"
    (is (= (literal->malli 42) [:= 42]))
    (is (= (literal->malli 3.14) [:= 3.14]))
    (is (= (literal->malli "hello") [:= "hello"]))
    (is (= (literal->malli true) [:= true]))
    (is (= (literal->malli false) [:= false]))
    (is (= (literal->malli :foo) [:= :foo]))
    (is (= (literal->malli 'bar) [:= 'bar])))

  (testing "unsupported types should throw"
    (is (thrown? Exception (literal->malli (Date.))))
    (is (thrown? Exception (literal->malli (File. "test"))))
    (is (thrown? Exception (literal->malli {})))
    (is (thrown? Exception (literal->malli [])))
    (is (thrown? Exception (literal->malli #{})))
    (is (thrown? Exception (literal->malli (atom 42))))
    (is (thrown? Exception (literal->malli (fn [x] (* x 2)))))))
