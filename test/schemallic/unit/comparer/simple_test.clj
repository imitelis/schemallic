(ns schemallic.unit.comparer.simple-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.comparer.simple :refer [enum-schema-equal? regex-equal? value-equal?]]))

(deftest regex-equal?-test
  (testing "Identical patterns are equal"
    (let [p1 #"test"
          p2 #"test"
          debug-fn (fn [& _] nil)]
      (is (true? (regex-equal? p1 p2 debug-fn)))))

  (testing "Same pattern string but different objects are equal"
    (let [p1 (re-pattern "foo\\d+")
          p2 (re-pattern "foo\\d+")
          debug-fn (fn [& _] nil)]
      (is (true? (regex-equal? p1 p2 debug-fn)))))

  (testing "Different patterns are not equal"
    (let [p1 #"test"
          p2 #"different"
          debug-fn (fn [& _] nil)]
      (is (false? (regex-equal? p1 p2 debug-fn)))))

  (testing "Empty patterns"
    (let [p1 #""
          p2 #""
          debug-fn (fn [& _] nil)]
      (is (true? (regex-equal? p1 p2 debug-fn)))))

  (testing "Complex patterns"
    (let [p1 #"^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$"
          p2 #"^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$"
          debug-fn (fn [& _] nil)]
      (is (true? (regex-equal? p1 p2 debug-fn)))))

  (testing "Case sensitive patterns"
    (let [p1 #"Test"
          p2 #"test"
          debug-fn (fn [& _] nil)]
      (is (false? (regex-equal? p1 p2 debug-fn)))))

  (testing "Calls debug function on mismatch"
    (let [p1 #"foo"
          p2 #"bar"
          debug-calls (atom [])
          debug-fn (fn [& args] (swap! debug-calls conj args))]
      (is (false? (regex-equal? p1 p2 debug-fn)))
      (is (= 1 (count @debug-calls)))
      (let [[msg arg1 arg2] (first @debug-calls)]
        (is (= "Regex mismatch:" msg))
        (is (= p1 arg1))
        (is (= p2 arg2))))))

(deftest enum-schema-equal?-test
  (testing "Identical enum schemas are equal"
    (let [e1 [:enum :a :b :c]
          e2 [:enum :a :b :c]
          debug-fn (fn [& _] nil)]
      (is (true? (enum-schema-equal? e1 e2 debug-fn)))))

  (testing "Same values different order are equal"
    (let [e1 [:enum :a :b :c]
          e2 [:enum :c :b :a]
          debug-fn (fn [& _] nil)]
      (is (true? (enum-schema-equal? e1 e2 debug-fn)))))

  (testing "Different enum values are not equal"
    (let [e1 [:enum :a :b :c]
          e2 [:enum :a :b :d]
          debug-fn (fn [& _] nil)]
      (is (false? (enum-schema-equal? e1 e2 debug-fn)))))

  (testing "Different number of values are not equal"
    (let [e1 [:enum :a :b]
          e2 [:enum :a :b :c]
          debug-fn (fn [& _] nil)]
      (is (false? (enum-schema-equal? e1 e2 debug-fn)))))

  (testing "Single value enums"
    (let [e1 [:enum :single]
          e2 [:enum :single]
          debug-fn (fn [& _] nil)]
      (is (true? (enum-schema-equal? e1 e2 debug-fn)))))

  (testing "Mixed type enum values"
    (let [e1 [:enum :a 42 "str" true]
          e2 [:enum 42 :a true "str"]
          debug-fn (fn [& _] nil)]
      (is (true? (enum-schema-equal? e1 e2 debug-fn)))))

  (testing "Enum with duplicate values"
    (let [e1 [:enum :a :b :a]
          e2 [:enum :a :b]
          debug-fn (fn [& _] nil)]
      (is (true? (enum-schema-equal? e1 e2 debug-fn)))))

  (testing "Enum with nil values"
    (let [e1 [:enum nil :a]
          e2 [:enum :a nil]
          debug-fn (fn [& _] nil)]
      (is (true? (enum-schema-equal? e1 e2 debug-fn)))))

  (testing "Calls debug function on mismatch"
    (let [e1 [:enum :a :b]
          e2 [:enum :a :c]
          debug-calls (atom [])
          debug-fn (fn [& args] (swap! debug-calls conj args))]
      (is (false? (enum-schema-equal? e1 e2 debug-fn)))
      (is (= 1 (count @debug-calls)))
      (let [[msg arg1 arg2] (first @debug-calls)]
        (is (= "Enum mismatch:" msg))
        (is (= e1 arg1))
        (is (= e2 arg2))))))

