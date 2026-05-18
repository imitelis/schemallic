(ns schemallic.unit.generator.error-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.generator.error :refer [validate-keys-and-depth]]))

(deftest validate-keys-and-depth-test
  (testing "Valid inputs return nil"
    (is (nil? (validate-keys-and-depth 3 2)))
    (is (nil? (validate-keys-and-depth 0 0)))
    (is (nil? (validate-keys-and-depth 5 10))))

  (testing "Negative num-keys returns an error map"
    (is (= {:error "Both num-keys and depth must be non-negative integers."
            :context {:num-keys -1 :depth 2}}
           (validate-keys-and-depth -1 2))))

  (testing "Negative depth returns an error map"
    (is (= {:error "Both num-keys and depth must be non-negative integers."
            :context {:num-keys 3 :depth -2}}
           (validate-keys-and-depth 3 -2))))

  (testing "Both num-keys and depth negative returns an error map"
    (is (= {:error "Both num-keys and depth must be non-negative integers."
            :context {:num-keys -3 :depth -5}}
           (validate-keys-and-depth -3 -5))))

  (testing "Zero values are valid"
    (is (nil? (validate-keys-and-depth 0 0)))
    (is (nil? (validate-keys-and-depth 0 5)))
    (is (nil? (validate-keys-and-depth 5 0))))

  (testing "Large positive values are valid"
    (is (nil? (validate-keys-and-depth 1000 1000)))))
