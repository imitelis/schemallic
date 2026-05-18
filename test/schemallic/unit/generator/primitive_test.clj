(ns schemallic.unit.generator.primitive-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.checks.base :refer [atomic-value?]]
   [schemallic.checks.schema :refer [schema-primitive?]]
   [schemallic.generator.primitive :refer [random-atomic-value random-bool
                                           random-float random-fn random-inst
                                           random-integer random-keyword
                                           random-pred random-set
                                           random-string random-symbol]]
   [schemallic.types.schema :refer [SPrimPreds]])
  (:import
   [java.util Date]
   [schema.core Predicate]))

(deftest random-integer-test
  (testing "Generates a random integer with 1–5 digits"
    (let [intgr (random-integer)]
      (is (integer? intgr))
      (is (<= 0 (abs intgr) 99999)))))

(deftest random-float-test
  (testing "Generates a random float with integer part 1–5 digits"
    (let [float-part (random-float)
          int-part (int (abs float-part))]
      (is (float? float-part))
      (is (<= 0 int-part 99999)))))

(deftest random-string-test
  (testing "Generates a random string of length 1–7"
    (let [strng (random-string)]
      (is (string? strng))
      (is (<= 1 (count strng) 7)))))

(deftest random-keyword-test
  (testing "Generates a keyword of default random length"
    (let [kword (random-keyword)]
      (is (keyword? kword))
      (is (<= 1 (count (name kword)) 7)))))

(deftest random-symbol-test
  (testing "Generates a symbol of default random length"
    (let [symbl (random-symbol)]
      (is (symbol? symbl))
      (is (<= 1 (count (name symbl)) 7)))))

(deftest random-bool-test
  (testing "Returns a boolean value"
    (let [bool (random-bool)]
      (is (not (nil? bool)))
      (is (boolean? bool)
          "random-bool should return true or false"))))

(deftest random-inst-test
  (testing "Returns a java.util.Date instance"
    (let [inst (random-inst)]
      (is (not (nil? inst)))
      (is (instance? Date inst)
          "random-inst should return a Date instance"))))

(deftest random-set-test
  (testing "Returns either a set or nil"
    (let [setv (random-set)]
      (is (or (not (list? setv)) (nil? setv)))
      (is (or (set? setv) (nil? setv))
          "random-set should return a set or nil"))))

(deftest random-atomic-value-test
  (testing "Returns a valid atomic value or schema"
    (let [value (random-atomic-value)]
      (is (not (fn? value)))
      (is (or (atomic-value? value)
              (class? value)
              (and (set? value) (every? #(or (schema-primitive? %)
                                             (atomic-value? %)
                                             (class? %)) value)))
          "random-atomic-value should return a valid atomic value, class, or set"))))

(deftest random-pred-test
  (testing "Returns a predicate function from SPrimPreds"
    (let [pred (random-pred)]
      (is (some #{pred} SPrimPreds)
          "random-pred should return a function from SPrimPreds"))))

(deftest random-fn-test
  (testing "Returns a schema s/pred wrapping a valid predicate"
    (let [func (random-fn)]
      (is (instance? Predicate func)
          "random-fn should return an s/pred"))))