(deftest value-equal?-test
  (testing "Identical primitive values are equal"
    (let [debug-fn (fn [& _] nil)]
      (is (true? (value-equal? 42 42 debug-fn)))
      (is (true? (value-equal? "hello" "hello" debug-fn)))
      (is (true? (value-equal? :keyword :keyword debug-fn)))
      (is (true? (value-equal? true true debug-fn)))
      (is (true? (value-equal? nil nil debug-fn)))))

  (testing "Different primitive values are not equal"
    (let [debug-fn (fn [& _] nil)]
      (is (false? (value-equal? 42 43 debug-fn)))
      (is (false? (value-equal? "hello" "world" debug-fn)))
      (is (false? (value-equal? :a :b debug-fn)))
      (is (false? (value-equal? true false debug-fn)))
      (is (false? (value-equal? nil 0 debug-fn)))))

  (testing "Different types are not equal"
    (let [debug-fn (fn [& _] nil)]
      (is (false? (value-equal? 42 "42" debug-fn)))
      (is (false? (value-equal? :keyword "keyword" debug-fn)))
      (is (false? (value-equal? true 1 debug-fn)))
      (is (false? (value-equal? [] {} debug-fn)))))

  (testing "Collection equality"
    (let [debug-fn (fn [& _] nil)]
      (is (true? (value-equal? [1 2 3] [1 2 3] debug-fn)))
      (is (true? (value-equal? {:a 1 :b 2} {:a 1 :b 2} debug-fn)))
      (is (true? (value-equal? #{1 2 3} #{3 2 1} debug-fn)))
      (is (false? (value-equal? [1 2 3] [3 2 1] debug-fn)))))

  (testing "Nested collections"
    (let [debug-fn (fn [& _] nil)]
      (is (true? (value-equal? {:a [1 2] :b {:c 3}} {:a [1 2] :b {:c 3}} debug-fn)))
      (is (false? (value-equal? {:a [1 2]} {:a [2 1]} debug-fn)))))

  (testing "Function equality"
    (let [debug-fn (fn [& _] nil)
          f1 inc
          f2 inc
          f3 dec]
      (is (true? (value-equal? f1 f2 debug-fn)))
      (is (false? (value-equal? f1 f3 debug-fn)))))

  (testing "Calls debug function on mismatch"
    (let [debug-calls (atom [])
          debug-fn (fn [& args] (swap! debug-calls conj args))]
      (is (false? (value-equal? :a :b debug-fn)))
      (is (= 1 (count @debug-calls)))
      (let [[msg arg1 arg2] (first @debug-calls)]
        (is (= "Value mismatch:" msg))
        (is (= :a arg1))
        (is (= :b arg2))))))

(deftest simple-functions-joined-test
  (testing "All simple functions work together"
    (let [debug-fn (fn [& _] nil)]

      (is (true? (regex-equal? #"test" #"test" debug-fn)))
      (is (false? (regex-equal? #"foo" #"bar" debug-fn)))

      (is (true? (enum-schema-equal? [:enum :x :y] [:enum :y :x] debug-fn)))
      (is (false? (enum-schema-equal? [:enum :x] [:enum :y] debug-fn)))

      (is (true? (value-equal? 123 123 debug-fn)))
      (is (false? (value-equal? 123 456 debug-fn)))))

  (testing "Debug function behavior consistency"
    (let [debug-calls (atom [])
          debug-fn (fn [& args] (swap! debug-calls conj args))]

      (regex-equal? #"a" #"b" debug-fn)
      (enum-schema-equal? [:enum :x] [:enum :y] debug-fn)
      (value-equal? 1 2 debug-fn)

      (is (= 3 (count @debug-calls)))
      (is (every? #(string? (first %)) @debug-calls)))))

(deftest edge-cases-test
  (testing "Empty and special values"
    (let [debug-fn (fn [& _] nil)]

      (is (true? (value-equal? [] [] debug-fn)))
      (is (true? (value-equal? {} {} debug-fn)))
      (is (true? (value-equal? #{} #{} debug-fn)))

      (is (true? (value-equal? Double/POSITIVE_INFINITY Double/POSITIVE_INFINITY debug-fn)))
      (is (true? (value-equal? Double/NEGATIVE_INFINITY Double/NEGATIVE_INFINITY debug-fn)))

      (is (true? (value-equal? 0 0 debug-fn)))
      (is (true? (value-equal? 0.0 0.0 debug-fn)))
      (is (false? (value-equal? 0 0.0 debug-fn))))))