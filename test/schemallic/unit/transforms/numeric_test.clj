(ns schemallic.unit.transforms.numeric-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.transforms.numeric :refer [decimals->count digits->count]]))

(deftest digits->count-test
  (testing "counts significant digits ignoring sign and decimal point"
    (is (= 1 (digits->count 0)))
    (is (= 1 (digits->count 5)))
    (is (= 2 (digits->count 15)))
    (is (= 4 (digits->count -1234)))
    (is (= 4 (digits->count -12.34))))

  (testing "strips leading zeros in the integer part and zeros-only mantissa"
    (is (= 1 (digits->count 100)))
    (is (= 1 (digits->count 100.0)))
    (is (= 3 (digits->count 105))))

  (testing "strips trailing zeros in the fractional part"
    (is (= 2 (digits->count 1.50)))
    (is (= 2 (digits->count 1.5000)))
    (is (= 6 (digits->count 123.456))))

  (testing "fraction-only values count significant fraction digits"
    (is (= 1 (digits->count 0.001)))
    (is (= 1 (digits->count 0.0005)))
    (is (= 3 (digits->count 0.105))))

  (testing "handles scientific notation and BigDecimal suffix"
    (is (= 1 (digits->count 1e10)))
    (is (= 2 (digits->count 1.5M)))
    (is (= 1 (digits->count 100M)))))

(deftest decimals->count-test
  (testing "counts digits after the decimal point"
    (is (= 1 (decimals->count 1.5)))
    (is (= 1 (decimals->count 1.50M)))
    (is (= 3 (decimals->count -12.345)))
    (is (= 4 (decimals->count 0.0005))))

  (testing "returns 0 when there is no decimal point"
    (is (= 0 (decimals->count 100)))
    (is (= 0 (decimals->count 0)))
    (is (= 0 (decimals->count -42))))

  (testing "handles scientific notation and BigDecimal suffix"
    (is (= 1 (decimals->count 1.5M)))
    (is (= 0 (decimals->count 1.5E10)))))
