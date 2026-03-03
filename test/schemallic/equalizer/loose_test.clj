(ns schemallic.equalizer.loose-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.equalizer.loose :refer [enum-schema-equiv? map-fields-equiv?
                                       map-schema-equiv?]]))

(deftest enum-schema-equiv?-test
  (testing "Identical enum schemas are equivalent"
    (let [debug-fn (fn [& _] nil)]
      (is (true? (enum-schema-equiv? [:enum :a :b :c] [:enum :a :b :c] debug-fn)))))

  (testing "Same values different order are equivalent"
    (let [debug-fn (fn [& _] nil)]
      (is (true? (enum-schema-equiv? [:enum :a :b :c] [:enum :c :b :a] debug-fn)))))

  (testing "Subset relationship is equivalent"
    (let [debug-fn (fn [& _] nil)]
      (is (true? (enum-schema-equiv? [:enum :a :b] [:enum :a :b :c] debug-fn)))

      (is (true? (enum-schema-equiv? [:enum :a :b :c] [:enum :a :b] debug-fn)))))

  (testing "Superset relationship is equivalent"
    (let [debug-fn (fn [& _] nil)]
      (is (true? (enum-schema-equiv? [:enum :a :b :c :d] [:enum :a :b] debug-fn)))

      (is (true? (enum-schema-equiv? [:enum :a :b] [:enum :a :b :c :d] debug-fn)))))

  (testing "Single value enums with superset"
    (let [debug-fn (fn [& _] nil)]
      (is (true? (enum-schema-equiv? [:enum :single] [:enum :single :extra] debug-fn)))
      (is (true? (enum-schema-equiv? [:enum :single :extra] [:enum :single] debug-fn)))))

  (testing "Completely different enums are not equivalent"
    (let [debug-fn (fn [& _] nil)]
      (is (false? (enum-schema-equiv? [:enum :a :b] [:enum :c :d] debug-fn)))))

  (testing "Partial overlap but no subset relationship"
    (let [debug-fn (fn [& _] nil)]
      (is (false? (enum-schema-equiv? [:enum :a :b :c] [:enum :b :c :d] debug-fn)))))

  (testing "Empty enum schemas"
    (let [debug-fn (fn [& _] nil)]
      (is (true? (enum-schema-equiv? [:enum] [:enum] debug-fn)))
      (is (true? (enum-schema-equiv? [:enum] [:enum :a] debug-fn)))
      (is (true? (enum-schema-equiv? [:enum :a] [:enum] debug-fn)))))

  (testing "Mixed type enum values"
    (let [debug-fn (fn [& _] nil)]
      (is (true? (enum-schema-equiv? [:enum :a 42 "str"] [:enum :a 42 "str" true] debug-fn)))
      (is (false? (enum-schema-equiv? [:enum :a 42] [:enum "str" true] debug-fn)))))

  (testing "Duplicate values handled correctly"
    (let [debug-fn (fn [& _] nil)]
      (is (true? (enum-schema-equiv? [:enum :a :b :a] [:enum :a :b :c] debug-fn)))))

  (testing "Calls debug function on incompatibility"
    (let [debug-calls (atom [])
          debug-fn (fn [& args] (swap! debug-calls conj args))]
      (is (false? (enum-schema-equiv? [:enum :a :b] [:enum :c :d] debug-fn)))
      (is (= 1 (count @debug-calls)))
      (let [[msg arg1 arg2] (first @debug-calls)]
        (is (= "Enum incompatible:" msg))
        (is (= [:enum :a :b] arg1))
        (is (= [:enum :c :d] arg2))))))

