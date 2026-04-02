(ns schemallic.unit.operator.core-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [malli.util :as mu]
   [schemallic.converter.core :refer [schema->malli]]
   [schemallic.operator.core :refer [malli-extend malli-info malli-intersect malli-merge]]
   [schemallic.operator.info :refer [schema-info]]
   [schemallic.operator.intersect :refer [schema-intersect]]))

(deftest malli-info-test
  (testing "Delegates to schema-info"
    (is (= :handled
           (with-redefs [schema-info (fn [_] :handled)]
             (malli-info :schema))))))

(deftest malli-extend-test
  (testing "Converts schema and merges with Malli util"
    (is (= :merged
           (with-redefs [schema->malli (fn [_] :converted)
                         mu/merge (fn [a b] (when (= a :a)
                                              (when (= b :converted)
                                                :merged)))]
             (malli-extend :a :b)))))

  (testing "Passes correct arguments to dependencies"
    (let [calls (atom {})]
      (with-redefs [schema->malli (fn [b]
                                    (swap! calls assoc :converted b)
                                    :converted)
                    mu/merge (fn [a b]
                               (swap! calls assoc :merged [a b])
                               :result)]
        (malli-extend :schema-a :schema-b)
        (is (= :schema-b (:converted @calls)))
        (is (= [:schema-a :converted] (:merged @calls)))))))

(deftest malli-merge-test
  (testing "Delegates directly to malli.util/merge"
    (is (= :handled
           (with-redefs [mu/merge (fn [& _] :handled)]
             (malli-merge :a :b)))))

  (testing "Passes schemas unchanged"
    (let [called (atom nil)]
      (with-redefs [mu/merge (fn [a b]
                               (reset! called [a b])
                               :ok)]
        (malli-merge :x :y)
        (is (= [:x :y] @called))))))

(deftest malli-intersect-test
  (testing "Delegates to schema-intersect"
    (is (= :handled
           (with-redefs [schema-intersect (fn [& _] :handled)]
             (malli-intersect :a :b)))))

  (testing "Passes schemas correctly"
    (let [called (atom nil)]
      (with-redefs [schema-intersect (fn [a b]
                                       (reset! called [a b])
                                       :ok)]
        (malli-intersect :schema-a :schema-b)
        (is (= [:schema-a :schema-b] @called))))))
