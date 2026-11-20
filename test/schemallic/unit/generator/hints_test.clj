(ns schemallic.unit.generator.hints-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.generator.hints :refer [gen-hints]])
  (:import
   [clojure.lang PersistentTreeMap PersistentTreeSet]))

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
      (is (= [] ((:gen/fmap props) []))))))

(deftest gen-hints-counts-test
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
      (is (= base (gen-hints base {:min-count 1}))))))

(deftest gen-hints-sorted-collections-test
  (testing "sorted sets get a sorted-set fmap"
    (let [[schema-type props] (gen-hints [:set :int] {:sorted true})
          fmap (:gen/fmap props)
          result (fmap #{3 1 2})]
      (is (= :set schema-type))
      (is (instance? PersistentTreeSet result))
      (is (= '(1 2 3) (seq result)))))

  (testing "sorted-desc sets get a descending sorted-set fmap"
    (let [[schema-type props] (gen-hints [:set :int] {:sorted-desc true})
          fmap (:gen/fmap props)
          result (fmap #{3 1 2})]
      (is (= :set schema-type))
      (is (instance? PersistentTreeSet result))
      (is (= '(3 2 1) (seq result)))))

  (testing "sorted maps get a sorted-map fmap"
    (let [[schema-type props] (gen-hints [:map [:a :int]] {:sorted true})
          fmap (:gen/fmap props)
          result (fmap {:b 2 :a 1})]
      (is (= :map schema-type))
      (is (instance? PersistentTreeMap result))
      (is (= '([:a 1] [:b 2]) (seq result))))))

(deftest gen-hints-composition-test
  (testing "sorted-desc map-of gets a descending sorted-map fmap"
    (let [[schema-type props] (gen-hints [:map-of :string :int] {:sorted-desc true})
          fmap (:gen/fmap props)
          result (fmap {"b" 2 "a" 1})]
      (is (= :map-of schema-type))
      (is (instance? PersistentTreeMap result))
      (is (= '(["b" 2] ["a" 1]) (seq result)))))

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
