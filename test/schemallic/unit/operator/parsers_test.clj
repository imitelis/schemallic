(ns schemallic.unit.operator.parsers-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [malli.core :as m]
   [schemallic.operator.parsers :refer [entry-by-key extend-map-schema
                                        optional-entry? parse-map-entries
                                        patch-map-entry patch-schema]]))

(deftest parse-map-entries-test
  (testing "simple map with only required keys"
    (let [{:keys [props entries required optional]}
          (parse-map-entries [:map [:a :int] [:b :string]])]
      (is (nil? props))
      (is (= 2 (count entries)))
      (is (= #{:a :b} (set (keys required))))
      (is (= {} optional))))

  (testing "map with props and required keys"
    (let [{:keys [props entries required optional]}
          (parse-map-entries [:map {:closed true} [:a :int] [:b :string]])]
      (is (= {:closed true} props))
      (is (= 2 (count entries)))
      (is (= #{:a :b} (set (keys required))))
      (is (= {} optional))))

  (testing "map with optional keys"
    (let [{:keys [props entries required optional]}
          (parse-map-entries [:map {:closed true}
                              [:a :int]
                              [:b {:optional true} :string]
                              [:c {:optional true} :boolean]])]
      (is (= {:closed true} props))
      (is (= 3 (count entries)))
      (is (= #{:a} (set (keys required))))
      (is (= #{:b :c} (set (keys optional))))))

  (testing "map with mixed required and optional"
    (let [{:keys [props entries required optional]}
          (parse-map-entries [:map [:x :int]
                              [:y {:optional true} :string]
                              [:z :boolean]])]
      (is (nil? props))
      (is (= 3 (count entries)))
      (is (= #{:x :z} (set (keys required))))
      (is (= #{:y} (set (keys optional))))))

  (testing "empty map (props only)"
    (let [{:keys [props entries required optional]}
          (parse-map-entries [:map {:closed true}])]
      (is (= {:closed true} props))
      (is (= [] entries))
      (is (= {} required))
      (is (= {} optional))))

  (testing "empty map (no props)"
    (let [{:keys [props entries required optional]}
          (parse-map-entries [:map])]
      (is (nil? props))
      (is (= [] entries))
      (is (= {} required))
      (is (= {} optional)))))

(deftest parse-map-entries-nested-entries-test
  (testing "nested map entries preserved in :entries"
    (let [{:keys [entries]}
          (parse-map-entries [:map [:user [:map [:id :int]]] [:name :string]])]
      (is (= 2 (count entries)))
      (is (= [:user [:map [:id :int]]] (first entries)))
      (is (= [:name :string] (second entries))))))

(deftest parse-map-entries-optional-metadata-test
  (testing "entries retain optional metadata in vector form"
    (let [{:keys [entries]}
          (parse-map-entries [:map [:a :int] [:b {:optional true} :string]])]
      (is (= [:b {:optional true} :string] (second entries))))))

(deftest optional-entry?-test
  (testing "only entries with {:optional true} metadata are optional"
    (doseq [[entry expected] [[[:a {:optional true} :int] true]
                              [[:a {:optional false} :int] false]
                              [[:a {:closed true} :int] false]
                              [[:a :int] false]
                              [nil false]]]
      (is (= expected (optional-entry? entry))))))

(deftest parse-map-entries-optionality-test
  (testing "three-element entries need explicit true optionality"
    (let [{:keys [required optional]}
          (parse-map-entries [:map [:a {:description "age"} :int]
                              [:b {:optional true} :string]])]
      (is (= #{:a} (set (keys required))))
      (is (= #{:b} (set (keys optional)))))))

(deftest entry-by-key-test
  (testing "indexes entries by their key"
    (let [entries [[:a :int] [:b :string] [:c :boolean]]
          result  (entry-by-key entries)]
      (is (= #{:a :b :c} (set (keys result))))
      (is (= [:a :int] (:a result)))
      (is (= [:b :string] (:b result)))
      (is (= [:c :boolean] (:c result)))))

  (testing "preserves optional metadata in entries"
    (let [entries [[:a :int] [:b {:optional true} :string]]
          result  (entry-by-key entries)]
      (is (= [:b {:optional true} :string] (:b result)))))

  (testing "handles nested map entries"
    (let [entries [[:user [:map [:id :int]]] [:name :string]]
          result  (entry-by-key entries)]
      (is (= [:user [:map [:id :int]]] (:user result)))
      (is (= [:name :string] (:name result)))))

  (testing "returns empty map for empty input"
    (is (= {} (entry-by-key []))))

  (testing "last entry wins on duplicate keys"
    (let [entries [[:a :int] [:a :string]]
          result  (entry-by-key entries)]
      (is (= [:a :string] (:a result))))))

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
