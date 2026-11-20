(ns schemallic.unit.generator.numeric-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.generator.numeric :refer [numeric-hints round-fmap]]))

(deftest round-fmap-test
  (testing "returns a function of n"
    (is (fn? (round-fmap 0)))
    (is (fn? (round-fmap 2))))

  (testing "rounds positive values to n decimal places"
    (let [fmap (round-fmap 2)]
      (is (= 1.23 (fmap 1.234)))
      (is (= 1.24 (fmap 1.236))))
    (is (= 3.142 ((round-fmap 3) 3.14159))))

  (testing "rounds negative values"
    (let [fmap (round-fmap 2)]
      (is (= -1.23 (fmap -1.234)))
      (is (= -1.24 (fmap -1.236)))))

  (testing "handles whole numbers and zero"
    (let [fmap (round-fmap 2)]
      (is (= 100.0 (fmap 100)))
      (is (= 0.0 (fmap 0)))))

  (testing "zero decimal places rounds to an integer-valued double"
    (let [fmap (round-fmap 0)]
      (is (= 4.0 (fmap 3.7)))
      (is (= -4.0 (fmap -3.7))))))

(deftest numeric-hints-test
  (testing "returns base unchanged when no applicable props"
    (is (= :int (numeric-hints :int {} :int)))
    (is (= [:int] (numeric-hints [:int] {:positive true} :int)))
    (is (= [:double] (numeric-hints [:double] {:positive true} :double)))))

(deftest numeric-hints-max-digits-test
  (testing ":max-digits bounds magnitude via :gen/schema on keyword base"
    (is (= [:int {:gen/schema [:int {:min -999 :max 999}]}]
           (numeric-hints :int {:max-digits 3} :int)))
    (is (= [:int {:gen/schema [:int {:min -9 :max 9}]}]
           (numeric-hints :int {:max-digits 1} :int)))
    (is (= [:long {:gen/schema [:long {:min -999 :max 999}]}]
           (numeric-hints :long {:max-digits 3} :long))))

  (testing ":max-digits on vector base keeps the tag shape"
    (is (= [:int {:gen/schema [:int {:min -99 :max 99}]}]
           (numeric-hints [:int] {:max-digits 2} :int)))
    (is (= [:long {:gen/schema [:long {:min -9 :max 9}]}]
           (numeric-hints :long {:max-digits 1} :long)))))

(deftest numeric-hints-decimal-places-test
  (testing ":decimal-places attaches a rounding :gen/fmap on doubles"
    (let [[schema-type props] (numeric-hints :double {:decimal-places 2} :double)]
      (is (= :double schema-type))
      (is (fn? (:gen/fmap props)))
      (is (= 1.23 ((:gen/fmap props) 1.234))))))

(deftest numeric-hints-composition-test
  (testing ":decimal-places is skipped for ints/longs"
    (is (= :int (numeric-hints :int {:decimal-places 2} :int)))
    (is (= :long (numeric-hints :long {:decimal-places 2} :long))))

  (testing ":max-digits and :decimal-places compose"
    (let [[schema-type props] (numeric-hints :double {:max-digits 3 :decimal-places 2} :double)]
      (is (= :double schema-type))
      (is (= [:double {:min -999 :max 999}] (:gen/schema props)))
      (is (fn? (:gen/fmap props))))))
