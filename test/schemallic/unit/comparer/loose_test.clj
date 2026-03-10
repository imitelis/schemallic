(ns schemallic.unit.comparer.loose-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.comparer.loose :refer [enum-schema-equiv? map-fields-equiv?
                                      map-schema-equiv?]]
   [schemallic.unit.comparer.aux.core :refer [debug-fn]]
   [schemallic.unit.comparer.aux.loose :refer [check-equal make-debug-mock]]))

(deftest enum-schema-equiv?-test
  (testing "Basic equivalence"
    (doseq [[a b expected]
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
      (check-equal enum-schema-equiv? a b expected)))

  (testing "Duplicates handled correctly"
    (is (true? (enum-schema-equiv? [:enum :a :b :a] [:enum :a :b :c] debug-fn))))

  (testing "Debug function called on incompatibility"
    (let [{:keys [dbg calls]} (make-debug-mock)]
      (is (false? (enum-schema-equiv? [:enum :a :b] [:enum :c :d] dbg)))
      (is (= ["Enum incompatible:" [:enum :a :b] [:enum :c :d]] (first @calls))))))

(deftest map-fields-equiv?-test
  (let [mock-equal (fn [a b _] (= a b))]
    (testing "Identical fields, extra keys, and reordered fields"
      (doseq [[f1 f2 expected]
              [[[[:k1 :int] [:k2 :str]] [[:k1 :int] [:k2 :str]] true]
               [[[:k1 :int] [:k2 :str] [:extra :bool]] [[:k1 :int] [:k2 :str]] true]
               [[[:k1 :int] [:k2 :str]] [[:k1 :int] [:k2 :str] [:extra :bool]] true]]]
        (is (= expected (map-fields-equiv? f1 f2 0 debug-fn mock-equal)))))

    (testing "Different field order and no common keys"
      (is (true? (map-fields-equiv? [[:a :int] [:b :str]] [[:b :str] [:a :int]] 0 debug-fn mock-equal)))
      (is (true? (map-fields-equiv? [[:a :int]] [[:b :str]] 0 debug-fn mock-equal))))

    (testing "Common keys with different values fail"
      (let [called (atom 0)
            fail-fn (fn [_ _ _] (swap! called inc) false)]
        (is (false? (map-fields-equiv? [[:k :int]] [[:k :str]] 0 debug-fn fail-fn)))
        (is (= 1 @called))))

    (testing "Depth increment passed to equality function"
      (let [depths (atom [])]
        (map-fields-equiv? [[:k1 :int]] [[:k1 :str]] 10 debug-fn (fn [_ _ d] (swap! depths conj d) true))
        (is (= [11] @depths))))))

(deftest map-schema-equiv?-test
  (let [mock-equal (constantly true)]
    (testing "Delegates to map-fields-equiv? with extracted fields"
      (let [calls (atom [])]
        (with-redefs [map-fields-equiv? (fn [a b depth _ _] (swap! calls conj [a b depth]) true)]
          (is (true? (map-schema-equiv? [:map [:a :int] [:b :str]]
                                        [:map [:a :int] [:b :str]] 3 debug-fn mock-equal)))
          (let [[fields-1 fields-2 depth] (first @calls)]
            (is (= [[:a :int] [:b :str]] fields-1))
            (is (= [[:a :int] [:b :str]] fields-2))
            (is (= 3 depth))))))

    (testing "Empty schemas"
      (let [calls (atom [])]
        (with-redefs [map-fields-equiv? (fn [a b & _] (swap! calls conj [a b]) true)]
          (map-schema-equiv? [:map] [:map] 0 debug-fn mock-equal)
          (let [[a b] (first @calls)]
            (is (= [] a))
            (is (= [] b))))))

    (testing "Complex extraction"
      (let [calls (atom [])]
        (with-redefs [map-fields-equiv? (fn [a b & _] (swap! calls conj [a b]) true)]
          (map-schema-equiv? [:map [:id :uuid] [:name :string] [:active :bool]]
                             [:map [:id :uuid] [:email :string]] 0 debug-fn mock-equal)
          (let [[a b] (first @calls)]
            (is (= [[:id :uuid] [:name :string] [:active :bool]] a))
            (is (= [[:id :uuid] [:email :string]] b))))))))
