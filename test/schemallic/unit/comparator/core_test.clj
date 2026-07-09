(ns schemallic.unit.comparator.core-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.comparator.core :refer [malli-equal? malli-equiv?]]
   [schemallic.comparator.debug :refer [make-debug-printer]]
   [schemallic.comparator.loose :refer [enum-schema-equiv? map-schema-equiv?]]
   [schemallic.comparator.recursive :refer [collection-values-equal? map-schema-equal?
                                            regex-schema-equal?]]
   [schemallic.comparator.simple :refer [enum-schema-equal? value-equal?]]))

(deftest malli-equal?-dispatch-test
  (testing "Dispatches to correct handlers"
    (is (= :handled-regex-schema
           (with-redefs [regex-schema-equal? (fn [& _args] :handled-regex-schema)]
             (malli-equal? [:re #"test"] [:re #"test"]))))

    (is (= :handled-enum
           (with-redefs [enum-schema-equal? (fn [& _args] :handled-enum)]
             (malli-equal? [:enum :a :b] [:enum :a :b]))))

    (is (= :handled-map
           (with-redefs [map-schema-equal? (fn [& _args] :handled-map)]
             (malli-equal? [:map [:key :value]] [:map [:key :value]]))))

    (is (= :handled-coll
           (with-redefs [collection-values-equal? (fn [& _args] :handled-coll)]
             (malli-equal? [1 2 3] [1 2 3]))))

    (is (= :handled-value
           (with-redefs [value-equal? (fn [& _args] :handled-value)]
             (malli-equal? 42 42))))))

(deftest malli-equal?-depth-test
  (testing "Correct depth and debug printer"
    (let [called (atom nil)]
      (with-redefs [regex-schema-equal? (fn [a b depth debug _equal]
                                          (reset! called [(str a) (str b) depth (fn? debug)])
                                          true)
                    make-debug-printer (fn [_key] (fn [& _args] nil))]
        (malli-equal? [:re #"x"] [:re #"x"] 5)
        (let [[a b depth has-debug-fn] @called]
          (is (= (str [:re #"x"]) a))
          (is (= (str [:re #"x"]) b))
          (is (= 5 depth))
          (is has-debug-fn))))))

(deftest malli-equal?-core-test
  (testing "Primitive, regex, collection, enum, map"
    (with-redefs [schemallic.comparator.debug/debug-mismatch (fn [& _args] false)]
      (doseq [[a b result] [[42 42 true] [42 43 false]
                            [#"abc" #"abc" true] [#"abc" #"def" false]
                            [[1 2 3] [1 2 3] true] [[1 2] [1 2 3] false]
                            ['(1 2) '(1 2) true] ['(1 2) '(2 1) false]
                            [[:enum :a :b :c] [:enum :c :b :a] true]
                            [[:enum :a] [:enum :a :b] false]
                            [[:map [:k1 :int] [:k2 :str]] [:map [:k2 :str] [:k1 :int]] true]
                            [[:map [:k :int]] [:map [:k :str]] false]]]
        (is (= result (malli-equal? a b)))))))

(deftest malli-equal?-nested-test
  (testing "Nested and edge structures"
    (with-redefs [schemallic.comparator.debug/debug-mismatch (fn [& _args] false)]
      (is (true? (malli-equal? [:map [:nested [:enum :a :b]]]
                               [:map [:nested [:enum :b :a]]])))
      (is (false? (malli-equal? [:map [:nested [:enum :a :b]]]
                                [:map [:nested [:enum :a :c]]])))
      (is (true? (malli-equal? [] [])))
      (is (true? (malli-equal? nil nil)))
      (is (false? (malli-equal? nil 0))))))

(deftest malli-equiv?-dispatch-test
  (testing "Dispatches to loose schema or malli-equal? correctly"
    (is (= :handled-map-equiv
           (with-redefs [map-schema-equiv? (fn [& _args] :handled-map-equiv)]
             (malli-equiv? [:map [:k :v]] [:map [:k :v]]))))

    (is (= :handled-enum-equiv
           (with-redefs [enum-schema-equiv? (fn [& _args] :handled-enum-equiv)]
             (malli-equiv? [:enum :a :b] [:enum :a :b]))))

    (is (= :handled-equal
           (with-redefs [malli-equal? (fn [& _args] :handled-equal)]
             (malli-equiv? [1 2 3] [1 2 3]))))))

(deftest malli-equiv?-core-test
  (testing "Loose equivalence and extra keys"
    (with-redefs [schemallic.comparator.debug/debug-mismatch (fn [& _args] false)]
      (doseq [[a b result] [[[:map [:id :int]] [:map [:id :int] [:extra :str]] true]
                            [[:enum :a :b] [:enum :a :b :c] true]
                            [#"abc" #"abc" true] [#"abc" #"def" false]
                            [[1 2] [1 2] true] [[1 2] [2 1] false]]]
        (is (= result (malli-equiv? a b)))))))

(deftest malli-equiv?-depth-test
  (testing "Depth handling and loose precedence"
    (let [called (atom nil)]
      (with-redefs [map-schema-equiv? (fn [a b depth debug-fn equiv-fn]
                                        (reset! called [a b depth (fn? debug-fn) (fn? equiv-fn)])
                                        true)
                    make-debug-printer (fn [_key] (fn [& _args] nil))]
        (malli-equiv? [:map [:k :v]] [:map [:k :v]] 7)
        (let [[a b depth has-debug-fn has-equiv-fn] @called]
          (is (= [:map [:k :v]] a))
          (is (= [:map [:k :v]] b))
          (is (= 7 depth))
          (is has-debug-fn)
          (is has-equiv-fn))))))

(deftest malli-equiv?-nested-test
  (testing "Nested and real-world schemas"
    (with-redefs [schemallic.comparator.debug/debug-mismatch (fn [& _args] false)]
      (let [s1 [:map [:user [:map [:id :int] [:profile [:map [:name :str]]]]]
                [:settings [:map [:theme :str]]]]
            s2 [:map [:user [:map [:id :int] [:email :str] [:profile [:map [:name :str] [:bio :str]]]]]
                [:settings [:map [:theme :str] [:lang :keyword]]]
                [:metadata [:map [:created :inst]]]]]
        (is (true? (malli-equiv? s1 s2))))
      (is (false? (malli-equiv? [:map [:role [:enum :admin :user]]]
                                [:map [:role [:re #"admin|user"]]])))
      (is (true? (malli-equiv? nil nil)))
      (is (false? (malli-equiv? nil [:map]))))))
