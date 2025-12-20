(ns schemallic.generator.key-generators-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.core :as s]
   [schemallic.generator.key-generators :refer [maybe-optional-key random-key]]))

(deftest random-key-test
  (testing "random-key function"
    (testing "Returns a keyword"
      (let [k (random-key)]
        (is (keyword? k) "random-key should return a keyword")))

    (testing "Keyword matches expected 'kNNN' format"
      (let [k (random-key)]
        (is (re-matches #"k\d{3}" (name k))
            "random-key should match pattern kNNN")))))

(deftest maybe-optional-key-test
  (testing "maybe-optional-key function"
    (testing "Returns either the original key"
      (let [k :test
            result (maybe-optional-key k)]
        (is (or (= result k) (= result (s/optional-key k)))
            "maybe-optional-key should return the key itself or an optional-key")))

    (testing "Works with optional-key input"
      (let [k (s/optional-key :opt)
            result (maybe-optional-key k)]
        (is (or (= result k) (= result (s/optional-key k)))
            "maybe-optional-key should handle optional-key values")))))