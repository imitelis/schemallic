(ns schemallic.unit.generator.key-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.core :as s]
   [schemallic.generator.key :refer [maybe-optional-key
                                     random-key]]))

(deftest random-key-test
  (testing "Returns a keyword"
    (let [map-key (random-key)]
      (is (keyword? map-key) "random-key should return a keyword")
      (let [name-str (name map-key)]
        (is (<= 1 (count name-str) 7))
        (is (re-matches #"[a-zA-Z].*" name-str))
        (is (re-matches #"[a-zA-Z][a-zA-Z0-9_-]*" name-str))
        (is (not (nil? map-key)) "random-key should never return nil")
        (is (not (empty? name-str)) "random-key should never return an empty name")
        (is (not (re-matches #".*\s.*" name-str)) "random-key should not contain spaces")))))

(deftest maybe-optional-key-test
  (testing "Returns either the original key"
    (let [map-key :test
          result (maybe-optional-key map-key)]
      (is (or (= result map-key) (= result (s/optional-key map-key)))
          "maybe-optional-key should return the key itself or an optional-key")))

  (testing "Works with optional-key input"
    (let [map-key (s/optional-key :opt)
          result (maybe-optional-key map-key)]
      (is (or (= result map-key) (= result (s/optional-key map-key)))
          "maybe-optional-key should handle optional-key values")))

  (testing "Handles nil input gracefully"
    (let [result (maybe-optional-key nil)]
      (is (nil? result) "maybe-optional-key should return nil for nil input"))))
