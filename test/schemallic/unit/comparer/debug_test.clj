(ns schemallic.unit.comparer.debug-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.comparer.debug :as debug]))

(deftest make-debug-printer-test
  (testing "prints with correct indentation"
    (let [printer (debug/make-debug-printer 2)
          output  (with-out-str
                    (printer "hello" 42))]
      (is (= "     hello 42\n" output))))

  (testing "depth 0 prints without indentation"
    (let [printer (debug/make-debug-printer 0)
          output  (with-out-str
                    (printer "x"))]
      (is (= " x\n" output)))))

(deftest debug-mismatch-test
  (testing "returns false and forwards arguments to print-fn"
    (let [called-with (atom nil)
          fake-printer (fn [& args]
                         (reset! called-with args))
          result (debug/debug-mismatch fake-printer
                                       "Mismatch:"
                                       1 2 3)]
      (is (= false result))
      (is (= ["Mismatch:" 1 2 3] @called-with))))

  (testing "works with real debug printer"
    (let [printer (debug/make-debug-printer 1)
          output  (with-out-str
                    (debug/debug-mismatch printer
                                          "Mismatch"
                                          :a :b))]
      (is (= "   Mismatch :a :b\n" output)))))