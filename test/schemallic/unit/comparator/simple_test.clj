(ns schemallic.unit.comparator.simple-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.comparator.simple :refer [enum-schema-equal? regex-equal?
                                         value-equal?]]
   [schemallic.unit.comparator.aux.core :refer [not-ok? ok?]]
   [schemallic.unit.comparator.aux.simple :refer [noop]]))

(deftest regex-equal?-test
  (testing "regex equality"
    (doseq [[a b result]
            [[#"test" #"test" true]
             [(re-pattern "foo\\d+") (re-pattern "foo\\d+") true]
             [#"" #"" true]
             [#"^[a-z]+$" #"^[a-z]+$" true]
             [#"test" #"different" false]
             [#"Test" #"test" false]]]

      (is (= result (regex-equal? a b noop)))))

  (testing "debug on mismatch"
    (let [calls (atom [])
          debug (fn [& args] (swap! calls conj args))]
      (not-ok? (regex-equal? #"foo" #"bar" debug))
      (let [[msg a b] (first @calls)]
        (is (= "Regex mismatch:" msg))
        (is (= (str #"foo") (str a)))
        (is (= (str #"bar") (str b)))))))

(deftest enum-schema-equal?-test
  (testing "enum equality"
    (doseq [[a b result]
            [[[:enum :a :b :c] [:enum :a :b :c] true]
             [[:enum :a :b :c] [:enum :c :b :a] true]
             [[:enum :a :b :c] [:enum :a :b :d] false]
             [[:enum :a :b] [:enum :a :b :c] false]
             [[:enum :single] [:enum :single] true]
             [[:enum :a 42 "str" true] [:enum 42 :a true "str"] true]
             [[:enum :a :b :a] [:enum :a :b] true]
             [[:enum nil :a] [:enum :a nil] true]]]

      (is (= result (enum-schema-equal? a b noop)))))

  (testing "debug on mismatch"
    (let [calls (atom [])
          debug (fn [& args] (swap! calls conj args))]
      (not-ok? (enum-schema-equal? [:enum :a :b] [:enum :a :c] debug))
      (let [[msg a b] (first @calls)]
        (is (= "Enum mismatch:" msg))
        (is (= [:enum :a :b] a))
        (is (= [:enum :a :c] b))))))

(deftest value-equal?-test
  (testing "equal values"
    (doseq [[a b]
            [[42 42]
             ["hello" "hello"]
             [:keyword :keyword]
             [true true]
             [nil nil]
             [[1 2 3] [1 2 3]]
             [{:a 1 :b 2} {:a 1 :b 2}]
             [#{1 2 3} #{3 2 1}]
             [{:a [1 2] :b {:c 3}} {:a [1 2] :b {:c 3}}]
             [inc inc]]]

      (ok? (value-equal? a b noop))))

  (testing "non equal values"
    (doseq [[a b]
            [[42 43]
             ["hello" "world"]
             [:a :b]
             [true false]
             [nil 0]
             [42 "42"]
             [:keyword "keyword"]
             [true 1]
             [[] {}]
             [[1 2 3] [3 2 1]]
             [{:a [1 2]} {:a [2 1]}]
             [inc dec]]]

      (not-ok? (value-equal? a b noop))))

  (testing "debug on mismatch"
    (let [calls (atom [])
          debug (fn [& args] (swap! calls conj args))]
      (not-ok? (value-equal? :a :b debug))
      (let [[msg a b] (first @calls)]
        (is (= "Value mismatch:" msg))
        (is (= :a a))
        (is (= :b b))))))

(deftest simple-functions-integration-test
  (testing "combined behavior"
    (is (regex-equal? #"test" #"test" noop))
    (not-ok? (regex-equal? #"foo" #"bar" noop))

    (is (enum-schema-equal? [:enum :x :y] [:enum :y :x] noop))
    (not-ok? (enum-schema-equal? [:enum :x] [:enum :y] noop))

    (is (value-equal? 123 123 noop))
    (not-ok? (value-equal? 123 456 noop)))

  (testing "debug consistency"
    (let [calls (atom [])
          debug (fn [& args] (swap! calls conj args))]
      (regex-equal? #"a" #"b" debug)
      (enum-schema-equal? [:enum :x] [:enum :y] debug)
      (value-equal? 1 2 debug)

      (is (= 3 (count @calls)))
      (is (every? #(string? (first %)) @calls)))))

(deftest edge-cases-test
  (testing "value-equal? handles edge cases"
    (doseq [[a b result]
            [[[] [] true]
             [{} {} true]
             [#{} #{} true]
             [Double/POSITIVE_INFINITY Double/POSITIVE_INFINITY true]
             [Double/NEGATIVE_INFINITY Double/NEGATIVE_INFINITY true]
             [0 0 true]
             [0.0 0.0 true]
             [0 0.0 false]]]
      (is (= result (value-equal? a b noop))))))
