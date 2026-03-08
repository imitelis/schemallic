(ns schemallic.unit.comparer.core-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.comparer.core :refer [malli-equal? malli-equiv?]]
   [schemallic.comparer.debug :refer [make-debug-printer]]
   [schemallic.comparer.loose :refer [enum-schema-equiv? map-schema-equiv?]]
   [schemallic.comparer.recursive :refer [map-schema-equal? regex-schema-equal?
                                          vector-equal?]]
   [schemallic.comparer.simple :refer [enum-schema-equal? value-equal?]]))

(deftest malli-equal?-dispatch-test
  (testing "Dispatches to correct handlers"
    ;; Regex schema
    (let [rs [:re #"test"]]
      (is (= :handled-regex-schema
             (with-redefs [regex-schema-equal? (fn [& _] :handled-regex-schema)]
               (malli-equal? rs rs)))))
    ;; Enum schema
    (let [es [:enum :a :b]]
      (is (= :handled-enum
             (with-redefs [enum-schema-equal? (fn [& _] :handled-enum)]
               (malli-equal? es es)))))
    ;; Map schema
    (let [ms [:map [:key :value]]]
      (is (= :handled-map
             (with-redefs [map-schema-equal? (fn [& _] :handled-map)]
               (malli-equal? ms ms)))))
    ;; Non-schema delegates to generic equal
    (let [v [1 2 3]]
      (is (= :handled-vector
             (with-redefs [vector-equal? (fn [& _] :handled-vector)]
               (malli-equal? v v)))))
    ;; Fallback
    (is (= :handled-value
           (with-redefs [value-equal? (fn [& _] :handled-value)]
             (malli-equal? 42 42))))))

(deftest malli-equal?-depth-and-parameters-test
  (testing "Correct depth and debug printer"
    (let [called (atom nil)]
      (with-redefs [regex-schema-equal? (fn [a b depth debug _]
                                          (reset! called [(str a) (str b) depth (fn? debug)])
                                          true)
                    make-debug-printer (fn [_] (fn [& _] nil))]
        (malli-equal? [:re #"x"] [:re #"x"] 5)
        (let [[a b depth has-debug-fn] @called]
          (is (= (str [:re #"x"]) a))
          (is (= (str [:re #"x"]) b))
          (is (= 5 depth))
          (is has-debug-fn))))))

(deftest malli-equal?-core-equality-test
  (testing "Actual equality behavior"
    (with-redefs [schemallic.comparer.debug/debug-mismatch (fn [& _] false)]
      ;; Primitive & regex
      (is (true? (malli-equal? 42 42)))
      (is (false? (malli-equal? 42 43)))
      (is (true? (malli-equal? #"abc" #"abc")))
      (is (false? (malli-equal? #"abc" #"def")))

      ;; Vector & collection
      (is (true? (malli-equal? [1 2 3] [1 2 3])))
      (is (false? (malli-equal? [1 2] [1 2 3])))
      (is (true? (malli-equal? '(1 2) '(1 2))))
      (is (false? (malli-equal? '(1 2) '(2 1))))

      ;; Enum & map schemas
      (is (true? (malli-equal? [:enum :a :b :c] [:enum :c :b :a])))
      (is (false? (malli-equal? [:enum :a] [:enum :a :b])))
      (is (true? (malli-equal? [:map [:k1 :int] [:k2 :str]]
                               [:map [:k2 :str] [:k1 :int]])))
      (is (false? (malli-equal? [:map [:k :int]] [:map [:k :str]]))))))

(deftest malli-equal?-nested-and-edge-test
  (testing "Nested structures and edge cases"
    (with-redefs [schemallic.comparer.debug/debug-mismatch (fn [& _] false)]
      ;; Nested maps
      (is (true? (malli-equal? [:map [:nested [:enum :a :b]]]
                               [:map [:nested [:enum :b :a]]])))
      (is (false? (malli-equal? [:map [:nested [:enum :a :b]]]
                                [:map [:nested [:enum :a :c]]])))
      ;; Empty / nil
      (is (true? (malli-equal? [] [])))
      (is (true? (malli-equal? nil nil)))
      (is (false? (malli-equal? nil 0))))))

(deftest malli-equiv?-dispatch-and-parameters-test
  (testing "Dispatches to loose schema or malli-equal? correctly"
    ;; Map / enum delegates
    (let [ms [:map [:key :value]] es [:enum :a :b]]
      (is (= :handled-map-equiv
             (with-redefs [map-schema-equiv? (fn [& _] :handled-map-equiv)]
               (malli-equiv? ms ms))))
      (is (= :handled-enum-equiv
             (with-redefs [enum-schema-equiv? (fn [& _] :handled-enum-equiv)]
               (malli-equiv? es es)))))
    ;; Non-schema delegates to malli-equal?
    (let [v [1 2 3]]
      (is (= :handled-equal
             (with-redefs [malli-equal? (fn [& _] :handled-equal)]
               (malli-equiv? v v)))))))

(deftest malli-equiv?-core-equivalence-test
  (testing "Loose equivalence behavior"
    (with-redefs [schemallic.comparer.debug/debug-mismatch (fn [& _] false)]
      ;; Map with extra keys
      (is (true? (malli-equiv? [:map [:id :int]] [:map [:id :int] [:extra :str]])))
      ;; Enum with extra values
      (is (true? (malli-equiv? [:enum :a :b] [:enum :a :b :c])))
      ;; Non-schema delegates to strict equality
      (is (true? (malli-equiv? #"abc" #"abc")))
      (is (false? (malli-equiv? #"abc" #"def")))
      (is (true? (malli-equiv? [1 2] [1 2])))
      (is (false? (malli-equiv? [1 2] [2 1]))))))

(deftest malli-equiv?-depth-and-precedence-test
  (testing "Depth handling and loose schema precedence"
    (let [called (atom nil)]
      (with-redefs [map-schema-equiv? (fn [a b depth debug-fn equiv-fn]
                                        (reset! called [a b depth (fn? debug-fn) (fn? equiv-fn)])
                                        true)
                    make-debug-printer (fn [_] (fn [& _] nil))]
        (malli-equiv? [:map [:k :v]] [:map [:k :v]] 7)
        (let [[a b depth has-debug-fn has-equiv-fn] @called]
          (is (= [:map [:k :v]] a))
          (is (= [:map [:k :v]] b))
          (is (= 7 depth))
          (is has-debug-fn)
          (is has-equiv-fn))))))

(deftest malli-equiv?-nested-and-complex-test
  (testing "Nested and real-world schema equivalence"
    (with-redefs [schemallic.comparer.debug/debug-mismatch (fn [& _] false)]
      ;; Nested map & enum
      (let [schema1 [:map [:user [:map [:id :int] [:profile [:map [:name :str]]]]]
                     [:settings [:map [:theme :str]]]]
            schema2 [:map [:user [:map [:id :int] [:email :str] [:profile [:map [:name :str] [:bio :str]]]]]
                     [:settings [:map [:theme :str] [:lang :keyword]]]
                     [:metadata [:map [:created :inst]]]]]
        (is (true? (malli-equiv? schema1 schema2))))

      ;; Map vs enum mismatch
      (is (false? (malli-equiv? [:map [:role [:enum :admin :user]]]
                                [:map [:role [:re #"admin|user"]]])))

      ;; Edge cases: nil, extra keys
      (is (true? (malli-equiv? nil nil)))
      (is (false? (malli-equiv? nil [:map]))))))