(ns schemallic.unit.comparator.recursive-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.comparator.recursive :refer [collection-values-equal? field-values-equal?
                                            map-fields-equal?
                                            map-schema-equal?
                                            regex-schema-equal?]]
   [schemallic.unit.comparator.aux.core :refer [debug-fn]]
   [schemallic.unit.comparator.aux.recursive :refer [check-equal make-debug-mock
                                                     with-mock-equal]]))

(deftest regex-schema-equal?-test
  (testing "Delegates to equality function and handles various regexes"
    (doseq [[m1 m2 expected depth-inc]
            [[[:re #"test"] [:re #"test"] true 1]
             [[:re #"foo"]  [:re #"bar"]  false 1]
             [[:re #"x"]    [:re #"y"]    true 0]
             [[:re #"x"]    [:re #"y"]    false 0]]]
      (check-equal regex-schema-equal? m1 m2 expected (+ 0 depth-inc)))))

(deftest collection-values-equal?-test
  (testing "Collection equality, length and element mismatches"
    (doseq [[m1 m2 expected]
            [['(1 2 3)    '(4 5 6) true]
             ['(1 2)      '(1 2 3) false]
             ['(1 2)      '(3 4)   false]
             ['()         '()      true]
             [[:1 :2 :3]  [:4 :5 :6] true]
             [[1 2]       [1 2 3] false]
             [[1 2]       [3 4]   false]
             [[]          []      true]]]
      (check-equal collection-values-equal? m1 m2 expected)))

  (testing "Incremented depth passed to equality function"
    (let [[mock-equal calls] (with-mock-equal)]
      (collection-values-equal? '(:a :b) '(:x :y) 2 debug-fn mock-equal)
      (is (= 2 (count @calls)))
      (is (every? #(= 3 (nth % 2)) @calls)))
    (let [[mock-equal calls] (with-mock-equal)]
      (collection-values-equal? [:a :b] [:x :y] 3 debug-fn mock-equal)
      (is (= 2 (count @calls)))
      (is (every? #(= 4 (nth % 2)) @calls))))

  (testing "Debug function called on mismatch"
    (doseq [[m1 m2] [[[1 2] [3 4]]
                     ['(1 2) '(3 4)]]]
      (let [{:keys [debug mock-equal calls]} (make-debug-mock)]
        (is (false? (collection-values-equal? m1 m2 0 debug mock-equal)))
        (is (= ["Coll mismatch:" m1 m2] (first @calls)))))))

(deftest field-values-equal?-test
  (testing "all keys match"
    (let [mock-equal (fn [a b _] (= a b))]
      (is (true? (field-values-equal? [:a :b] {:a 1 :b 2} {:a 1 :b 2} 0 debug-fn mock-equal)))))

  (testing "key mismatch returns false"
    (let [mock-equal (fn [a b _] (= a b))]
      (is (false? (field-values-equal? [:a :b] {:a 1 :b 2} {:a 9 :b 2} 0 debug-fn mock-equal)))))

  (testing "empty key seq returns true"
    (is (true? (field-values-equal? [] {:a 1} {:a 1} 0 debug-fn (constantly true)))))

  (testing "depth is incremented when calling equal-fn"
    (let [[mock-equal calls] (with-mock-equal)]
      (field-values-equal? [:x :y] {:x 1 :y 2} {:x 1 :y 2} 5 debug-fn mock-equal)
      (is (= 2 (count @calls)))
      (is (every? #(= 6 (nth % 2)) @calls))))

  (testing "debug function called on mismatch"
    (let [{:keys [debug mock-equal calls]} (make-debug-mock)]
      (is (false? (field-values-equal? [:a] {:a 1} {:a 2} 0 debug mock-equal)))
      (is (= ["Mismatch at key:" :a] (first @calls)))))

  (testing "missing key handled via equal-fn"
    (let [mock-equal (fn [a b _] (= a b))]
      (is (false? (field-values-equal? [:a] {:a 1} {} 0 debug-fn mock-equal))))))

(deftest map-fields-equal?-test
  (testing "Various map-field scenarios"
    (doseq [[entries1 entries2 expected]
            [[[[:key1 :int] [:key2 :str]] [[:key1 :int] [:key2 :str]] true]
             [[[:key1 :int]]                 [[:key2 :str]]           false]
             [[[:key1 :int] [:key2 :str]] [[:key2 :str] [:key1 :int]] true]
             [[[:key1 :int] [:key2 :str]] [[:key1 :int] [:key2 :bool]] false]
             [[] [] true]]]
      (check-equal map-fields-equal? entries1 entries2 expected)))

  (testing "Debug function called on key/value mismatch"
    (doseq [[entries1 entries2 expected msg]
            [[[[:a :int]] [[:b :str]] false "Different map keys:"]
             [[[:key :int]] [[:key :str]] false "Mismatch at key:"]]]
      (let [{:keys [debug mock-equal calls]} (make-debug-mock)]
        (is (= expected (map-fields-equal? entries1 entries2 0 debug mock-equal)))
        (is (= 1 (count @calls)))
        (is (= msg (first (first @calls)))))))

  (testing "3-element optional-key entries extract schema value correctly"
    (let [mock-equal (fn [m1 m2 _depth] (= m1 m2))]
      (is (true? (map-fields-equal? [[:name {:optional true} :string]]
                                    [[:name {:optional true} :string]] 0 debug-fn mock-equal)))
      (is (true? (map-fields-equal? [[:age :int] [:name {:optional true} :string]]
                                    [[:name {:optional true} :string] [:age :int]] 0 debug-fn mock-equal)))
      (is (false? (map-fields-equal? [[:name {:optional true} :string]]
                                     [[:name {:optional true} :int]] 0 debug-fn mock-equal))))))

(deftest map-schema-equal?-test
  (testing "Delegates to map-fields-equal? and handles empty schemas"
    (is (true? (map-schema-equal? [:map [:key1 :int] [:key2 :str]]
                                  [:map [:key1 :int] [:key2 :str]] 0 debug-fn (constantly true))))
    (is (true? (map-schema-equal? [:map] [:map] 0 debug-fn (constantly true)))))

  (testing "Correct field extraction for map-schema"
    (let [calls (atom [])
          mock-fields-equal? (fn [m1 m2 depth _debug _equal] (swap! calls conj [m1 m2 depth]) true)
          m1 [:map [:a :int] [:b :str]]
          m2 [:map [:a :int] [:b :str]]]
      (with-redefs [map-fields-equal? mock-fields-equal?]
        (map-schema-equal? m1 m2 3 debug-fn (constantly true))
        (let [[entries1 entries2 depth] (first @calls)]
          (is (= [[:a :int] [:b :str]] entries1))
          (is (= [[:a :int] [:b :str]] entries2))
          (is (= 3 depth)))))))

(deftest recursive-functions-joined-test
  (testing "Integration with depth tracking across functions"
    (let [[mock-equal calls] (with-mock-equal)]
      (doseq [[f m1 m2 depth] [[regex-schema-equal? [:re #"a"] [:re #"b"] 10]
                               [collection-values-equal? [1] [2] 20]
                               [collection-values-equal? '(1) '(2) 30]]]
        (f m1 m2 depth debug-fn mock-equal))
      (let [recorded-depths (map #(nth % 2) @calls)]
        (is (every? #(some #{%} recorded-depths) [11 21 31]))))))
