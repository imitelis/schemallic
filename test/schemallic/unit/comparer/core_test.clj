(ns schemallic.unit.comparer.core-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.comparer.core :refer [malli-equal? malli-equiv?]]
   [schemallic.comparer.debug :refer [make-debug-printer]]
   [schemallic.comparer.loose :refer [enum-schema-equiv? map-schema-equiv?]]
   [schemallic.comparer.recursive :refer [collection-equal? map-schema-equal?
                                          regex-schema-equal? vector-equal?]]
   [schemallic.comparer.simple :refer [enum-schema-equal? regex-equal?
                                       value-equal?]]))

(deftest malli-equal?-dispatch-test
  (testing "Dispatches to the right handler based on type"
    ;; Pattern objects
    (let [p1 #"test"
          p2 #"test"]
      (is (= :handled-regex (with-redefs [regex-equal? (fn [_ _ _] :handled-regex)]
                              (malli-equal? p1 p2)))))

    ;; Functions - always return true
    (let [f1 (fn [x] x)
          f2 (fn [y] y)]
      (is (true? (malli-equal? f1 f2))))

    ;; Regex schemas
    (let [rs1 [:re #"test"]
          rs2 [:re #"test"]]
      (is (= :handled-regex-schema (with-redefs [regex-schema-equal? (fn [_ _ _ _ _] :handled-regex-schema)]
                                     (malli-equal? rs1 rs2)))))

    ;; Enum schemas  
    (let [es1 [:enum :a :b]
          es2 [:enum :a :b]]
      (is (= :handled-enum (with-redefs [enum-schema-equal? (fn [_ _ _] :handled-enum)]
                             (malli-equal? es1 es2)))))

    ;; Map schemas
    (let [ms1 [:map [:key :value]]
          ms2 [:map [:key :value]]]
      (is (= :handled-map (with-redefs [map-schema-equal? (fn [_ _ _ _ _] :handled-map)]
                            (malli-equal? ms1 ms2)))))

    ;; Vectors (non-schema)
    (let [v1 [:tuple :int :str]
          v2 [:tuple :int :str]]
      (is (= :handled-vector (with-redefs [vector-equal? (fn [_ _ _ _ _] :handled-vector)]
                               (malli-equal? v1 v2)))))

    ;; Collections (lists, etc.)
    (let [c1 '(:int :str)
          c2 '(:int :str)]
      (is (= :handled-coll (with-redefs [collection-equal? (fn [_ _ _ _ _] :handled-coll)]
                             (malli-equal? c1 c2)))))

    ;; Fallback
    (is (= :handled-value (with-redefs [value-equal? (fn [_ _ _] :handled-value)]
                            (malli-equal? 42 42))))))

(deftest malli-equal?-parameters-test
  (testing "Passes correct parameters to handler functions"
    ;; Test regex-equal?
    (let [call-args (atom [])
          mock-regex-equal? (fn [a b debug-fn]
                              (swap! call-args conj [a b (fn? debug-fn)])
                              true)
          p1 #"test"
          p2 #"different"]
      (with-redefs [regex-equal? mock-regex-equal?]
        (malli-equal? p1 p2 5))
      (let [[arg-a arg-b has-debug-fn] (first @call-args)]
        (is (= (str arg-a) (str p1)))
        (is (= (str arg-b) (str p2)))
        (is (true? has-debug-fn))))

    ;; Test regex-schema-equal?
    (let [call-args (atom [])
          mock-regex-schema-equal? (fn [a b depth debug-fn equal-fn]
                                     (swap! call-args conj [a b depth (fn? debug-fn) (fn? equal-fn)])
                                     true)
          rs1 [:re #"test"]
          rs2 [:re #"test"]]
      (with-redefs [regex-schema-equal? mock-regex-schema-equal?]
        (malli-equal? rs1 rs2 3))
      (let [[arg-a arg-b arg-depth has-debug-fn has-equal-fn] (first @call-args)]
        (is (= rs1 arg-a))
        (is (= rs2 arg-b))
        (is (= 3 arg-depth))
        (is (true? has-debug-fn))
        (is (true? has-equal-fn))))

    ;; Test enum-schema-equal? parameters
    (let [call-args (atom [])
          mock-enum-schema-equal? (fn [a b debug-fn]
                                    (swap! call-args conj [a b (fn? debug-fn)])
                                    true)
          es1 [:enum :x :y]
          es2 [:enum :x :y]]
      (with-redefs [enum-schema-equal? mock-enum-schema-equal?]
        (malli-equal? es1 es2 7))
      (let [[arg-a arg-b has-debug-fn] (first @call-args)]
        (is (= es1 arg-a))
        (is (= es2 arg-b))
        (is (true? has-debug-fn))))

    ;; Test vector-equal? parameters
    (let [call-args (atom [])
          mock-vector-equal? (fn [a b depth debug-fn equal-fn]
                               (swap! call-args conj [a b depth (fn? debug-fn) (fn? equal-fn)])
                               true)
          v1 [1 2 3]
          v2 [4 5 6]]
      (with-redefs [vector-equal? mock-vector-equal?]
        (malli-equal? v1 v2 2))
      (let [[arg-a arg-b arg-depth has-debug-fn has-equal-fn] (first @call-args)]
        (is (= v1 arg-a))
        (is (= v2 arg-b))
        (is (= 2 arg-depth))
        (is (true? has-debug-fn))
        (is (true? has-equal-fn))))))

(deftest malli-equal?-depth-test
  (testing "Uses provided depth parameter"
    (let [call-args (atom [])
          mock-fn (fn [_ _ depth _ _]
                    (swap! call-args conj depth)
                    true)]
      (with-redefs [regex-schema-equal? mock-fn]
        (malli-equal? [:re #"test"] [:re #"test"] 5))
      (is (= [5] @call-args))))

  (testing "Defaults to depth 0 when not provided"
    (let [call-args (atom [])
          mock-fn (fn [_ _ depth _ _]
                    (swap! call-args conj depth)
                    true)]
      (with-redefs [regex-schema-equal? mock-fn]
        (malli-equal? [:re #"test"] [:re #"test"]))
      (is (= [0] @call-args))))

  (testing "Debug printer is created with correct depth"
    (let [debug-depths (atom [])
          original-make-debug-printer make-debug-printer
          mock-make-debug-printer (fn [depth]
                                    (swap! debug-depths conj depth)
                                    (original-make-debug-printer depth))]
      (with-redefs [make-debug-printer mock-make-debug-printer]
        (malli-equal? 42 42 10))
      (is (= [10] @debug-depths)))))

(deftest malli-equal?-actual-equality-test
  (testing "Pattern equality"
    (with-redefs [schemallic.comparer.debug/debug-mismatch (fn [& _] false)]
      (is (true? (malli-equal? #"test" #"test")))
      (is (false? (malli-equal? #"test" #"different")))))

  (testing "Function equality - always true"
    (with-redefs [schemallic.comparer.debug/debug-mismatch (fn [& _] false)]
      (is (true? (malli-equal? inc dec)))
      (is (true? (malli-equal? (fn [x] x) (fn [y] y))))))

  (testing "Primitive value equality"
    (with-redefs [schemallic.comparer.debug/debug-mismatch (fn [& _] false)]
      (is (true? (malli-equal? 42 42)))
      (is (true? (malli-equal? "hello" "hello")))
      (is (true? (malli-equal? :keyword :keyword)))
      (is (false? (malli-equal? 42 43)))
      (is (false? (malli-equal? "hello" "world")))))

  (testing "Vector equality"
    (with-redefs [schemallic.comparer.debug/debug-mismatch (fn [& _] false)]
      (is (true? (malli-equal? [1 2 3] [1 2 3])))
      (is (false? (malli-equal? [1 2 3] [3 2 1])))
      (is (false? (malli-equal? [1 2] [1 2 3])))))

  (testing "Collection equality"
    (with-redefs [schemallic.comparer.debug/debug-mismatch (fn [& _] false)]
      (is (true? (malli-equal? '(1 2 3) '(1 2 3))))
      (is (false? (malli-equal? '(1 2 3) '(3 2 1))))
      (is (false? (malli-equal? '(1 2) '(1 2 3))))))

  (testing "Enum schema equality"
    (with-redefs [schemallic.comparer.debug/debug-mismatch (fn [& _] false)]
      (is (true? (malli-equal? [:enum :a :b :c] [:enum :a :b :c])))
      (is (true? (malli-equal? [:enum :a :b :c] [:enum :c :b :a])))
      (is (false? (malli-equal? [:enum :a :b] [:enum :a :b :c])))))

  (testing "Regex schema equality"
    (with-redefs [schemallic.comparer.debug/debug-mismatch (fn [& _] false)]
      (is (true? (malli-equal? [:re #"test"] [:re #"test"])))
      (is (false? (malli-equal? [:re #"test"] [:re #"different"])))))

  (testing "Map schema equality"
    (with-redefs [schemallic.comparer.debug/debug-mismatch (fn [& _] false)]
      (is (true? (malli-equal? [:map [:key1 :int] [:key2 :str]]
                               [:map [:key1 :int] [:key2 :str]])))
      (is (true? (malli-equal? [:map [:key1 :int] [:key2 :str]]
                               [:map [:key2 :str] [:key1 :int]])))
      (is (false? (malli-equal? [:map [:key1 :int]]
                                [:map [:key1 :str]]))))))

(deftest malli-equal?-precedence-test
  (testing "Schema predicates take precedence over generic collection checks"
    (let [regex-schema-calls (atom 0)
          vector-calls (atom 0)]
      (with-redefs [regex-schema-equal? (fn [& _] (swap! regex-schema-calls inc) true)
                    vector-equal? (fn [& _] (swap! vector-calls inc) true)]
        (malli-equal? [:re #"test"] [:re #"test"]))
      (is (= 1 @regex-schema-calls))
      (is (= 0 @vector-calls)))

    (let [enum-schema-calls (atom 0)
          vector-calls (atom 0)]
      (with-redefs [enum-schema-equal? (fn [& _] (swap! enum-schema-calls inc) true)
                    vector-equal? (fn [& _] (swap! vector-calls inc) true)]
        (malli-equal? [:enum :a :b] [:enum :a :b]))
      (is (= 1 @enum-schema-calls))
      (is (= 0 @vector-calls)))

    (let [map-schema-calls (atom 0)
          vector-calls (atom 0)]
      (with-redefs [map-schema-equal? (fn [& _] (swap! map-schema-calls inc) true)
                    vector-equal? (fn [& _] (swap! vector-calls inc) true)]
        (malli-equal? [:map [:key :value]] [:map [:key :value]]))
      (is (= 1 @map-schema-calls))
      (is (= 0 @vector-calls)))))

(deftest malli-equal?-edge-cases-test
  (testing "Different types are not equal"
    (with-redefs [schemallic.comparer.debug/debug-mismatch (fn [& _] false)]
      (is (false? (malli-equal? [:enum :a] [:re #"test"])))
      (is (false? (malli-equal? 42 "42")))
      (is (false? (malli-equal? [:vector :int] [:tuple :int])))))

  (testing "Nested structures"
    (with-redefs [schemallic.comparer.debug/debug-mismatch (fn [& _] false)]
      (is (true? (malli-equal? [:map [:nested [:enum :a :b]]]
                               [:map [:nested [:enum :b :a]]])))
      (is (false? (malli-equal? [:map [:nested [:enum :a :b]]]
                                [:map [:nested [:enum :a :c]]])))))

  (testing "Empty collections"
    (with-redefs [schemallic.comparer.debug/debug-mismatch (fn [& _] false)]
      (is (true? (malli-equal? [] [])))
      (is (true? (malli-equal? '() '())))
      (is (true? (malli-equal? [] '())))))

  (testing "Nil values"
    (with-redefs [schemallic.comparer.debug/debug-mismatch (fn [& _] false)]
      (is (true? (malli-equal? nil nil)))
      (is (false? (malli-equal? nil 0)))
      (is (false? (malli-equal? nil [])))))

  (testing "Mixed schema and non-schema vectors"
    (with-redefs [schemallic.comparer.debug/debug-mismatch (fn [& _] false)]
      (is (false? (malli-equal? [:not-a-schema :type] [:different :type])))
      (is (true? (malli-equal? [:enum :a] [:enum :a]))))))

(deftest malli-equal?-recursion-test
  (testing "Recursive equality function is passed correctly"
    (let [equal-fn-calls (atom [])
          mock-vector-equal? (fn [_ _ _ _ equal-fn]
                               (swap! equal-fn-calls conj (equal-fn :test-a :test-b 99))
                               true)]
      (with-redefs [vector-equal? mock-vector-equal?
                    value-equal? (fn [a b _] (and (= a :test-a) (= b :test-b)))]
        (malli-equal? [1 2] [3 4]))
      (is (= [true] @equal-fn-calls)))))

(deftest malli-equal?-joined-test
  (testing "Real-world complex schemas"
    (with-redefs [schemallic.comparer.debug/debug-mismatch (fn [& _] false)]
      (let [user-schema-1 [:map
                           [:id :uuid]
                           [:name [:re #"^[A-Za-z ]+$"]]
                           [:status [:enum :active :inactive]]
                           [:preferences [:map [:theme :string] [:lang :keyword]]]]

            user-schema-2 [:map
                           [:status [:enum :inactive :active]]
                           [:id :uuid]
                           [:name [:re #"^[A-Za-z ]+$"]]
                           [:preferences [:map [:lang :keyword] [:theme :string]]]]

            user-schema-3 [:map
                           [:id :uuid]
                           [:name [:re #"^[0-9]+$"]]
                           [:status [:enum :active :inactive]]
                           [:preferences [:map [:theme :string] [:lang :keyword]]]]]

        (is (true? (malli-equal? user-schema-1 user-schema-2)))
        (is (false? (malli-equal? user-schema-1 user-schema-3))))))

  (testing "Deeply nested schemas"
    (with-redefs [schemallic.comparer.debug/debug-mismatch (fn [& _] false)]
      (let [nested-1 [:map [:level1 [:map [:level2 [:map [:level3 [:enum :deep :value]]]]]]]
            nested-2 [:map [:level1 [:map [:level2 [:map [:level3 [:enum :value :deep]]]]]]]
            nested-3 [:map [:level1 [:map [:level2 [:map [:level3 [:enum :different :value]]]]]]]]

        (is (true? (malli-equal? nested-1 nested-2)))
        (is (false? (malli-equal? nested-1 nested-3)))))))

(deftest malli-equiv?-dispatch-test
  (testing "Dispatches to the right handler based on type"
    ;; Pattern objects - malli-equal?
    (let [p1 #"test"
          p2 #"test"]
      (is (= :handled-equal (with-redefs [malli-equal? (fn [_ _ _] :handled-equal)]
                              (malli-equiv? p1 p2)))))

    ;; Functions - malli-equal?
    (let [f1 (fn [x] x)
          f2 (fn [y] y)]
      (is (= :handled-equal (with-redefs [malli-equal? (fn [_ _ _] :handled-equal)]
                              (malli-equiv? f1 f2)))))

    ;; Regex schemas - malli-equal?
    (let [rs1 [:re #"test"]
          rs2 [:re #"test"]]
      (is (= :handled-equal (with-redefs [malli-equal? (fn [_ _ _] :handled-equal)]
                              (malli-equiv? rs1 rs2)))))

    ;; Map schemas - malli-equiv?
    (let [ms1 [:map [:key :value]]
          ms2 [:map [:key :value]]]
      (is (= :handled-map-equiv (with-redefs [map-schema-equiv? (fn [_ _ _ _ _] :handled-map-equiv)]
                                  (malli-equiv? ms1 ms2)))))

    ;; Enum schemas - malli-equiv?
    (let [es1 [:enum :a :b]
          es2 [:enum :a :b]]
      (is (= :handled-enum-equiv (with-redefs [enum-schema-equiv? (fn [_ _ _] :handled-enum-equiv)]
                                   (malli-equiv? es1 es2)))))

    ;; Vectors - malli-equal?
    (let [v1 [:tuple :int :str]
          v2 [:tuple :int :str]]
      (is (= :handled-equal (with-redefs [malli-equal? (fn [_ _ _] :handled-equal)]
                              (malli-equiv? v1 v2)))))

    ;; Collections - malli-equal?
    (let [c1 '(:int :str)
          c2 '(:int :str)]
      (is (= :handled-equal (with-redefs [malli-equal? (fn [_ _ _] :handled-equal)]
                              (malli-equiv? c1 c2)))))

    ;; Fallback - malli-equal?
    (is (= :handled-equal (with-redefs [malli-equal? (fn [_ _ _] :handled-equal)]
                            (malli-equiv? 42 42))))))

(deftest malli-equiv?-parameters-test
  (testing "Passes correct parameters to handler functions"
    ;; Test map-schema-equiv?
    (let [call-args (atom [])
          mock-map-schema-equiv? (fn [a b depth debug-fn equiv-fn]
                                   (swap! call-args conj [a b depth (fn? debug-fn) (fn? equiv-fn)])
                                   true)
          ms1 [:map [:key1 :int]]
          ms2 [:map [:key1 :int] [:key2 :str]]]
      (with-redefs [map-schema-equiv? mock-map-schema-equiv?]
        (malli-equiv? ms1 ms2 3))
      (let [[arg-a arg-b arg-depth has-debug-fn has-equiv-fn] (first @call-args)]
        (is (= ms1 arg-a))
        (is (= ms2 arg-b))
        (is (= 3 arg-depth))
        (is (true? has-debug-fn))
        (is (true? has-equiv-fn))))

    ;; Test enum-schema-equiv?
    (let [call-args (atom [])
          mock-enum-schema-equiv? (fn [a b debug-fn]
                                    (swap! call-args conj [a b (fn? debug-fn)])
                                    true)
          es1 [:enum :x :y]
          es2 [:enum :x :y :z]]
      (with-redefs [enum-schema-equiv? mock-enum-schema-equiv?]
        (malli-equiv? es1 es2 7))
      (let [[arg-a arg-b has-debug-fn] (first @call-args)]
        (is (= es1 arg-a))
        (is (= es2 arg-b))
        (is (true? has-debug-fn))))

    ;; Test delegation to malli-equal?
    (let [call-args (atom [])
          mock-malli-equal? (fn [a b depth]
                              (swap! call-args conj [a b depth])
                              true)
          p1 #"test"
          p2 #"test"]
      (with-redefs [malli-equal? mock-malli-equal?]
        (malli-equiv? p1 p2 5))
      (let [[arg-a arg-b arg-depth] (first @call-args)]
        (is (= (str arg-a) (str p1)))
        (is (= (str arg-b) (str p2)))
        (is (= 5 arg-depth))))))

(deftest malli-equiv?-depth-test
  (testing "Uses provided depth parameter"
    (let [call-args (atom [])
          mock-fn (fn [_ _ depth _ _]
                    (swap! call-args conj depth)
                    true)]
      (with-redefs [map-schema-equiv? mock-fn]
        (malli-equiv? [:map [:key :val]] [:map [:key :val]] 8))
      (is (= [8] @call-args))))

  (testing "Defaults to depth 0 when not provided"
    (let [call-args (atom [])
          mock-fn (fn [_ _ depth _ _]
                    (swap! call-args conj depth)
                    true)]
      (with-redefs [map-schema-equiv? mock-fn]
        (malli-equiv? [:map [:key :val]] [:map [:key :val]]))
      (is (= [0] @call-args))))

  (testing "Debug printer is created with correct depth"
    (let [debug-depths (atom [])
          original-make-debug-printer make-debug-printer
          mock-make-debug-printer (fn [depth]
                                    (swap! debug-depths conj depth)
                                    (original-make-debug-printer depth))]
      (with-redefs [make-debug-printer mock-make-debug-printer]
        (malli-equiv? [:enum :a] [:enum :a :b] 15))
      (is (= [15] @debug-depths)))))

(deftest malli-equiv?-actual-equivalence-test
  (testing "Map schema equivalence - extra keys allowed"
    (with-redefs [schemallic.comparer.debug/debug-mismatch (fn [& _] false)]
      (is (true? (malli-equiv? [:map [:id :int] [:name :str]]
                               [:map [:id :int] [:name :str] [:email :str]])))

      (is (true? (malli-equiv? [:map [:id :int] [:name :str] [:active :bool]]
                               [:map [:id :int] [:name :str]])))

      (is (false? (malli-equiv? [:map [:id :int]]
                                [:map [:id :str]])))

      (is (true? (malli-equiv? [:map [:completely-different :key]]
                               [:map [:totally-other :key]])))))

  (testing "Enum schema equivalence - extra values allowed"
    (with-redefs [schemallic.comparer.debug/debug-mismatch (fn [& _] false)]
      (is (true? (malli-equiv? [:enum :admin :user]
                               [:enum :admin :user :guest])))

      (is (true? (malli-equiv? [:enum :admin :user :guest :moderator]
                               [:enum :admin :user])))

      (is (false? (malli-equiv? [:enum :a :b]
                                [:enum :c :d])))

      (is (false? (malli-equiv? [:enum :a :b :c]
                                [:enum :b :c :d])))))

  (testing "Non-schema types delegate to strict equality"
    (with-redefs [schemallic.comparer.debug/debug-mismatch (fn [& _] false)]
      (is (true? (malli-equiv? #"test" #"test")))
      (is (false? (malli-equiv? #"test" #"different")))

      (is (true? (malli-equiv? inc dec)))

      (is (true? (malli-equiv? 42 42)))
      (is (false? (malli-equiv? 42 43)))

      (is (true? (malli-equiv? [1 2 3] [1 2 3])))
      (is (false? (malli-equiv? [1 2] [1 2 3])))

      (is (true? (malli-equiv? '(1 2 3) '(1 2 3))))
      (is (false? (malli-equiv? '(1 2) '(1 2 3)))))))

(deftest malli-equiv?-precedence-test
  (testing "Loose schema predicates take precedence over strict equality"
    (let [map-equiv-calls (atom 0)
          equal-calls (atom 0)]
      (with-redefs [map-schema-equiv? (fn [& _] (swap! map-equiv-calls inc) true)
                    malli-equal? (fn [& _] (swap! equal-calls inc) true)]
        (malli-equiv? [:map [:key :value]] [:map [:key :value]]))
      (is (= 1 @map-equiv-calls))
      (is (= 0 @equal-calls)))

    (let [enum-equiv-calls (atom 0)
          equal-calls (atom 0)]
      (with-redefs [enum-schema-equiv? (fn [& _] (swap! enum-equiv-calls inc) true)
                    malli-equal? (fn [& _] (swap! equal-calls inc) true)]
        (malli-equiv? [:enum :a :b] [:enum :a :b]))
      (is (= 1 @enum-equiv-calls))
      (is (= 0 @equal-calls)))

    (let [equal-calls (atom 0)]
      (with-redefs [malli-equal? (fn [& _] (swap! equal-calls inc) true)]
        (malli-equiv? [:re #"test"] [:re #"test"])
        (malli-equiv? [1 2 3] [1 2 3])
        (malli-equiv? '(1 2 3) '(1 2 3))
        (malli-equiv? 42 42))
      (is (= 4 @equal-calls)))))

(deftest malli-equiv?-recursion-test
  (testing "Recursive equivalence function is passed correctly"
    (let [equiv-fn-calls (atom [])
          mock-map-schema-equiv? (fn [_ _ _ _ equiv-fn]
                                   (swap! equiv-fn-calls conj (equiv-fn :test-a :test-b 99))
                                   true)]
      (with-redefs [map-schema-equiv? mock-map-schema-equiv?
                    malli-equal? (fn [a b _] (and (= a :test-a) (= b :test-b)))]
        (malli-equiv? [:map [:a :x]] [:map [:a :y]]))
      (is (= [true] @equiv-fn-calls)))))

(deftest malli-equiv?-vs-malli-equal?-comparison-test
  (testing "Direct comparison of strict vs loose behavior"
    (with-redefs [schemallic.comparer.debug/debug-mismatch (fn [& _] false)]
      (let [map1 [:map [:id :int] [:name :str]]
            map2 [:map [:id :int] [:name :str] [:email :str]]]
        (is (false? (malli-equal? map1 map2)))
        (is (true? (malli-equiv? map1 map2))))

      (let [enum1 [:enum :admin :user]
            enum2 [:enum :admin :user :guest]]
        (is (false? (malli-equal? enum1 enum2)))
        (is (true? (malli-equiv? enum1 enum2))))

      (let [schema [:map [:id :int] [:name [:re #"^[A-Za-z]+$"]] [:role [:enum :admin :user]]]]
        (is (true? (malli-equal? schema schema)))
        (is (true? (malli-equiv? schema schema))))

      (is (= (malli-equal? [1 2 3] [1 2 3])
             (malli-equiv? [1 2 3] [1 2 3])))
      (is (= (malli-equal? #"test" #"different")
             (malli-equiv? #"test" #"different")))
      (is (= (malli-equal? 42 43)
             (malli-equiv? 42 43))))))

(deftest malli-equiv?-complex-scenarios-test
  (testing "Complex nested schema equivalence"
    (with-redefs [schemallic.comparer.debug/debug-mismatch (fn [& _] false)]
      (let [schema1 [:map
                     [:user [:map [:id :int] [:profile [:map [:name :str]]]]]
                     [:settings [:map [:theme :str]]]]
            schema2 [:map
                     [:user [:map [:id :int] [:email :str] [:profile [:map [:name :str] [:bio :str]]]]]
                     [:settings [:map [:theme :str] [:lang :keyword]]]
                     [:metadata [:map [:created :inst]]]]]
        (is (true? (malli-equiv? schema1 schema2))))

      (let [schema1 [:map
                     [:role [:enum :admin :user]]
                     [:permissions [:map [:read :bool]]]]
            schema2 [:map
                     [:role [:enum :admin :user :guest]]
                     [:permissions [:map [:read :bool] [:write :bool]]]]]
        (is (true? (malli-equiv? schema1 schema2))))

      (let [schema1 [:map [:role [:enum :admin :user]]]
            schema2 [:map [:role [:re #"admin|user"]]]]
        (is (false? (malli-equiv? schema1 schema2))))))

  (testing "Edge cases for equivalence"
    (with-redefs [schemallic.comparer.debug/debug-mismatch (fn [& _] false)]
      (is (true? (malli-equiv? [:map] [:map [:extra :key]])))
      (is (false? (malli-equiv? [:enum] [:enum :value])))

      (is (true? (malli-equiv? [:map [:single :key]]
                               [:map [:single :key] [:extra1 :val1] [:extra2 :val2]])))
      (is (true? (malli-equiv? [:enum :single] [:enum :single :extra1 :extra2])))

      (is (true? (malli-equiv? nil nil)))
      (is (false? (malli-equiv? nil [:map]))))))