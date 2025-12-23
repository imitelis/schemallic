(ns schemallic.generator.edn-generators-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.generator.edn-generators :refer [random-edn-value]]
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
        (is (<= (max-depth val) (+ 1 depth)))))))