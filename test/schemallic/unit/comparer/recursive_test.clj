(ns schemallic.unit.comparer.recursive-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.comparer.recursive :refer [collection-equal? map-fields-equal?
                                          map-schema-equal?
                                          regex-schema-equal? vector-equal?]]
   [schemallic.unit.comparer.aux.core :refer [debug-fn]]
   [schemallic.unit.comparer.aux.recursive :refer [with-mock-equal]]))

(deftest regex-schema-equal?-test
  (testing "Delegates to equality function with incremented depth and extracts pattern"
    (doseq [[schema-a schema-b expected depth-inc]
            [[[:re #"test"] [:re #"test"] true 1]
             [[:re #"foo"] [:re #"bar"] false 1]]]
      (let [[mock-equal calls] (with-mock-equal :always-return expected)]
        (is (= expected (regex-schema-equal? schema-a schema-b 5 debug-fn mock-equal)))
        (let [[a b depth] (first @calls)]
          (is (= (str (second schema-a)) (str a)))
          (is (= (str (second schema-b)) (str b)))
          (is (= (+ 5 depth-inc) depth))))))

  (testing "Returns actual equality result"
    (doseq [[schema-a schema-b expected]
            [[[:re #"x"] [:re #"y"] true]
             [[:re #"x"] [:re #"y"] false]]]
      (let [[mock-equal _] (with-mock-equal :always-return expected)]
        (is (= expected (regex-schema-equal? schema-a schema-b 0 debug-fn mock-equal)))))))

(deftest vector-equal?-test
  (testing "Vector equality, length mismatch, element mismatch, and empty vectors"
    (doseq [[a b expected _ start-depth]
            [[[:1 :2 :3] [:4 :5 :6] true 0 0]
             [[1 2] [1 2 3] false 0 0]
             [[1 2] [3 4] false 0 0]
             [[] [] true 0 0]]]
      (let [[mock-equal _] (with-mock-equal :always-return expected)]
        (is (= expected (vector-equal? a b start-depth debug-fn mock-equal))))))

  (testing "Calls equality function with incremented depth"
    (let [[mock-equal calls] (with-mock-equal)]
      (vector-equal? [:a :b] [:x :y] 3 debug-fn mock-equal)
      (is (= 2 (count @calls)))
      (is (every? #(= 4 (nth % 2)) @calls))))

  (testing "Calls debug function on mismatch"
    (let [debug-calls (atom [])
          dbg (fn [& args] (swap! debug-calls conj args))
          mock-equal (constantly false)]
      (is (false? (vector-equal? [1 2] [3 4] 0 dbg mock-equal)))
      (let [[msg a b] (first @debug-calls)]
        (is (= "Vector mismatch:" msg))
        (is (= [1 2] a))
        (is (= [3 4] b))))))

(deftest collection-equal?-test
  (doseq [[coll-a coll-b expected]
          [['(1 2 3) '(4 5 6) true]
           ['(1 2) '(1 2 3) false]
           ['(1 2) '(3 4) false]
           ['() '() true]]]
    (let [[mock-equal _] (with-mock-equal :always-return expected)]
      (is (= expected (collection-equal? coll-a coll-b 0 debug-fn mock-equal)))))

  (testing "Incremented depth passed to equality function"
    (let [[mock-equal calls] (with-mock-equal)]
      (collection-equal? '(:a :b) '(:x :y) 2 debug-fn mock-equal)
      (is (= 2 (count @calls)))
      (is (every? #(= 3 (nth % 2)) @calls))))

  (testing "Debug function called on mismatch"
    (let [dbg-calls (atom [])
          dbg (fn [& args] (swap! dbg-calls conj args))
          mock-equal (constantly false)]
      (is (false? (collection-equal? '(1 2) '(3 4) 0 dbg mock-equal)))
      (let [[msg a b] (first @dbg-calls)]
        (is (= "Coll mismatch:" msg))
        (is (= '(1 2) a))
        (is (= '(3 4) b))))))

(deftest map-fields-equal?-test
  (testing "Various map-field scenarios"
    (doseq [[fields-a fields-b expected]
            [[[[:key1 :int] [:key2 :str]] [[:key1 :int] [:key2 :str]] true]
             [[[:key1 :int]] [[:key2 :str]] false]
             [[[:key1 :int] [:key2 :str]] [[:key2 :str] [:key1 :int]] true]
             [[[:key1 :int] [:key2 :str]] [[:key1 :int] [:key2 :bool]] false]
             [[] [] true]]]
      (let [[mock-equal _] (with-mock-equal :always-return expected)]
        (is (= expected (map-fields-equal? fields-a fields-b 0 debug-fn mock-equal))))))

  (testing "Debug function called on key/value mismatch"
    (doseq [[fields-a fields-b expected msg]
            [[[[:a :int]] [[:b :str]] false "Different map keys:"]
             [[[:key :int]] [[:key :str]] false "Mismatch at key:"]]]
      (let [dbg-calls (atom [])
            dbg (fn [& args] (swap! dbg-calls conj args))
            mock-equal (constantly false)]
        (is (= expected (map-fields-equal? fields-a fields-b 0 dbg mock-equal)))
        (is (= 1 (count @dbg-calls)))
        (is (= msg (first (first @dbg-calls))))))))

(deftest map-schema-equal?-test
  (testing "Delegates to map-fields-equal? and handles empty schemas"
    (let [mock-equal-fn (constantly true)
          debug-fn debug-fn]
      (is (true? (map-schema-equal? [:map [:key1 :int] [:key2 :str]]
                                    [:map [:key1 :int] [:key2 :str]] 0 debug-fn mock-equal-fn)))
      (is (true? (map-schema-equal? [:map] [:map] 0 debug-fn mock-equal-fn)))))

  (testing "Correct field extraction for map-schema"
    (let [calls (atom [])
          mock-fields-equal? (fn [a b depth _ _] (swap! calls conj [a b depth]) true)
          schema-a [:map [:a :int] [:b :str]]
          schema-b [:map [:a :int] [:b :str]]]
      (with-redefs [map-fields-equal? mock-fields-equal?]
        (map-schema-equal? schema-a schema-b 3 debug-fn (constantly true))
        (is (= 1 (count @calls)))
        (let [[fields-a fields-b depth] (first @calls)]
          (is (= [[:a :int] [:b :str]] fields-a))
          (is (= [[:a :int] [:b :str]] fields-b))
          (is (= 3 depth)))))))

(deftest recursive-functions-joined-test
  (testing "Integration with depth tracking"
    (let [[mock-equal calls] (with-mock-equal)]
      (regex-schema-equal? [:re #"a"] [:re #"b"] 10 debug-fn mock-equal)
      (vector-equal? [1] [2] 20 debug-fn mock-equal)
      (collection-equal? '(1) '(2) 30 debug-fn mock-equal)
      (let [recorded-depths (map #(nth % 2) @calls)]
        (is (some #(= % 11) recorded-depths))
        (is (some #(= % 21) recorded-depths))
        (is (some #(= % 31) recorded-depths))))))