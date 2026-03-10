(ns schemallic.unit.comparer.recursive-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.comparer.recursive :refer [collection-equal? map-fields-equal?
                                          map-schema-equal?
                                          regex-schema-equal? vector-equal?]]
   [schemallic.unit.comparer.aux.core :refer [debug-fn]]
   [schemallic.unit.comparer.aux.recursive :refer [check-equal make-debug-mock
                                                   with-mock-equal]]))

(deftest regex-schema-equal?-test
  (testing "Delegates to equality function and handles various regexes"
    (doseq [[s1 s2 expected depth-inc]
            [[[:re #"test"] [:re #"test"] true 1]
             [[:re #"foo"]  [:re #"bar"]  false 1]
             [[:re #"x"]    [:re #"y"]    true 0]
             [[:re #"x"]    [:re #"y"]    false 0]]]
      (check-equal regex-schema-equal? s1 s2 expected (+ 0 depth-inc)))))

(deftest vector-equal?-test
  (testing "Vector equality for lengths, mismatches, and empty vectors"
    (doseq [[a b expected start-depth]
            [[[:1 :2 :3] [:4 :5 :6] true 0]
             [[1 2]       [1 2 3] false 0]
             [[1 2]       [3 4]   false 0]
             [[] []       true 0]]]
      (check-equal vector-equal? a b expected start-depth)))

  (testing "Calls equality function with incremented depth"
    (let [[mock-equal calls] (with-mock-equal)]
      (vector-equal? [:a :b] [:x :y] 3 debug-fn mock-equal)
      (is (= 2 (count @calls)))
      (is (every? #(= 4 (nth % 2)) @calls))))

  (testing "Calls debug function on mismatch"
    (let [{:keys [dbg mock-equal calls]} (make-debug-mock)]
      (is (false? (vector-equal? [1 2] [3 4] 0 dbg mock-equal)))
      (is (= ["Vector mismatch:" [1 2] [3 4]] (first @calls))))))

(deftest collection-equal?-test
  (testing "Collection equality, length and element mismatches"
    (doseq [[c1 c2 expected]
            [['(1 2 3) '(4 5 6) true]
             ['(1 2)   '(1 2 3) false]
             ['(1 2)   '(3 4) false]
             ['()      '() true]]]
      (check-equal collection-equal? c1 c2 expected)))

  (testing "Incremented depth passed to equality function"
    (let [[mock-equal calls] (with-mock-equal)]
      (collection-equal? '(:a :b) '(:x :y) 2 debug-fn mock-equal)
      (is (= 2 (count @calls)))
      (is (every? #(= 3 (nth % 2)) @calls))))

  (testing "Debug function called on mismatch"
    (let [{:keys [dbg mock-equal calls]} (make-debug-mock)]
      (is (false? (collection-equal? '(1 2) '(3 4) 0 dbg mock-equal)))
      (is (= ["Coll mismatch:" '(1 2) '(3 4)] (first @calls))))))

(deftest map-fields-equal?-test
  (testing "Various map-field scenarios"
    (doseq [[f1 f2 expected]
            [[[[:key1 :int] [:key2 :str]] [[:key1 :int] [:key2 :str]] true]
             [[[:key1 :int]]                 [[:key2 :str]]           false]
             [[[:key1 :int] [:key2 :str]] [[:key2 :str] [:key1 :int]] true]
             [[[:key1 :int] [:key2 :str]] [[:key1 :int] [:key2 :bool]] false]
             [[] [] true]]]
      (check-equal map-fields-equal? f1 f2 expected)))

  (testing "Debug function called on key/value mismatch"
    (doseq [[f1 f2 expected msg]
            [[[[:a :int]] [[:b :str]] false "Different map keys:"]
             [[[:key :int]] [[:key :str]] false "Mismatch at key:"]]]
      (let [{:keys [dbg mock-equal calls]} (make-debug-mock)]
        (is (= expected (map-fields-equal? f1 f2 0 dbg mock-equal)))
        (is (= 1 (count @calls)))
        (is (= msg (first (first @calls))))))))

(deftest map-schema-equal?-test
  (testing "Delegates to map-fields-equal? and handles empty schemas"
    (is (true? (map-schema-equal? [:map [:key1 :int] [:key2 :str]]
                                  [:map [:key1 :int] [:key2 :str]] 0 debug-fn (constantly true))))
    (is (true? (map-schema-equal? [:map] [:map] 0 debug-fn (constantly true)))))

  (testing "Correct field extraction for map-schema"
    (let [calls (atom [])
          mock-fields-equal? (fn [a b depth _ _] (swap! calls conj [a b depth]) true)
          schema-1 [:map [:a :int] [:b :str]]
          schema-2 [:map [:a :int] [:b :str]]]
      (with-redefs [map-fields-equal? mock-fields-equal?]
        (map-schema-equal? schema-1 schema-2 3 debug-fn (constantly true))
        (let [[fields-1 fields-2 depth] (first @calls)]
          (is (= [[:a :int] [:b :str]] fields-1))
          (is (= [[:a :int] [:b :str]] fields-2))
          (is (= 3 depth)))))))

(deftest recursive-functions-joined-test
  (testing "Integration with depth tracking across functions"
    (let [[mock-equal calls] (with-mock-equal)]
      (doseq [[f a b depth] [[regex-schema-equal? [:re #"a"] [:re #"b"] 10]
                             [vector-equal? [1] [2] 20]
                             [collection-equal? '(1) '(2) 30]]]
        (f a b depth debug-fn mock-equal))
      (let [recorded-depths (map #(nth % 2) @calls)]
        (is (every? #(some #{%} recorded-depths) [11 21 31]))))))
