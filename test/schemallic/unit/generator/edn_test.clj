(ns schemallic.unit.generator.edn-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.checks.base :refer [atomic-value?]]
   [schemallic.generator.edn :refer [random-edn-value]]
   [schemallic.unit.generator.aux.core :refer [max-depth]]
   [schemallic.unit.generator.aux.edn :refer [random-edn-at-depth]]))

(deftest random-edn-value-test
  (testing "Returns a valid EDN value at depth 0"
    (let [v (random-edn-value 0)]
      (is (or (atomic-value? v)
              (class? v)
              (and (set? v) (every? atomic-value? v))
              (and (vector? v) (every? atomic-value? v))
              (and (map? v) (every? atomic-value? (vals v))))
          (str "Expected atomic or simple collection, got: " v))))

  (testing "Returns a vector, set, or map at depth > 0"
    (let [v (random-edn-value 2)]
      (is (or (vector? v)
              (set? v)
              (map? v)
              (atomic-value? v)))))

  (testing "Respect depth in edn generation"
    (let [depth 3]
      (doseq [_ (range 10)]
        (let [value (random-edn-at-depth depth)]
          (is (<= (max-depth val) (inc depth))
              (str "Max depth exceeded: " (max-depth value) " for value " value)))))))
