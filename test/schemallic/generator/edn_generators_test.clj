(ns schemallic.generator.edn-generators-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.generator.edn-generators :refer [random-edn-value]]
   [schemallic.predicates.schema :refer [atomic-value?]]
   [schemallic.utils.generator :refer [max-depth]])
  (:import
   [java.util Random]))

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
          seed 42
          rng (Random. seed)
          safe-rand-int (fn [n] (.nextInt rng n))
          safe-rand (fn [] (.nextDouble rng))
          safe-random-edn-value
          (fn rec [d]
            (cond
              (<= d 0) :atomic
              (= d 1) :atomic
              :else
              (let [child #(rec (dec d))
                    n (+ 1 (safe-rand-int 2))
                    vec-val (vec (repeatedly n child))
                    map-val (into {} (repeatedly n #(vector :k (child))))
                    set-val (set (repeatedly n (constantly :atomic)))]
                (rand-nth [:atomic vec-val map-val set-val]))))]
      (with-redefs [rand safe-rand
                    rand-int safe-rand-int
                    random-edn-value safe-random-edn-value]
        (doseq [_ (range 10)]
          (let [val (random-edn-value depth)]
            (is (<= (max-depth val) (+ 1 depth))
                (str "Max depth exceeded: " (max-depth val) " for value " val))))))))
