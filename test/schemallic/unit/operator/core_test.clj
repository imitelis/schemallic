(ns schemallic.unit.operator.core-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [malli.core :as m]
   [schemallic.operator.core :refer [malli-extend
                                     malli-info
                                     malli-intersect
                                     malli-merge
                                     malli-patch]]))

(deftest malli-extend-test
  (testing "adds new keys from m2 into m1"
    (is (= [:map [:a :int] [:b :string]]
           (m/form (malli-extend [:map [:a :int]] [:map [:b :string]])))))

  (testing "first schema wins on conflict — existing keys never overwritten"
    (is (= [:map [:a :int]]
           (m/form (malli-extend [:map [:a :int]] [:map [:a :string]])))))

  (testing "preserves all keys from both schemas"
    (let [result (m/form (malli-extend [:map [:a :int] [:b :boolean]] [:map [:c :string]]))]
      (is (some #(= % [:a :int]) (rest result)))
      (is (some #(= % [:b :boolean]) (rest result)))
      (is (some #(= % [:c :string]) (rest result))))))

(deftest malli-merge-test
  (testing "merges two flat maps"
    (is (= [:map [:a :int] [:b :string]]
           (m/form (malli-merge [:map [:a :int]] [:map [:b :string]])))))

  (testing "second schema overrides first on conflict"
    (is (= [:map [:a :string]]
           (m/form (malli-merge [:map [:a :int]] [:map [:a :string]])))))

  (testing "extend is additive, merge overrides — they differ on conflict"
    (let [m1 [:map [:a :int] [:b :boolean]]
          m2 [:map [:c :string] [:a :keyword]]]
      (is (not= (m/form (malli-merge m1 m2))
                (m/form (malli-extend m1 m2)))))))

(deftest malli-intersect-test
  (testing "returns only shared keys"
    (let [result (m/form (malli-intersect [:map [:a :int] [:b :string]]
                                          [:map [:a :int] [:c :boolean]]))]
      (is (some #(= % [:a :int]) (rest result)))
      (is (not (some #(= (first %) :b) (rest result))))
      (is (not (some #(= (first %) :c) (rest result))))))

  (testing "returns empty map when no shared keys"
    (let [result (m/form (malli-intersect [:map [:a :int]]
                                          [:map [:b :string]]))]
      (is (or (= [:map] result) (= :map result)))))

  (testing "recurses into nested maps"
    (let [result (m/form (malli-intersect [:map [:nested [:map [:x :int] [:y :string]]]]
                                          [:map [:nested [:map [:x :int] [:z :boolean]]]]))
          nested (second (first (filter #(= (first %) :nested) (rest result))))]
      (is (some #(= % [:x :int]) (rest nested)))
      (is (not (some #(= (first %) :y) (rest nested))))
      (is (not (some #(= (first %) :z) (rest nested)))))))

(deftest malli-patch-test
  (testing "adds new keys from m2 into m1"
    (let [result (m/form (malli-patch [:map [:a :int]] [:map [:b :string]]))]
      (is (some #(= % [:a :int]) (rest result)))
      (is (some #(= % [:b :string]) (rest result)))))

  (testing "m2 values override m1 on conflict"
    (let [result (m/form (malli-patch [:map [:a :int]] [:map [:a :string]]))]
      (is (some #(= % [:a :string]) (rest result)))
      (is (not (some #(= % [:a :int]) (rest result))))))

  (testing "non-map m2 replaces m1 (seed wins)"
    (is (= :string
           (m/form (malli-patch [:map [:a :int]] :string)))))

  (testing "recursive patch on nested maps"
    (let [result (m/form (malli-patch [:map [:nested [:map [:x :int] [:y :string]]]]
                                      [:map [:nested [:map [:x :keyword] [:z :boolean]]]]))
          nested (second (first (filter #(= (first %) :nested) (rest result))))]
      (is (some #(= % [:x :keyword]) (rest nested)))
      (is (some #(= % [:y :string]) (rest nested)))
      (is (some #(= % [:z :boolean]) (rest nested))))))

(deftest malli-info-test
  (let [schema [:map [:name :string] [:age :int]]
        info   (malli-info schema)]

    (testing "returns all top-level keys"
      (is (contains? info :schema))
      (is (contains? info :structure))
      (is (contains? info :keys))
      (is (contains? info :types))
      (is (contains? info :behavior)))

    (testing ":schema section"
      (is (contains? (:schema info) :valid?))
      (is (contains? (:schema info) :closed?))
      (is (true? (get-in info [:schema :valid?]))))

    (testing ":structure section"
      (is (contains? (:structure info) :total-nodes))
      (is (contains? (:structure info) :max-depth))
      (is (contains? (:structure info) :nested-maps))
      (is (pos? (get-in info [:structure :total-nodes]))))

    (testing ":keys section"
      (is (contains? (:keys info) :required))
      (is (contains? (:keys info) :optional))
      (is (= #{:name :age} (set (get-in info [:keys :required])))))

    (testing ":types section"
      (is (contains? (:types info) :all))
      (is (contains? (:types info) :leaf))
      (is (contains? (:types info) :counts)))

    (testing ":behavior section"
      (is (contains? (:behavior info) :has-fn?))
      (is (contains? (:behavior info) :custom-fns))
      (is (false? (get-in info [:behavior :has-fn?]))))))
