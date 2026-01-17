(ns schemallic.generator.key-generators-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.core :as s]
   [schemallic.generator.key-generators :refer [maybe-optional-key
                                                random-key]]))

(deftest random-key-test
  (testing "Returns a keyword"
    (let [k (random-key)]
      (is (keyword? k) "random-key should return a keyword")
      (let [name-str (name k)]
        (is (<= 1 (count name-str) 7))
        (is (re-matches #"[a-zA-Z].*" name-str))
        (is (re-matches #"[a-zA-Z][a-zA-Z0-9_-]*" name-str))))))

(deftest maybe-optional-key-test
  (testing "Returns either the original key"
    (let [k :test
          result (maybe-optional-key k)]
      (is (or (= result k) (= result (s/optional-key k)))
          "maybe-optional-key should return the key itself or an optional-key")))

  (testing "Works with optional-key input"
    (let [k (s/optional-key :opt)
          result (maybe-optional-key k)]
      (is (or (= result k) (= result (s/optional-key k)))
          "maybe-optional-key should handle optional-key values"))))