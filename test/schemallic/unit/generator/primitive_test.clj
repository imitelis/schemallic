(ns schemallic.unit.generator.primitive-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.checks.schema :refer [atomic-value?]]
   [schemallic.generator.primitive :refer [prim-preds
                                           random-atomic-value
                                           random-bool
                                           random-float
                                           random-fn
                                           random-inst
                                           random-integer
                                           random-keyword
                                           random-pred
                                           random-set
                                           random-string
                                           random-symbol]])
  (:import
   [java.util Date]
   [schema.core Predicate]))

(deftest random-integer-test
  (testing "Generates a random integer with 1–5 digits"
    (let [n (random-integer)]
      (is (integer? n))
      (is (<= 0 (abs n) 99999)))))

(deftest random-float-test
  (testing "Generates a random float with integer part 1–5 digits"
    (let [f (random-float)
          int-part (int (abs f))]
      (is (float? f))
      (is (<= 0 int-part 99999)))))

(deftest random-string-test
  (testing "Generates a random string of length 1–7"
    (let [s (random-string)]
      (is (string? s))
      (is (<= 1 (count s) 7)))))

(deftest random-keyword-test
  (testing "Generates a keyword of default random length"
    (let [k (random-keyword)]
      (is (keyword? k))
      (is (<= 1 (count (name k)) 7)))))

(deftest random-symbol-test
  (testing "Generates a symbol of default random length"
    (let [s (random-symbol)]
      (is (symbol? s))
      (is (<= 1 (count (name s)) 7)))))

(deftest random-bool-test
  (testing "Returns a boolean value"
    (let [b (random-bool)]
      (is (boolean? b)
          "random-bool should return true or false"))))

(deftest random-inst-test
  (testing "Returns a java.util.Date instance"
    (let [i (random-inst)]
      (is (instance? Date i)
          "random-inst should return a Date instance"))))

(deftest random-set-test
  (testing "Returns either a set or nil"
    (let [s (random-set)]
      (is (or (set? s) (nil? s))
          "random-set should return a set or nil"))))

(deftest random-atomic-value-test
  (testing "Returns a valid atomic value"
    (let [v (random-atomic-value)]
      (is (or (atomic-value? v)
              (class? v)
              (and (set? v) (every? #(or (atomic-value? %) (class? %) (nil? %)) v)))
          "random-atomic-value should return a valid atomic value, class, or set"))))

(deftest random-pred-test
  (testing "Returns a predicate function from prim-preds"
    (let [p (random-pred)]
      (is (some #{p} prim-preds)
          "random-pred should return a function from prim-preds"))))

(deftest random-fn-test
  (testing "Returns a schema s/pred wrapping a valid predicate"
    (let [f (random-fn)]
      (is (instance? Predicate f)
          "random-fn should return an s/pred"))))