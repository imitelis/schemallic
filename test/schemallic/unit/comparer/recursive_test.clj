(ns schemallic.unit.comparer.recursive-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.comparer.recursive :refer [collection-equal? map-fields-equal?
                                          map-schema-equal? regex-schema-equal?
                                          vector-equal?]]))

(deftest regex-schema-equal?-test
  (testing "Delegates to equality function with incremented depth"
    (let [call-args (atom [])
          debug-fn (fn [& _] nil)
          mock-equal-fn (fn [a b depth]
                          (swap! call-args conj [a b depth])
                          true)
          schema-a [:re #"test"]
          schema-b [:re #"test"]]
      (is (true? (regex-schema-equal? schema-a schema-b 5 debug-fn mock-equal-fn)))
      (is (= 1 (count @call-args)))
      (let [[arg-a arg-b arg-depth] (first @call-args)]
        (is (= (str arg-a) (str #"test")))
        (is (= (str arg-b) (str #"test")))
        (is (= 6 arg-depth)))))

  (testing "Extracts pattern from second position"
    (let [call-args (atom [])
          debug-fn (fn [& _] nil)
          mock-equal-fn (fn [a b depth]
                          (swap! call-args conj [a b depth])
                          false)
          schema-a [:re #"foo"]
          schema-b [:re #"bar"]]
      (is (false? (regex-schema-equal? schema-a schema-b 0 debug-fn mock-equal-fn)))
      (let [[arg-a arg-b _] (first @call-args)]
        (is (= (str arg-a) (str #"foo")))
        (is (= (str arg-b) (str #"bar"))))))

  (testing "Returns result from equality function"
    (let [debug-fn (fn [& _] nil)
          mock-equal-fn (constantly true)]
      (is (true? (regex-schema-equal? [:re #"x"] [:re #"y"] 0 debug-fn mock-equal-fn))))
    (let [debug-fn (fn [& _] nil)
          mock-equal-fn (constantly false)]
      (is (false? (regex-schema-equal? [:re #"x"] [:re #"y"] 0 debug-fn mock-equal-fn))))))

(deftest vector-equal?-test
  (testing "Equal length vectors with equal elements"
    (let [mock-equal-fn (constantly true)
          debug-fn (fn [& _] nil)]
      (is (true? (vector-equal? [1 2 3] [4 5 6] 0 debug-fn mock-equal-fn)))))

  (testing "Different length vectors are not equal"
    (let [mock-equal-fn (constantly true)
          debug-fn (fn [& _] nil)]
      (is (false? (vector-equal? [1 2] [1 2 3] 0 debug-fn mock-equal-fn)))))

  (testing "Same length with unequal elements"
    (let [mock-equal-fn (constantly false)
          debug-fn (fn [& _] nil)]
      (is (false? (vector-equal? [1 2] [3 4] 0 debug-fn mock-equal-fn)))))

  (testing "Empty vectors are equal"
    (let [mock-equal-fn (constantly true)
          debug-fn (fn [& _] nil)]
      (is (true? (vector-equal? [] [] 0 debug-fn mock-equal-fn)))))

  (testing "Calls equality function with incremented depth"
    (let [call-args (atom [])
          mock-equal-fn (fn [a b depth]
                          (swap! call-args conj [a b depth])
                          true)
          debug-fn (fn [& _] nil)]
      (vector-equal? [:a :b] [:x :y] 3 debug-fn mock-equal-fn)
      (is (= 2 (count @call-args)))
      (is (every? #(= 4 (nth % 2)) @call-args))))

  (testing "Calls debug function on mismatch"
    (let [debug-calls (atom [])
          debug-fn (fn [& args] (swap! debug-calls conj args))
          mock-equal-fn (constantly false)]
      (is (false? (vector-equal? [1 2] [3 4] 0 debug-fn mock-equal-fn)))
      (is (= 1 (count @debug-calls)))
      (let [[msg arg1 arg2] (first @debug-calls)]
        (is (= "Vector mismatch:" msg))
        (is (= [1 2] arg1))
        (is (= [3 4] arg2))))))

(deftest collection-equal?-test
  (testing "Equal collections"
    (let [mock-equal-fn (constantly true)
          debug-fn (fn [& _] nil)]
      (is (true? (collection-equal? '(1 2 3) '(4 5 6) 0 debug-fn mock-equal-fn)))))

  (testing "Different length collections"
    (let [mock-equal-fn (constantly true)
          debug-fn (fn [& _] nil)]
      (is (false? (collection-equal? '(1 2) '(1 2 3) 0 debug-fn mock-equal-fn)))))

  (testing "Same length with unequal elements"
    (let [mock-equal-fn (constantly false)
          debug-fn (fn [& _] nil)]
      (is (false? (collection-equal? '(1 2) '(3 4) 0 debug-fn mock-equal-fn)))))

  (testing "Empty collections are equal"
    (let [mock-equal-fn (constantly true)
          debug-fn (fn [& _] nil)]
      (is (true? (collection-equal? '() '() 0 debug-fn mock-equal-fn)))))

  (testing "Calls equality function with incremented depth"
    (let [call-args (atom [])
          mock-equal-fn (fn [a b depth]
                          (swap! call-args conj [a b depth])
                          true)
          debug-fn (fn [& _] nil)]
      (collection-equal? '(:a :b) '(:x :y) 2 debug-fn mock-equal-fn)
      (is (= 2 (count @call-args)))
      (is (every? #(= 3 (nth % 2)) @call-args))))

  (testing "Calls debug function on mismatch"
    (let [debug-calls (atom [])
          debug-fn (fn [& args] (swap! debug-calls conj args))
          mock-equal-fn (constantly false)]
      (is (false? (collection-equal? '(1 2) '(3 4) 0 debug-fn mock-equal-fn)))
      (is (= 1 (count @debug-calls)))
      (let [[msg arg1 arg2] (first @debug-calls)]
        (is (= "Coll mismatch:" msg))
        (is (= '(1 2) arg1))
        (is (= '(3 4) arg2))))))

(deftest map-fields-equal?-test
  (testing "Maps with same keys and equal values"
    (let [mock-equal-fn (constantly true)
          debug-fn (fn [& _] nil)
          fields-a [[:key1 :int] [:key2 :str]]
          fields-b [[:key1 :int] [:key2 :str]]]
      (is (true? (map-fields-equal? fields-a fields-b 0 debug-fn mock-equal-fn)))))

  (testing "Maps with different keys"
    (let [mock-equal-fn (constantly true)
          debug-fn (fn [& _] nil)
          fields-a [[:key1 :int]]
          fields-b [[:key2 :str]]]
      (is (false? (map-fields-equal? fields-a fields-b 0 debug-fn mock-equal-fn)))))

  (testing "Same keys different order"
    (let [mock-equal-fn (constantly true)
          debug-fn (fn [& _] nil)
          fields-a [[:key1 :int] [:key2 :str]]
          fields-b [[:key2 :str] [:key1 :int]]]
      (is (true? (map-fields-equal? fields-a fields-b 0 debug-fn mock-equal-fn)))))

  (testing "Same keys with unequal values"
    (let [call-count (atom 0)
          mock-equal-fn (fn [& _]
                          (swap! call-count inc)
                          (= @call-count 1))
          debug-fn (fn [& _] nil)
          fields-a [[:key1 :int] [:key2 :str]]
          fields-b [[:key1 :int] [:key2 :bool]]]
      (is (false? (map-fields-equal? fields-a fields-b 0 debug-fn mock-equal-fn)))))

  (testing "Empty field collections"
    (let [mock-equal-fn (constantly true)
          debug-fn (fn [& _] nil)]
      (is (true? (map-fields-equal? [] [] 0 debug-fn mock-equal-fn)))))

  (testing "Calls equality function with incremented depth"
    (let [call-args (atom [])
          mock-equal-fn (fn [a b depth]
                          (swap! call-args conj [a b depth])
                          true)
          debug-fn (fn [& _] nil)
          fields-a [[:key1 :int]]
          fields-b [[:key1 :str]]]
      (map-fields-equal? fields-a fields-b 5 debug-fn mock-equal-fn)
      (is (= 1 (count @call-args)))
      (let [[_ _ depth] (first @call-args)]
        (is (= 6 depth)))))

  (testing "Calls debug function on key mismatch"
    (let [debug-calls (atom [])
          debug-fn (fn [& args] (swap! debug-calls conj args))
          mock-equal-fn (constantly true)
          fields-a [[:a :int]]
          fields-b [[:b :str]]]
      (is (false? (map-fields-equal? fields-a fields-b 0 debug-fn mock-equal-fn)))
      (is (= 1 (count @debug-calls)))
      (let [[msg _ _] (first @debug-calls)]
        (is (= "Different map keys:" msg)))))

  (testing "Calls debug function on value mismatch"
    (let [debug-calls (atom [])
          debug-fn (fn [& args] (swap! debug-calls conj args))
          mock-equal-fn (constantly false)
          fields-a [[:key :int]]
          fields-b [[:key :str]]]
      (is (false? (map-fields-equal? fields-a fields-b 0 debug-fn mock-equal-fn)))
      (is (= 1 (count @debug-calls)))
      (let [[msg key] (first @debug-calls)]
        (is (= "Mismatch at key:" msg))
        (is (= :key key))))))

(deftest map-schema-equal?-test
  (testing "Delegates to map-fields-equal? with extracted fields"
    (let [mock-equal-fn (constantly true)
          debug-fn (fn [& _] nil)
          schema-a [:map [:key1 :int] [:key2 :str]]
          schema-b [:map [:key1 :int] [:key2 :str]]]
      (is (true? (map-schema-equal? schema-a schema-b 0 debug-fn mock-equal-fn)))))

  (testing "Empty map schemas"
    (let [mock-equal-fn (constantly true)
          debug-fn (fn [& _] nil)
          schema-a [:map]
          schema-b [:map]]
      (is (true? (map-schema-equal? schema-a schema-b 0 debug-fn mock-equal-fn)))))

  (testing "Extracts fields correctly"
    (let [call-args (atom [])
          mock-fields-equal? (fn [fields-a fields-b depth _ _]
                               (swap! call-args conj [fields-a fields-b depth])
                               true)
          debug-fn (fn [& _] nil)
          mock-equal-fn (constantly true)
          schema-a [:map [:a :int] [:b :str]]
          schema-b [:map [:a :int] [:b :str]]]
      (with-redefs [schemallic.comparer.recursive/map-fields-equal? mock-fields-equal?]
        (map-schema-equal? schema-a schema-b 3 debug-fn mock-equal-fn)
        (is (= 1 (count @call-args)))
        (let [[fields-a fields-b depth] (first @call-args)]
          (is (= [[:a :int] [:b :str]] fields-a))
          (is (= [[:a :int] [:b :str]] fields-b))
          (is (= 3 depth)))))))

(deftest recursive-functions-joined-test
  (testing "All recursive functions work with mock equality function"
    (let [mock-equal-fn (constantly true)
          debug-fn (fn [& _] nil)]

      (is (true? (regex-schema-equal? [:re #"a"] [:re #"b"] 0 debug-fn mock-equal-fn)))

      (is (true? (vector-equal? [1 2] [3 4] 0 debug-fn mock-equal-fn)))

      (is (true? (collection-equal? '(1 2) '(3 4) 0 debug-fn mock-equal-fn)))

      (is (true? (map-schema-equal? [:map [:a :x]] [:map [:a :y]] 0 debug-fn mock-equal-fn)))))

  (testing "Depth parameter is correctly passed and incremented"
    (let [depths (atom [])
          mock-equal-fn (fn [_ _ depth]
                          (swap! depths conj depth)
                          true)
          debug-fn (fn [& _] nil)]

      (regex-schema-equal? [:re #"a"] [:re #"b"] 10 debug-fn mock-equal-fn)
      (vector-equal? [1] [2] 20 debug-fn mock-equal-fn)
      (collection-equal? '(1) '(2) 30 debug-fn mock-equal-fn)

      (is (some #(= % 11) @depths))
      (is (some #(= % 21) @depths))
      (is (some #(= % 31) @depths)))))