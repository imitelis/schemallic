(ns schemallic.unit.generator.collection-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.generator.collection :refer [collection-hints contains-fmap sort-fmap]]))

(deftest sort-fmap-test
  (testing "ascending on :vec"
    (let [fmap (sort-fmap false :vec)]
      (is (= [1 2 3 4] (fmap [4 2 3 1])))
      (is (= [] (fmap [])))
      (is (= ["a" "b" "c"] (fmap ["c" "a" "b"])))))

  (testing "descending on :vec"
    (let [fmap (sort-fmap true :vec)]
      (is (= [4 3 2 1] (fmap [4 2 3 1])))
      (is (= [] (fmap [])))
      (is (= ["c" "b" "a"] (fmap ["c" "a" "b"])))))

  (testing "ascending on :tuple"
    (let [fmap (sort-fmap false :tuple)]
      (is (= [1 2] (fmap [2 1])))
      (is (= [1 2 3] (fmap [1 2 3])))))

  (testing "descending on :set produces a descending sorted-set"
    (let [fmap (sort-fmap false :set)]
      (is (= (sorted-set 1 2 3) (fmap #{3 1 2})))
      (is (= #{1 2 3} (fmap #{3 1 2}))))

    (let [fmap (sort-fmap true :set)]
      (is (= (seq (sorted-set-by #(compare %2 %1) 1 2 3)) (seq (fmap #{3 1 2}))))))

  (testing "ascending on :map produces a sorted-map"
    (let [fmap (sort-fmap false :map)]
      (is (= (sorted-map :a 1 :b 2) (fmap {:b 2 :a 1})))
      (is (= {:a 1 :b 2} (fmap {:b 2 :a 1})))))

  (testing "descending on :map produces a descending sorted-map"
    (let [fmap (sort-fmap true :map)]
      (is (= (seq (sorted-map-by #(compare %2 %1) "a" 1 "b" 2))
             (seq (fmap {"b" 2 "a" 1}))))))

  (testing "returned value is a function"
    (is (fn? (sort-fmap false :vec)))
    (is (fn? (sort-fmap true :set)))
    (is (fn? (sort-fmap false :map)))))

(deftest contains-fmap-test
  (testing "appends the value when missing"
    (let [fmap (contains-fmap 5)]
      (is (= [1 2 5] (fmap [1 2]))))
    (let [fmap (contains-fmap "x")]
      (is (= ["a" "b" "x"] (fmap ["a" "b"])))))

  (testing "is a no-op when already present"
    (let [fmap (contains-fmap 5)]
      (is (= [5 1 2] (fmap [5 1 2])))
      (is (= [1 5 2] (fmap [1 5 2])))))

  (testing "is idempotent for sets"
    (let [fmap (contains-fmap 5)]
      (is (= #{1 2 5} (fmap #{1 2})))
      (is (= #{1 2 5} (fmap #{1 2 5})))))

  (testing "works for arbitrary values"
    (let [fmap (contains-fmap :key)]
      (is (= [:a :b :key] (fmap [:a :b]))))
    (let [fmap (contains-fmap nil)]
      (is (= [1 nil] (fmap [1])))))

  (testing "returned value is a function"
    (is (fn? (contains-fmap 1)))
    (is (fn? (contains-fmap :k)))))

(deftest collection-hints-test
  (testing "returns base unchanged when no strategy applies"
    (is (= [:vector :int] (collection-hints [:vector :int] {} :vec)))
    (is (= [:set :int] (collection-hints [:set :int] {:min-count 5} :set)))
    (let [base [:map [:a :int]]]
      (is (= base (collection-hints base {:min-count 1} :map)))))

  (testing "min/max-count and non-empty/empty attach :gen/schema on :vec"
    (is (= [:vector {:gen/schema [:vector {:min 5} :int]} :int]
           (collection-hints [:vector :int] {:min-count 5} :vec)))
    (is (= [:vector {:gen/schema [:vector {:max 3} :int]} :int]
           (collection-hints [:vector :int] {:max-count 3} :vec)))
    (is (= [:vector {:gen/schema [:vector {:min 1} :int]} :int]
           (collection-hints [:vector :int] {:non-empty true} :vec)))
    (is (= [:vector {:gen/schema [:vector {:max 0} :int]} :int]
           (collection-hints [:vector :int] {:empty true} :vec))))

  (testing "list/sequential bases classify as :vec for gen/schema"
    (is (= [:list {:gen/schema [:list {:max 3} :string]} :string]
           (collection-hints [:list :string] {:max-count 3} :vec))))

  (testing "min/max-count do not attach :gen/schema on non-:vec kinds"
    (is (= [:set :int] (collection-hints [:set :int] {:min-count 5} :set)))
    (is (= [:tuple :int :string] (collection-hints [:tuple :int :string] {:min-count 2} :tuple))))

  (testing ":sorted attaches a sorting :gen/fmap"
    (let [[schema-type props] (collection-hints [:vector :int] {:sorted true} :vec)]
      (is (= :vector schema-type))
      (is (fn? (:gen/fmap props)))
      (is (= [1 2 3 4] ((:gen/fmap props) [4 2 3 1])))))

  (testing ":contains attaches an append :gen/fmap on vec/set"
    (let [[_ props] (collection-hints [:vector :int] {:contains 5} :vec)]
      (is (= [1 2 5] ((:gen/fmap props) [1 2]))))
    (let [[_ props] (collection-hints [:set :int] {:contains 5} :set)]
      (is (= #{1 2 5} ((:gen/fmap props) #{1 2})))))

  (testing ":contains + :sorted compose (append then sort)"
    (let [[_ props] (collection-hints [:vector :int] {:contains 5 :sorted true} :vec)]
      (is (= [1 2 5] ((:gen/fmap props) [2 1])))))

  (testing ":sorted + :min-count attach both :gen/fmap and :gen/schema"
    (let [[schema-type props] (collection-hints [:vector :int] {:sorted true :min-count 5} :vec)]
      (is (= :vector schema-type))
      (is (= [:vector {:min 5} :int] (:gen/schema props)))
      (is (fn? (:gen/fmap props))))))
