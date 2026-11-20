(ns schemallic.unit.operator.parsers-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.operator.parsers :refer [entry-by-key optional-entry? parse-map-entries]]))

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
