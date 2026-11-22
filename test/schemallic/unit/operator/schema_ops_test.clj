(ns schemallic.unit.operator.schema-ops-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [malli.core :as m]
   [schemallic.operator.schema-ops :refer [extend-map-schema
                                          patch-map-entry
                                          patch-schema]]))

(deftest extend-map-schema-test
  (testing "adds new keys without overwriting"
    (is (= [:map [:a :int] [:b :string]]
           (m/form (extend-map-schema [:map [:a :int]] [:map [:b :string]]))))
    (is (= [:map [:a :int]]
           (m/form (extend-map-schema [:map [:a :int]] [:map [:a :string]])))))

  (testing "recurses into nested maps"
    (let [result (m/form (extend-map-schema [:map [:user [:map [:id :int]]]]
                                            [:map [:user [:map [:email :string]]]]))
          nested (second (first (filter #(= (first %) :user) (rest result))))]
      (is (some #(= % [:id :int]) (rest nested)))
      (is (some #(= % [:email :string]) (rest nested))))))

(deftest extend-map-schema-edge-test
  (testing "non-map schemas return m1"
    (is (= :int (extend-map-schema :int [:map [:a :string]])))
    (is (= [:map [:a :int]]
           (m/form (extend-map-schema [:map [:a :int]] :string)))))

  (testing "preserves map props and optional entries"
    (let [result (m/form (extend-map-schema [:map {:closed true} [:a {:optional true} :int]]
                                            [:map [:b :string]]))]
      (is (= {:closed true} (second result)))
      (is (some #(= % [:a {:optional true} :int]) (drop 2 result)))
      (is (some #(= % [:b :string]) (drop 2 result))))))

(deftest patch-map-entry-test
  (testing "patches the entry schema"
    (is (= [:a :string]
           (patch-map-entry [:a :int] [:a :string]))))

  (testing "preserves non-optional entry props"
    (is (= [:a {:closed true} :string]
           (patch-map-entry [:a {:closed true} :int] [:a :string])))))

(deftest patch-map-entry-edge-test
  (testing "drops :optional from m1 props"
    (is (= [:a :string]
           (patch-map-entry [:a {:optional true} :int] [:a :string]))))

  (testing "bare entries stay bare"
    (is (= [:b :boolean]
           (patch-map-entry [:b :string] [:b :boolean])))))

(deftest patch-schema-test
  (testing "patches map keys"
    (is (= [:map [:a :string] [:b :boolean]]
           (m/form (patch-schema [:map [:a :int]]
                                 [:map [:a :string] [:b :boolean]])))))

  (testing "recurses into nested maps"
    (let [result (m/form (patch-schema [:map [:nested [:map [:x :int]]]]
                                       [:map [:nested [:map [:x :keyword]]]]))
          nested (second (first (filter #(= (first %) :nested) (rest result))))]
      (is (some #(= % [:x :keyword]) (rest nested))))))

(deftest patch-schema-edge-test
  (testing "map-of adopts m2 key and patched value"
    (is (= [:map-of :keyword :boolean]
           (m/form (patch-schema [:map-of :int :string]
                                 [:map-of :keyword :boolean])))))

  (testing "non-map schemas let m2 win"
    (is (= [:= 2]
           (m/form (patch-schema [:= 1] [:= 2]))))))
