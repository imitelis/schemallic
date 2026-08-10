(ns schemallic.unit.generator.key-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.core :as s]
   [schemallic.generator.key :refer [distinct-random-keys
                                     maybe-optional-key
                                     random-key]])
  (:import
   [java.util Random]))

(deftest random-key-test
  (testing "returns a keyword"
    (let [map-key (random-key (Random. 42))]
      (is (keyword? map-key) "random-key should return a keyword")
      (let [name-str (name map-key)]
        (is (<= 1 (count name-str) 7))
        (is (re-matches #"[a-zA-Z].*" name-str))
        (is (re-matches #"[a-zA-Z][a-zA-Z0-9_-]*" name-str))
        (is (not (nil? map-key)) "random-key should never return nil")
        (is (not (empty? name-str)) "random-key should never return an empty name")
        (is (not (re-matches #".*\s.*" name-str)) "random-key should not contain spaces")))))

(deftest distinct-random-keys-test
  (testing "returns n distinct keywords"
    (doseq [n [0 1 5 10]]
      (let [map-keys (distinct-random-keys n (Random. 42))]
        (is (= n (count map-keys)) (str "expected " n " keys, got " (count map-keys)))
        (is (every? keyword? map-keys))
        (is (= n (count (set map-keys))) (str "keys should be unique: " map-keys)))))

  (testing "scales to batches large enough to collide"
    (let [map-keys (distinct-random-keys 50 (Random. 42))]
      (is (= 50 (count map-keys)))
      (is (= 50 (count (set map-keys))))))

  (testing "deterministic for a given seed"
    (is (= (distinct-random-keys 3 (Random. 42))
           (distinct-random-keys 3 (Random. 42)))
        "same seed should produce the same keys")
    (is (= [:eygtr :haiszf :d3c0ya] (distinct-random-keys 3 (Random. 42)))
        "seed 42 should produce the canonical keys")))

(deftest maybe-optional-key-test
  (testing "returns either the original key"
    (let [map-key :test
          result (maybe-optional-key map-key (Random. 42))]
      (is (or (= result map-key) (= result (s/optional-key map-key)))
          "maybe-optional-key should return the key itself or an optional-key")))

  (testing "works with optional-key input"
    (let [map-key (s/optional-key :opt)
          result (maybe-optional-key map-key (Random. 42))]
      (is (or (= result map-key) (= result (s/optional-key map-key)))
          "maybe-optional-key should handle optional-key values")))

  (testing "handles nil input gracefully"
    (let [result (maybe-optional-key nil (Random. 42))]
      (is (nil? result) "maybe-optional-key should return nil for nil input")))

  (testing "deterministic for a given seed"
    (is (= (maybe-optional-key :a (Random. 2))
           (maybe-optional-key :a (Random. 2)))
        "same seed should produce the same optionality")))
