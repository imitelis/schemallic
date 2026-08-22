(ns schemallic.unit.generator.depth-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.generator.depth :refer [depth->random-value key->depth
                                       random-depth-map]]))

(deftest key->depth-test
  (testing "assigns max depth to the forced key"
    (let [forced-key :forced
          depth 3
          map-key :forced]
      (is (vector? (key->depth forced-key depth map-key)))
      (is (= [map-key depth] (key->depth forced-key depth map-key)))))

  (testing "assigns random depth to other keys"
    (let [forced-key :forced
          depth 3
          map-key :other
          [edn-key assign-depth] (key->depth forced-key depth map-key)]
      (is (= edn-key map-key))
      (is (<= assign-depth depth)))))

(deftest depth->random-value-test
  (testing "generates a random value at depth 0 (nil is valid)"
    (let [rand-edn (fn [_num-keys _depth] :should-not-be-called)
          num-keys 3
          max-depth 2
          key-depth [:key 0]
          [map-key value] (depth->random-value rand-edn num-keys max-depth key-depth)]
      (is (= map-key :key))
      (is (not= :should-not-be-called value) "rand-edn should not be called at depth 0")))

  (testing "generates value via rand-edn or random-edn-value at depth > 0"
    (let [rand-edn-stub (constantly ::from-rand-edn)
          num-keys 3
          max-depth 3
          results (repeatedly 100
                              #(depth->random-value rand-edn-stub num-keys max-depth [:key 2]))
          values (map second results)]
      (is (every? #(and (vector? %) (= 2 (count %)) (= :key (first %))) results)
          "always returns a [map-key value] pair")
      (is (some #{::from-rand-edn} values)
          "rand-edn branch gets exercised")
      (is (some #(not= % ::from-rand-edn) values)
          "random-edn-value branch gets exercised")))

  (testing "forces the max-depth key to recurse via rand-edn"
    (let [rand-edn-stub (fn [num-keys depth] {:num-keys num-keys :depth depth})
          num-keys 3
          max-depth 2
          key-depth [:key 2]]
      (dotimes [_ 20]
        (let [[map-key value] (depth->random-value rand-edn-stub num-keys max-depth key-depth)]
          (is (= :key map-key))
          (is (= {:num-keys 3 :depth 1} value)
              "Max-depth key should always recurse through rand-edn"))))))

(deftest random-depth-map-test
  (testing "generates a map with a valid number of keys"
    (let [num-keys 5
          depth 3
          rand-edn (fn [num-keys depth] (if (>= depth 0) {:num-keys num-keys :depth depth} {:atomic "value"}))
          depth-map (random-depth-map num-keys depth rand-edn)]
      (is (<= num-keys (count depth-map)) "The map should have a valid number of keys (<= num-keys)")
      (is (every? keyword? (keys depth-map)) "All keys should be keywords")
      (is (some map? (vals depth-map)) "At least one value should be a map")))

  (testing "handles depth = 0"
    (let [num-keys 3
          depth 0
          rand-edn (fn [_num-keys _depth] {:atomic "value"})
          depth-map (random-depth-map num-keys depth rand-edn)]
      (is (= num-keys (count depth-map)) "The map should have the correct number of keys")
      (is (every? keyword? (keys depth-map)) "All keys should be keywords")
      (is (every? #(contains? depth-map %) (keys depth-map)) "All keys should have associated values"))))
