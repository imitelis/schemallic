(ns schemallic.generator.edn-generators-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.generator.edn-generators :refer [random-edn random-edn-value]]
   [schemallic.predicates.schema :refer [atomic-value?]]))

(deftest random-edn-value-test
  (testing "random-edn-value returns an atomic value at depth 0"
    (is (atomic-value? (random-edn-value 0))))

  (testing "random-edn-value returns a vector, set, or map at depth > 0"
    (let [v (random-edn-value 2)]
      (is (or (vector? v)
              (set? v)
              (map? v)
              (atomic-value? v)))))

  (testing "nested structures do not exceed depth"
    (let [depth 3
          val (random-edn-value depth)]
      (letfn [(max-depth [x]
                (cond
                  (or (vector? x) (set? x))
                  (if (empty? x) 1 (inc (apply max (map max-depth x))))

                  (map? x)
                  (if (empty? x) 1 (inc (apply max (map max-depth (vals x)))))

                  :else 1))]
        (is (<= (max-depth val) (inc depth)))))))

(deftest random-edn-test
  (testing "random-edn returns a map with keyword keys"
    (let [m (random-edn 3)]
      (is (map? m))
      (is (every? keyword? (keys m)))))

  (testing "random-edn values are EDN-like"
    (let [m (random-edn 2)]
      (is (every? #(or (vector? %) (set? %) (map? %) (atomic-value? %))
                  (vals m)))))

  (testing "random-edn respects depth"
    (let [depth 2
          m (random-edn depth)]
      (letfn [(max-depth [x]
                (cond
                  (or (vector? x) (set? x))
                  (if (empty? x) 0 (inc (apply max (map max-depth x))))

                  (map? x)
                  (if (empty? x) 0 (inc (apply max (map max-depth (vals x)))))

                  :else 0))]
        (is (every? #(<= (max-depth %) depth) (vals m)))))))