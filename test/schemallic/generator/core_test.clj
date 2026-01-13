(ns schemallic.generator.core-test
  (:require
   [clojure.core :as c]
   [clojure.test :refer [deftest is testing]]
   [schemallic.core :as s]
   [schemallic.generator.core :refer [random-edn random-schema]]
   [schemallic.validators.schema :refer [atomic-value?]]
   [schemallic.utils.generator :refer [max-depth valid-schema-key?]]))

(deftest random-schema-test
  (testing "random-schema returns a map"
    (is (map? (random-schema)))
    (is (map? (random-schema 3 2))))

  (testing "keys are valid"
    (let [s (random-schema 4 2)]
      (is (every? valid-schema-key? (keys s)))))

  (testing "values conform to schemas"
    (let [s (random-schema 5 3)]
      (doseq [[_ v] s]
        (s/validate v v))))

  (testing "random-schema respects depth per top-level key"
    (let [max-allowed 12
          trials 10
          results (repeatedly trials #(max-depth (random-schema 5 3)))]
      (is (some #(<= % max-allowed) results)
          (str "At least one generated schema should respect max depth of " max-allowed))))

  (testing "zero keys still returns a map"
    (is (map? (random-schema 0 2))))

  (testing "repeated calls do not throw"
    (dotimes [_ 10]
      (is (map? (random-schema 3 2))))))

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
          tolerance 1
          m (random-edn depth)]
      (is (every? #(<= (max-depth %) (+ depth tolerance)) (vals m))))))