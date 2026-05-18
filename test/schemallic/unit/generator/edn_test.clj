(ns schemallic.unit.generator.edn-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.checks.base :refer [atomic-value?]]
   [schemallic.checks.schema :refer [schema-primitive?]]
   [schemallic.generator.edn :refer [random-edn-map random-edn-value]]
   [schemallic.unit.generator.aux.core :refer [max-depth]]
   [schemallic.unit.generator.aux.edn :refer [random-edn-at-depth]]))

;; FIX: double check if atomic-value? is actually needed
;; also see what the random-edns look like
(deftest random-edn-value-test
  (testing "Returns a valid EDN value at depth 0"
    (let [value (random-edn-value 0)]
      (is (or (atomic-value? value)
              (class? value)
              (and (set? value) (every? #(or (atomic-value? %)
                                             (schema-primitive? %)) value))
              (and (vector? value) (every? atomic-value? value))
              (and (map? value) (every? atomic-value? (vals value))))
          (str "Expected atomic or simple collection, got: " value))))

  (testing "Returns a vector, set, or map at depth > 0"
    (let [value (random-edn-value 2)]
      (is (or (vector? value)
              (set? value)
              (map? value)
              (atomic-value? value)))))

  (testing "Respect depth in edn generation"
    (let [depth 3]
      (doseq [_i (range 10)]
        (let [value (random-edn-at-depth depth)]
          (is (<= (max-depth val) (inc depth))
              (str "Max depth exceeded: " (max-depth value) " for value " value)))))))

(deftest random-edn-map-test
  (testing "Generates a map with the correct number of keys"
    (let [num-keys 5
          edn-map (random-edn-map num-keys)]
      (is (= num-keys (count edn-map)))
      (is (every? keyword? (keys edn-map)))
      (is (= (count edn-map) (count (distinct (keys edn-map))))
          "random-edn-map should not generate duplicate keys")))

  (testing "Values are valid EDN values"
    (let [num-keys 3
          edn-map (random-edn-map num-keys)]
      (is (= num-keys (count edn-map)))
      (is (every? #(or (atomic-value? %)
                       (vector? %)
                       (map? %)
                       (set? %)
                       (nil? %))
                  (vals edn-map)))))

  (testing "Handles zero keys gracefully"
    (let [num-keys 0
          edn-map (random-edn-map num-keys)]
      (is (empty? edn-map))
      (is (map? edn-map))
      (is (= {} edn-map) "random-edn-map should return an empty map for zero keys"))))
