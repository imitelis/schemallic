(ns schemallic.unit.generator.collection-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.generator.collection :refer [contains-fmap gen-hints sort-fmap]]))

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

(deftest gen-hints-test
  (testing "leaves bare keywords and unknown kinds unchanged"
    (is (= :vector (gen-hints :vector {:sorted true})))
    (is (= :int (gen-hints :int {:sorted true})))
    (is (= [:set :int] (gen-hints [:set :int] {:min-count 2}))))

  (testing "no hints when no applicable props"
    (is (= [:vector :int] (gen-hints [:vector :int] {}))))

  (testing "attaches :gen/fmap to a :sorted vector base"
    (let [[schema-type props child] (gen-hints [:vector :int] {:sorted true})]
      (is (= :vector schema-type))
      (is (fn? (:gen/fmap props)))
      (is (= [:int] (vector child)))
      (is (= [1 2 3 4] ((:gen/fmap props) [4 2 3 1])))
      (is (= [] ((:gen/fmap props) [])))))

  (testing "attaches :gen/fmap to a :sorted-desc vector base"
    (let [[schema-type props _child] (gen-hints [:vector :double] {:sorted-desc true})]
      (is (= :vector schema-type))
      (is (fn? (:gen/fmap props)))
      (is (= [4 3 2 1] ((:gen/fmap props) [4 2 3 1])))))

  (testing "merges :gen/fmap into an existing props map"
    (let [[schema-type props] (gen-hints [:vector {:closed true} :int] {:sorted true})]
      (is (= :vector schema-type))
      (is (= {:closed true} (dissoc props :gen/fmap)))
      (is (fn? (:gen/fmap props)))))

  (testing ":min-count/:max-count attach :gen/schema for vector-like bases"
    (let [[schema-type props _child] (gen-hints [:vector :int] {:min-count 5})]
      (is (= :vector schema-type))
      (is (= [:vector {:min 5} :int] (:gen/schema props))))

    (let [[schema-type props] (gen-hints [:list :string] {:max-count 3})]
      (is (= :list schema-type))
      (is (= [:list {:max 3} :string] (:gen/schema props)))))

  (testing ":non-empty/:empty map to :gen/schema min/max"
    (let [[_ props] (gen-hints [:vector :int] {:non-empty true})]
      (is (= [:vector {:min 1} :int] (:gen/schema props))))
    (let [[_ props] (gen-hints [:sequential :int] {:empty true})]
      (is (= [:sequential {:max 0} :int] (:gen/schema props)))))

  (testing ":min-count does not attach :gen/schema on maps"
    (let [base [:map [:a :int]]]
      (is (= base (gen-hints base {:min-count 1})))))

  (testing "sorted sets get a sorted-set fmap"
    (let [[schema-type props] (gen-hints [:set :int] {:sorted true})
          fmap (:gen/fmap props)]
      (is (= :set schema-type))
      (is (= #{1 2 3} (fmap #{3 1 2})))
      (is (= (sorted-set 1 2 3) (fmap #{3 1 2})))))

  (testing "sorted-desc sets get a descending sorted-set fmap"
    (let [[schema-type props] (gen-hints [:set :int] {:sorted-desc true})
          fmap (:gen/fmap props)]
      (is (= :set schema-type))
      (is (= (seq (sorted-set-by #(compare %2 %1) 1 2 3)) (seq (fmap #{3 1 2}))))))

  (testing "sorted maps get a sorted-map fmap"
    (let [[schema-type props] (gen-hints [:map [:a :int]] {:sorted true})
          fmap (:gen/fmap props)]
      (is (= :map schema-type))
      (is (= {:a 1 :b 2} (fmap {:b 2 :a 1})))
      (is (= (sorted-map :a 1 :b 2) (fmap {:b 2 :a 1})))))

  (testing "sorted-desc map-of gets a descending sorted-map fmap"
    (let [[schema-type props] (gen-hints [:map-of :string :int] {:sorted-desc true})
          fmap (:gen/fmap props)]
      (is (= :map-of schema-type))
      (is (= (seq (sorted-map-by #(compare %2 %1) "a" 1 "b" 2))
             (seq (fmap {"b" 2 "a" 1}))))))

  (testing "sorted tuples sort the generated vector"
    (let [[schema-type props] (gen-hints [:tuple :int :string] {:sorted true})
          fmap (:gen/fmap props)]
      (is (= :tuple schema-type))
      (is (= [1 2] (fmap [2 1])))))

  (testing ":contains appends when missing"
    (let [[_ props] (gen-hints [:vector :int] {:contains 5})
          fmap (:gen/fmap props)]
      (is (= [1 2 5] (fmap [1 2])))
      (is (= [5 1 2] (fmap [5 1 2]))))
    (let [[_ props] (gen-hints [:set :int] {:contains 5})
          fmap (:gen/fmap props)]
      (is (= #{1 2 5} (fmap #{1 2})))))

  (testing ":contains + :sorted compose (append then sort)"
    (let [[_ props] (gen-hints [:vector :int] {:contains 5 :sorted true})
          fmap (:gen/fmap props)]
      (is (= [1 2 5] (fmap [2 1]))))))
