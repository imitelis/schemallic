(ns schemallic.unit.operator.intersect-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.operator.intersect :refer [schema-intersect]]))

(deftest schema-intersect-core-test
  (testing "Non-map schemas return the first schema"
    (doseq [[a b expected]
            [[42 100 42]
             [:int :string :int]
             [[:vector :int] [:vector :string] [:vector :int]]]]
      (is (= expected (schema-intersect a b)))))

  (testing "Map schemas keep only common keys"
    (doseq [[a b expected]
            [[[:map [:id :int] [:name :string]]
              [:map [:id :int] [:email :string]]
              [:map [:id :int]]]

             [[:map [:a :int] [:b :string]]
              [:map [:b :string] [:c :boolean]]
              [:map [:b :string]]]

             [[:map [:x :int]]
              [:map [:y :int]]
              [:map]]]]
      (is (= expected (schema-intersect a b))))))

(deftest schema-intersect-nested-test
  (testing "Recursively intersects nested maps"
    (let [schema-a [:map
                    [:user [:map
                            [:id :int]
                            [:name :string]]]
                    [:active :boolean]]

          schema-b [:map
                    [:user [:map
                            [:id :int]
                            [:email :string]]]
                    [:active :boolean]
                    [:extra :string]]

          result (schema-intersect schema-a schema-b)]

      (is (= [:map
              [:user [:map [:id :int]]]
              [:active :boolean]]
             result))))

  (testing "Nested maps with no shared keys"
    (let [schema-a [:map
                    [:config [:map [:timeout :int]]]]

          schema-b [:map
                    [:config [:map [:retries :int]]]]

          result (schema-intersect schema-a schema-b)]

      (is (= [:map
              [:config [:map]]]
             result)))))

(deftest schema-intersect-edge-test
  (testing "Empty maps intersect to empty map"
    (is (= [:map]
           (schema-intersect [:map] [:map]))))

  (testing "Intersection with additional keys"
    (let [schema-a [:map [:a :int] [:b :string]]
          schema-b [:map [:a :int] [:b :string] [:c :keyword]]]
      (is (= [:map [:a :int] [:b :string]]
             (schema-intersect schema-a schema-b)))))

  (testing "Deep recursive structures"
    (let [schema-a [:map
                    [:user [:map
                            [:profile [:map
                                       [:name :string]
                                       [:age :int]]]]]]

          schema-b [:map
                    [:user [:map
                            [:profile [:map
                                       [:name :string]
                                       [:email :string]]]]]]

          result (schema-intersect schema-a schema-b)]

      (is (= [:map
              [:user [:map
                      [:profile [:map
                                 [:name :string]]]]]]
             result)))))
