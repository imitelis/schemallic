(ns schemallic.unit.comparator.loose-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.comparator.loose :refer [enum-schema-equiv? map-fields-equiv?
                                        map-schema-equiv?]]
   [schemallic.unit.comparator.aux.core :refer [debug-fn]]
   [schemallic.unit.comparator.aux.loose :refer [check-equal make-debug-mock]]))

(deftest enum-schema-equiv?-test
  (testing "Basic equivalence"
    (doseq [[m1 m2 expected]
            [[[:enum :a :b :c] [:enum :a :b :c] true]
             [[:enum :a :b :c] [:enum :c :b :a] true]
             [[:enum :a :b] [:enum :a :b :c] true]
             [[:enum :a :b :c] [:enum :a :b] true]
             [[:enum :a :b] [:enum :c :d] false]
             [[:enum :a :b :c] [:enum :b :c :d] false]
             [[:enum] [:enum] true]
             [[:enum] [:enum :a] true]
             [[:enum :a] [:enum] true]
             [[:enum :a 42 "str"] [:enum :a 42 "str" true] true]
             [[:enum :a 42] [:enum "str" true] false]]]
      (check-equal enum-schema-equiv? m1 m2 expected)))

  (testing "Duplicates handled correctly"
    (is (true? (enum-schema-equiv? [:enum :a :b :a] [:enum :a :b :c] debug-fn))))

  (testing "Debug function called on incompatibility"
    (let [{:keys [debug calls]} (make-debug-mock)]
      (is (false? (enum-schema-equiv? [:enum :a :b] [:enum :c :d] debug)))
      (is (= ["Enum incompatible:" [:enum :a :b] [:enum :c :d]] (first @calls))))))

(deftest map-fields-equiv?-test
  (let [mock-equal (fn [m1 m2 _depth] (= m1 m2))]
    (testing "Identical fields, extra keys, and reordered fields"
      (doseq [[entries1 entries2 expected]
              [[[[:k1 :int] [:k2 :str]] [[:k1 :int] [:k2 :str]] true]
               [[[:k1 :int] [:k2 :str] [:extra :bool]] [[:k1 :int] [:k2 :str]] true]
               [[[:k1 :int] [:k2 :str]] [[:k1 :int] [:k2 :str] [:extra :bool]] true]]]
        (is (= expected (map-fields-equiv? entries1 entries2 0 debug-fn mock-equal)))))

    (testing "Different field order and no common keys"
      (is (true? (map-fields-equiv? [[:a :int] [:b :str]] [[:b :str] [:a :int]] 0 debug-fn mock-equal)))
      (is (true? (map-fields-equiv? [[:a :int]] [[:b :str]] 0 debug-fn mock-equal))))

    (testing "Common keys with different values fail"
      (let [called (atom 0)
            fail-fn (fn [_m1 _m2 _depth] (swap! called inc) false)]
        (is (false? (map-fields-equiv? [[:k :int]] [[:k :str]] 0 debug-fn fail-fn)))
        (is (= 1 @called))))

    (testing "Depth increment passed to equality function"
      (let [depths (atom [])]
        (map-fields-equiv? [[:k1 :int]] [[:k1 :str]] 10 debug-fn (fn [_m1 _m2 depth] (swap! depths conj depth) true))
        (is (= [11] @depths))))

    (testing "3-element optional-key entries extract schema value correctly"
      (is (true? (map-fields-equiv? [[:name {:optional true} :string]]
                                    [[:name {:optional true} :string]] 0 debug-fn mock-equal)))
      (is (true? (map-fields-equiv? [[:age :int] [:name {:optional true} :string]]
                                    [[:name {:optional true} :string] [:age :int]] 0 debug-fn mock-equal)))
      (is (false? (map-fields-equiv? [[:name {:optional true} :string]]
                                     [[:name {:optional true} :int]] 0 debug-fn mock-equal))))))

(deftest map-schema-equiv?-test
  (let [mock-equal (constantly true)]
    (testing "Delegates to map-fields-equiv? with extracted fields"
      (let [calls (atom [])]
        (with-redefs [map-fields-equiv? (fn [m1 m2 depth _debug _equal] (swap! calls conj [m1 m2 depth]) true)]
          (is (true? (map-schema-equiv? [:map [:a :int] [:b :str]]
                                        [:map [:a :int] [:b :str]] 3 debug-fn mock-equal)))
          (let [[entries1 entries2 depth] (first @calls)]
            (is (= [[:a :int] [:b :str]] entries1))
            (is (= [[:a :int] [:b :str]] entries2))
            (is (= 3 depth))))))

    (testing "Empty schemas"
      (let [calls (atom [])]
        (with-redefs [map-fields-equiv? (fn [m1 m2 & _rest] (swap! calls conj [m1 m2]) true)]
          (map-schema-equiv? [:map] [:map] 0 debug-fn mock-equal)
          (let [[m1 m2] (first @calls)]
            (is (= [] m1))
            (is (= [] m2))))))

    (testing "Complex extraction"
      (let [calls (atom [])]
        (with-redefs [map-fields-equiv? (fn [m1 m2 & _rest] (swap! calls conj [m1 m2]) true)]
          (map-schema-equiv? [:map [:id :uuid] [:name :string] [:active :bool]]
                             [:map [:id :uuid] [:email :string]] 0 debug-fn mock-equal)
          (let [[m1 m2] (first @calls)]
            (is (= [[:id :uuid] [:name :string] [:active :bool]] m1))
            (is (= [[:id :uuid] [:email :string]] m2))))))))
