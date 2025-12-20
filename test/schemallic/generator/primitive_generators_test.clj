(ns schemallic.generator.primitive-generators-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.core :as s]
   [schemallic.generator.primitive-generators :refer [fn-preds
                                                      random-atomic-value
                                                      random-bool random-fn
                                                      random-inst
                                                      random-keyword
                                                      random-pred
                                                      random-primitive
                                                      random-set random-symbol]])
  (:import
   [java.util Date]
   [schema.core Predicate]))

(deftest random-keyword-test
  (testing "random-keyword function"
    (testing "Generates a keyword of default length"
      (let [k (random-keyword)]
        (is (keyword? k))
        (is (= 3 (count (name k))))))
    (testing "Generates a keyword of custom length"
      (let [k (random-keyword 5)]
        (is (keyword? k))
        (is (= 5 (count (name k))))))))

(deftest random-symbol-test
  (testing "random-symbol function"
    (testing "Generates a symbol of default length"
      (let [s (random-symbol)]
        (is (symbol? s))
        (is (= 3 (count (name s))))))
    (testing "Generates a symbol of custom length"
      (let [s (random-symbol 5)]
        (is (symbol? s))
        (is (= 5 (count (name s))))))))

(deftest random-bool-test
  (testing "random-bool function"
    (let [b (random-bool)]
      (is (boolean? b) "random-bool should return true or false"))))

(deftest random-inst-test
  (testing "random-inst function"
    (let [i (random-inst)]
      (is (instance? Date i)))))

(deftest random-set-test
  (testing "random-set function"
    (let [s (random-set)]
      (is (or (set? s) (nil? s)) "random-set should return a set or nil"))))

(deftest random-atomic-value-test
  (testing "random-atomic-value function"
    (let [v (random-atomic-value)]
      (is (some? v) "random-atomic-value should return a non-nil value"))))

(deftest random-primitive-test
  (testing "random-primitive function"
    (testing "Returns one of the valid primitive schema types"
      (let [v (random-primitive)]
        (is (some #{v} [s/Str s/Int s/Num s/Bool s/Keyword s/Symbol s/Uuid s/Any])
            "random-primitive should return a valid primitive type")))))

(deftest random-pred-test
  (testing "random-pred function"
    (testing "Returns a predicate function from fn-preds"
      (let [p (random-pred)]
        (is (some #{p} fn-preds) "random-pred should return a function from fn-preds")))))

(deftest random-fn-test
  (testing "random-fn function"
    (testing "Returns a schema s/pred wrapping a valid predicate"
      (let [f (random-fn)]
        (is (instance? Predicate f)
            "random-fn should return an s/pred")))))