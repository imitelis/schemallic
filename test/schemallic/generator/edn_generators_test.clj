(ns schemallic.generator.edn-generators-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.generator.edn-generators :refer [random-edn-value]]
   [schemallic.predicates.schema :refer [atomic-value?]]
   [schemallic.utils.generator :refer [max-depth random-edn-at-depth]]))

(deftest random-edn-value-test
  (testing "random-edn-value"
    (testing "Returns an atomic value at depth 0"
      (is (atomic-value? (random-edn-value 0))))

    (testing "Returns a vector, set, or map at depth > 0"
      (let [v (random-edn-value 2)]
        (is (or (vector? v)
                (set? v)
                (map? v)
                (atomic-value? v)))))

    (testing "Respect depth in edn generation"
      (let [depth 3]
        (doseq [_ (range 10)]
          (let [val (random-edn-at-depth depth)]
            (is (<= (max-depth val) (inc depth))
                (str "Max depth exceeded: " (max-depth val) " for value " val))))))))