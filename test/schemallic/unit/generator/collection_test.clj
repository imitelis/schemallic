(ns schemallic.unit.generator.collection-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.generator.collection :refer [collection-hints collection-size-bounds
                                            contains-fmap sort-fmap]])
  (:import
   [clojure.lang PersistentTreeMap PersistentTreeSet]))

(deftest sort-fmap-test
  (testing "ascending on :vec"
    (let [fmap (sort-fmap false :vec)]
      (is (= [1 2 3 4] (fmap [4 2 3 1])))
      (is (= [] (fmap [])))
      (is (= ["a" "b" "c"] (fmap ["c" "a" "b"]))))))

(deftest sort-fmap-descending-test
  (testing "descending on :vec"
    (let [fmap (sort-fmap true :vec)]
      (is (= [4 3 2 1] (fmap [4 2 3 1])))
      (is (= [] (fmap [])))
      (is (= ["c" "b" "a"] (fmap ["c" "a" "b"]))))))

(deftest sort-fmap-tuple-set-test
  (testing "ascending on :tuple"
    (let [fmap (sort-fmap false :tuple)]
      (is (= [1 2] (fmap [2 1])))
      (is (= [1 2 3] (fmap [1 2 3])))
      (is (= [] (fmap [])))))

  (testing "ascending and descending on :set produce sorted-sets"
    (let [fmap (sort-fmap false :set)
          result (fmap #{3 1 2})]
      (is (instance? PersistentTreeSet result))
      (is (= '(1 2 3) (seq result))))

    (let [fmap (sort-fmap true :set)
          result (fmap #{3 1 2})]
      (is (instance? PersistentTreeSet result))
      (is (= '(3 2 1) (seq result))))))

(deftest sort-fmap-map-function-test
  (testing "ascending on :map produces a sorted-map"
    (let [fmap (sort-fmap false :map)
          result (fmap {:b 2 :a 1})]
      (is (instance? PersistentTreeMap result))
      (is (= '([:a 1] [:b 2]) (seq result)))))

  (testing "descending on :map produces a descending sorted-map"
    (let [fmap (sort-fmap true :map)
          result (fmap {"b" 2 "a" 1})]
      (is (instance? PersistentTreeMap result))
      (is (= '(["b" 2] ["a" 1]) (seq result)))))

  (testing "returned value is a function"
    (is (fn? (sort-fmap false :vec)))
    (is (fn? (sort-fmap true :set)))
    (is (fn? (sort-fmap false :map)))))

(deftest contains-fmap-test
  (testing "appends the value when missing"
    (let [fmap (contains-fmap 5)]
      (is (= [1 2 5] (fmap [1 2]))))
    (let [fmap (contains-fmap "x")]
      (is (= ["a" "b" "x"] (fmap ["a" "b"]))))
    (let [fmap (contains-fmap 4)]
      (is (= [1 2 3 4] (fmap [1 2 3]))))))

(deftest contains-fmap-edge-test
  (testing "is a no-op when already present"
    (let [fmap (contains-fmap 5)]
      (is (= [5 1 2] (fmap [5 1 2])))
      (is (= [1 5 2] (fmap [1 5 2])))))

  (testing "is idempotent for sets"
    (let [fmap (contains-fmap 5)]
      (is (= #{1 2 5} (fmap #{1 2})))
      (is (= #{1 2 5} (fmap #{1 2 5})))
      (is (= #{5} (fmap #{})))))

  (testing "works for arbitrary values"
    (let [fmap (contains-fmap :key)]
      (is (= [:a :b :key] (fmap [:a :b]))))
    (let [fmap (contains-fmap nil)]
      (is (= [1 nil] (fmap [1])))))

  (testing "returned value is a function"
    (is (fn? (contains-fmap 1)))
    (is (fn? (contains-fmap :k)))))

(deftest collection-size-bounds-test
  (testing "explicit min and max counts win"
    (is (= [5 3] (collection-size-bounds {:min-count 5 :max-count 3}))))

  (testing "non-empty and empty flags provide defaults"
    (is (= [1 nil] (collection-size-bounds {:non-empty true})))
    (is (= [nil 0] (collection-size-bounds {:empty true})))))

(deftest collection-size-bounds-edge-test
  (testing "no size props"
    (is (= [nil nil] (collection-size-bounds {}))))

  (testing "explicit zero bounds are retained"
    (is (= [0 0] (collection-size-bounds {:min-count 0 :max-count 0})))))

(deftest collection-hints-test
  (testing "returns base unchanged when no strategy applies"
    (is (= [:vector :int] (collection-hints [:vector :int] {} :vec)))
    (let [base [:map [:a :int]]]
      (is (= base (collection-hints base {:min-count 1} :map))))
    (is (= [:set :int] (collection-hints [:set :int] {} :set)))))

(deftest collection-hints-count-props-test
  (testing "min/max-count and non-empty/empty attach :gen/schema on :vec"
    (is (= [:vector {:gen/schema [:vector {:min 5} :int]} :int]
           (collection-hints [:vector :int] {:min-count 5} :vec)))
    (is (= [:vector {:gen/schema [:vector {:max 3} :int]} :int]
           (collection-hints [:vector :int] {:max-count 3} :vec)))
    (is (= [:vector {:gen/schema [:vector {:min 1} :int]} :int]
           (collection-hints [:vector :int] {:non-empty true} :vec)))
    (is (= [:vector {:gen/schema [:vector {:max 0} :int]} :int]
           (collection-hints [:vector :int] {:empty true} :vec)))
    (is (= [:sequential {:gen/schema [:sequential {:max 0} :int]} :int]
           (collection-hints [:sequential :int] {:empty true} :vec)))))

(deftest collection-hints-list-sequential-test
  (testing "list/sequential bases classify as :vec for gen/schema"
    (is (= [:list {:gen/schema [:list {:max 3} :string]} :string]
           (collection-hints [:list :string] {:max-count 3} :vec)))))

(deftest collection-hints-non-vec-counts-test
  (testing "min/max-count do not attach :gen/schema on non-:vec kinds"
    (is (= [:set :int] (collection-hints [:set :int] {:min-count 5} :set)))
    (is (= [:tuple :int :string] (collection-hints [:tuple :int :string] {:min-count 2} :tuple)))
    (is (= [:list :string] (collection-hints [:list :string] {:min-count 2} :list)))))

(deftest collection-hints-sorted-test
  (testing ":sorted attaches a sorting :gen/fmap"
    (let [[schema-type props] (collection-hints [:vector :int] {:sorted true} :vec)]
      (is (= :vector schema-type))
      (is (fn? (:gen/fmap props)))
      (is (= [1 2 3 4] ((:gen/fmap props) [4 2 3 1]))))))

(deftest collection-hints-contains-test
  (testing ":contains attaches an append :gen/fmap on vec/set"
    (let [[_ props] (collection-hints [:vector :int] {:contains 5} :vec)]
      (is (= [1 2 5] ((:gen/fmap props) [1 2]))))
    (let [[_ props] (collection-hints [:set :int] {:contains 5} :set)]
      (is (= #{1 2 5} ((:gen/fmap props) #{1 2}))))
    (is (fn? (:gen/fmap (second (collection-hints [:set :int] {:contains 5} :set)))))))

(deftest collection-hints-contains-sorted-test
  (testing ":contains + :sorted compose (append then sort)"
    (let [[_ props] (collection-hints [:vector :int] {:contains 5 :sorted true} :vec)]
      (is (= [1 2 5] ((:gen/fmap props) [2 1]))))))

(deftest collection-hints-sorted-count-test
  (testing ":sorted + :min-count attach both :gen/fmap and :gen/schema"
    (let [[schema-type props] (collection-hints [:vector :int] {:sorted true :min-count 5} :vec)]
      (is (= :vector schema-type))
      (is (= [:vector {:min 5} :int] (:gen/schema props)))
      (is (fn? (:gen/fmap props))))))
