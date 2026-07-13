(ns schemallic.unit.operator.parsers-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.operator.parsers :refer [parse-map-entries]]))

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
      (is (= {} optional))))

  (testing "nested map entries preserved in :entries"
    (let [{:keys [entries]}
          (parse-map-entries [:map [:user [:map [:id :int]]] [:name :string]])]
      (is (= 2 (count entries)))
      (is (= [:user [:map [:id :int]]] (first entries)))
      (is (= [:name :string] (second entries)))))

  (testing "entries retain optional metadata in vector form"
    (let [{:keys [entries]}
          (parse-map-entries [:map [:a :int] [:b {:optional true} :string]])]
      (is (= [:b {:optional true} :string] (second entries))))))
