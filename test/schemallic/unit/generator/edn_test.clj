(ns schemallic.unit.generator.edn-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.checks.base :refer [atomic-value?]]
   [schemallic.checks.schema :refer [schema-primitive?]]
   [schemallic.generator.edn :refer [random-edn-map random-edn-value]]
   [schemallic.unit.generator.aux.core :refer [max-depth]]
   [schemallic.unit.generator.aux.edn :refer [random-edn-at-depth]]))

(defn- all-atomic? [v]
  (every? atomic-value?
          (cond (map? v)    (vals v)
                (coll? v)   (seq v)
                :else       [v])))

(deftest random-edn-value-test
  (testing "Returns an atomic value at depth 0"
    (let [value (random-edn-value 0)]
      (is (atomic-value? value)
          (str "Expected atomic, got: " value))))

  (testing "Returns a collection of atomic values at depth 1"
    (let [value (random-edn-value 1)]
      (is (or (vector? value) (set? value) (map? value))
          (str "Expected collection at depth 1, got: " value))
      (is (all-atomic? value)
          (str "Expected only atomic values at depth 1, got: " value))))

  (testing "Returns a vector, set, or map at depth > 1"
    (let [value (random-edn-value 2)]
      (is (or (vector? value) (set? value) (map? value) (atomic-value? value))
          (str "Expected collection or atomic at depth 2, got: " value))))

  (testing "Respect depth in edn generation"
    (let [depth 3]
      (doseq [_idx (range 10)]
        (let [value (random-edn-at-depth depth)]
          (is (<= (max-depth value) (inc depth))
              (str "Max depth exceeded: " (max-depth value) " for value " value)))))))

(deftest random-edn-map-test
  (testing "Generates a map with the correct number of keys"
    (let [num-keys 5
          edn-map (random-edn-map num-keys)]
      (is (= num-keys (count edn-map)))
      (is (every? keyword? (keys edn-map)))
      (is (= (count edn-map) (count (distinct (keys edn-map))))
          "random-edn-map should not generate duplicate keys")))

  (testing "Values are atomic at default depth 0"
    (let [num-keys 3
          edn-map (random-edn-map num-keys)]
      (is (= num-keys (count edn-map)))
      (is (every? atomic-value? (vals edn-map))
          (str "Expected atomic values at depth 0, got: " edn-map))))

  (testing "Values can be collections at depth > 0"
    (let [num-keys 5
          edn-map (random-edn-map num-keys 1)]
      (is (= num-keys (count edn-map)))
      (is (every? #(or (vector? %) (set? %) (map? %)) (vals edn-map))
          (str "Expected all values to be collections at depth 1, got: " edn-map))
      (is (every? #(all-atomic? %) (vals edn-map))
          (str "Expected only atomic-valued collections at depth 1, got: " edn-map))))

  (testing "Handles zero keys gracefully"
    (let [num-keys 0
          edn-map (random-edn-map num-keys)]
      (is (empty? edn-map))
      (is (map? edn-map))
      (is (= {} edn-map) "random-edn-map should return an empty map for zero keys"))))
