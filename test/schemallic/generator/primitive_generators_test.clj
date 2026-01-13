(ns schemallic.generator.primitive-generators-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.generator.primitive-generators :refer [prim-preds
                                                      random-atomic-value
                                                      random-bool random-fn
                                                      random-inst
                                                      random-keyword
                                                      random-pred random-set
                                                      random-symbol]]
   [schemallic.validators.schema :refer [atomic-value?]])
  (:import
   [java.util Date]
   [schema.core Predicate]))

(deftest random-keyword-test
  (testing "Generates a keyword of default length"
    (let [k (random-keyword)]
      (is (keyword? k))
      (is (= 3 (count (name k))))))

  (testing "Generates a keyword of custom length"
    (let [k (random-keyword 5)]
      (is (keyword? k))
      (is (= 5 (count (name k)))))))

(deftest random-symbol-test
  (testing "Generates a symbol of default length"
    (let [s (random-symbol)]
      (is (symbol? s))
      (is (= 3 (count (name s))))))

  (testing "Generates a symbol of custom length"
    (let [s (random-symbol 5)]
      (is (symbol? s))
      (is (= 5 (count (name s)))))))

(deftest random-bool-test
  (testing "Returns a boolean value"
    (let [b (random-bool)]
      (is (boolean? b) "random-bool should return true or false"))))

(deftest random-inst-test
  (testing "Returns a java.util.Date instance"
    (let [i (random-inst)]
      (is (instance? Date i) "random-inst should return a Date instance"))))

(deftest random-set-test
  (testing "Returns either a set or nil"
    (let [s (random-set)]
      (is (or (set? s) (nil? s)) "random-set should return a set or nil"))))

(deftest random-atomic-value-test
  (testing "Returns a valid atomic value"
    (let [v (random-atomic-value)]
      (is (atomic-value? v) "random-atomic-value should return a valid atomic value"))))

(deftest random-pred-test
  (testing "Returns a predicate function from prim-preds"
    (let [p (random-pred)]
      (is (some #{p} prim-preds) "random-pred should return a function from prim-preds"))))

(deftest random-fn-test
  (testing "Returns a schema s/pred wrapping a valid predicate"
    (let [f (random-fn)]
      (is (instance? Predicate f)
          "random-fn should return an s/pred"))))