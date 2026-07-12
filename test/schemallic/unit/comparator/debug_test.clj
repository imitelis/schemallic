(ns schemallic.unit.comparator.debug-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.comparator.debug :refer [debug-mismatch make-debug-printer]]))

(deftest make-debug-printer-test
  (testing "prints with correct indentation"
    (let [printr (make-debug-printer 2)
          output  (with-out-str
                    (printr "hello" 42))]
      (is (= "     hello 42\n" output))))

  (testing "depth 0 prints without indentation"
    (let [printr (make-debug-printer 0)
          output  (with-out-str
                    (printr "x"))]
      (is (= " x\n" output)))))

(deftest debug-mismatch-test
  (testing "returns false and forwards arguments to print-fn"
    (let [called-with (atom nil)
          fake-print (fn [& args]
                       (reset! called-with args))
          result (debug-mismatch fake-print
                                 "Mismatch:"
                                 1 2 3)]
      (is (= false result))
      (is (= ["Mismatch:" 1 2 3] @called-with))))

  (testing "works with real debug printr"
    (let [printr (make-debug-printer 1)
          output  (with-out-str
                    (debug-mismatch printr
                                    "Mismatch"
                                    :a :b))]
      (is (= "   Mismatch :a :b\n" output)))))