(deftest map-fields-equiv?-test
  (testing "Identical field sets are equivalent"
    (let [mock-equal-fn (constantly true)
          debug-fn (fn [& _] nil)
          fields-a [[:key1 :int] [:key2 :str]]
          fields-b [[:key1 :int] [:key2 :str]]]
      (is (true? (map-fields-equiv? fields-a fields-b 0 debug-fn mock-equal-fn)))))

  (testing "Extra keys in first schema are allowed"
    (let [mock-equal-fn (constantly true)
          debug-fn (fn [& _] nil)
          fields-a [[:key1 :int] [:key2 :str] [:extra :bool]]
          fields-b [[:key1 :int] [:key2 :str]]]
      (is (true? (map-fields-equiv? fields-a fields-b 0 debug-fn mock-equal-fn)))))

  (testing "Extra keys in second schema are allowed"
    (let [mock-equal-fn (constantly true)
          debug-fn (fn [& _] nil)
          fields-a [[:key1 :int] [:key2 :str]]
          fields-b [[:key1 :int] [:key2 :str] [:extra :bool]]]
      (is (true? (map-fields-equiv? fields-a fields-b 0 debug-fn mock-equal-fn)))))

  (testing "Different field orders don't matter"
    (let [mock-equal-fn (constantly true)
          debug-fn (fn [& _] nil)
          fields-a [[:key1 :int] [:key2 :str]]
          fields-b [[:key2 :str] [:key1 :int]]]
      (is (true? (map-fields-equiv? fields-a fields-b 0 debug-fn mock-equal-fn)))))

  (testing "No common keys is equivalent"
    (let [mock-equal-fn (constantly true)
          debug-fn (fn [& _] nil)
          fields-a [[:key1 :int]]
          fields-b [[:key2 :str]]]
      (is (true? (map-fields-equiv? fields-a fields-b 0 debug-fn mock-equal-fn)))))

  (testing "Common keys with different values fail"
    (let [call-count (atom 0)
          mock-equal-fn (fn [& _]
                          (swap! call-count inc)
                          false)
          debug-fn (fn [& _] nil)
          fields-a [[:key1 :int]]
          fields-b [[:key1 :str]]]
      (is (false? (map-fields-equiv? fields-a fields-b 0 debug-fn mock-equal-fn)))
      (is (= 1 @call-count))))

  (testing "Mixed common and different keys"
    (let [call-args (atom [])
          mock-equal-fn (fn [a b depth]
                          (swap! call-args conj [a b depth])
                          true)
          debug-fn (fn [& _] nil)
          fields-a [[:common1 :int] [:only-a :str] [:common2 :bool]]
          fields-b [[:common1 :int] [:only-b :float] [:common2 :bool]]]
      (is (true? (map-fields-equiv? fields-a fields-b 5 debug-fn mock-equal-fn)))
      (is (= 2 (count @call-args)))
      (let [called-values (set (map first @call-args))]
        (is (contains? called-values :int))
        (is (contains? called-values :bool))
        (is (not (contains? called-values :str)))
        (is (not (contains? called-values :float))))
      (is (every? #(= 6 (nth % 2)) @call-args))))

  (testing "Empty field collections"
    (let [mock-equal-fn (constantly true)
          debug-fn (fn [& _] nil)]
      (is (true? (map-fields-equiv? [] [] 0 debug-fn mock-equal-fn)))
      (is (true? (map-fields-equiv? [] [[:key :val]] 0 debug-fn mock-equal-fn)))
      (is (true? (map-fields-equiv? [[:key :val]] [] 0 debug-fn mock-equal-fn)))))

  (testing "Calls equality function with incremented depth"
    (let [call-args (atom [])
          mock-equal-fn (fn [_ _ depth]
                          (swap! call-args conj depth)
                          true)
          debug-fn (fn [& _] nil)
          fields-a [[:key1 :int]]
          fields-b [[:key1 :str]]]
      (map-fields-equiv? fields-a fields-b 10 debug-fn mock-equal-fn)
      (is (= [11] @call-args)))))

(deftest map-schema-equiv?-test
  (testing "Delegates to map-fields-equiv? with extracted fields"
    (let [call-args (atom [])
          mock-map-fields-equiv? (fn [fields-a fields-b depth _ _]
                                   (swap! call-args conj [fields-a fields-b depth])
                                   true)
          debug-fn (fn [& _] nil)
          mock-equal-fn (constantly true)
          schema-a [:map [:a :int] [:b :str]]
          schema-b [:map [:a :int] [:b :str]]]
      (with-redefs [schemallic.equalizer.loose/map-fields-equiv? mock-map-fields-equiv?]
        (is (true? (map-schema-equiv? schema-a schema-b 3 debug-fn mock-equal-fn)))
        (is (= 1 (count @call-args)))
        (let [[fields-a fields-b depth] (first @call-args)]
          (is (= [[:a :int] [:b :str]] fields-a))
          (is (= [[:a :int] [:b :str]] fields-b))
          (is (= 3 depth))))))

  (testing "Empty map schemas"
    (let [call-args (atom [])
          mock-map-fields-equiv? (fn [fields-a fields-b & _]
                                   (swap! call-args conj [fields-a fields-b])
                                   true)
          debug-fn (fn [& _] nil)
          mock-equal-fn (constantly true)
          schema-a [:map]
          schema-b [:map]]
      (with-redefs [schemallic.equalizer.loose/map-fields-equiv? mock-map-fields-equiv?]
        (is (true? (map-schema-equiv? schema-a schema-b 0 debug-fn mock-equal-fn)))
        (let [[fields-a fields-b] (first @call-args)]
          (is (= [] fields-a))
          (is (= [] fields-b))))))

  (testing "Extracts fields correctly from complex schemas"
    (let [call-args (atom [])
          mock-map-fields-equiv? (fn [fields-a fields-b & _]
                                   (swap! call-args conj [fields-a fields-b])
                                   true)
          debug-fn (fn [& _] nil)
          mock-equal-fn (constantly true)
          schema-a [:map [:id :uuid] [:name :string] [:active :bool]]
          schema-b [:map [:id :uuid] [:email :string]]]
      (with-redefs [schemallic.equalizer.loose/map-fields-equiv? mock-map-fields-equiv?]
        (map-schema-equiv? schema-a schema-b 0 debug-fn mock-equal-fn)
        (let [[fields-a fields-b] (first @call-args)]
          (is (= [[:id :uuid] [:name :string] [:active :bool]] fields-a))
          (is (= [[:id :uuid] [:email :string]] fields-b)))))))

(deftest loose-functions-integration-test
  (testing "All loose functions work together"
    (let [debug-fn (fn [& _] nil)]
      (is (true? (enum-schema-equiv? [:enum :a :b] [:enum :a :b :c] debug-fn)))
      (is (false? (enum-schema-equiv? [:enum :a] [:enum :b] debug-fn)))

      (with-redefs [schemallic.equalizer.loose/map-fields-equiv? (constantly true)]
        (is (true? (map-schema-equiv? [:map [:a :x]] [:map [:a :y] [:b :z]] 0 debug-fn identity))))))

  (testing "Real integration without mocks"
    (let [debug-fn (fn [& _] nil)
          mock-equal-fn (fn [a b _] (= a b))]
      (is (true? (map-schema-equiv?
                  [:map [:id :int] [:name :str]]
                  [:map [:id :int] [:name :str] [:extra :bool]]
                  0 debug-fn mock-equal-fn)))

      (is (false? (map-schema-equiv?
                   [:map [:id :int]]
                   [:map [:id :str]]
                   0 debug-fn mock-equal-fn))))))

(deftest loose-edge-cases-test
  (testing "Complex enum equivalence scenarios"
    (let [debug-fn (fn [& _] nil)]
      (is (true? (enum-schema-equiv? [:enum {:a 1} {:b 2}]
                                     [:enum {:a 1} {:b 2} {:c 3}] debug-fn)))

      (let [enum1 [:enum 1 2 3 4 5]
            enum2 [:enum 1 2 3 4 5 6 7 8 9 10]]
        (is (true? (enum-schema-equiv? enum1 enum2 debug-fn))))))

  (testing "Edge cases for map equivalence"
    (let [debug-fn (fn [& _] nil)
          simple-equal-fn (fn [a b _] (= a b))]
      (is (true? (map-schema-equiv?
                  [:map [:completely-different :key]]
                  [:map [:totally-other :key]]
                  0 debug-fn simple-equal-fn)))

      (is (true? (map-fields-equiv?
                  [[:a 1] [:unique-to-a 2]]
                  [[:b 3] [:unique-to-b 4]]
                  0 debug-fn simple-equal-fn))))))