(ns schemallic.unit.generator.schema-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schema.core :refer [optional-key?]]
   [schemallic.checks.base :refer [atomic-value?]]
   [schemallic.core :as s]
   [schemallic.generator.schema :refer [random-cond-pre random-conditional
                                        random-constrained random-enum
                                        random-eq random-map random-map-of
                                        random-maybe random-re
                                        random-schema-entry random-schema-map
                                        random-schema-value random-vector
                                        random-with-depth]]
   [schemallic.unit.generator.aux.core :refer [max-depth]]
   [schemallic.unit.generator.aux.schema :refer [random-schema-at-depth
                                                 stub-gen]])
  (:import
   [java.util.regex Pattern]
   [schema.core ConditionalSchema CondPre Constrained EnumSchema EqSchema Maybe]))

(deftest random-eq-test
  (testing "generates s/eq schema with atomic value"
    (let [schema (random-eq)]
      (is (instance? EqSchema schema))
      (is (atomic-value? (:v schema))))))

(deftest random-enum-test
  (testing "generates s/enum schema with 2–5 distinct values"
    (let [schema (random-enum)]
      (is (instance? EnumSchema schema))
      (is (set? (:vs schema)))
      (is (<= 2 (count (:vs schema)) 5)))))

(deftest random-enum-homogeneous-test
  (testing "enum values share one randomly chosen type"
    (let [values (:vs (random-enum))]
      (is (= 1 (count (distinct (map type values))))))))

(deftest random-re-test
  (testing "generates a random regex pattern"
    (let [pattern (random-re)]
      (is (instance? Pattern pattern)))))

(deftest random-maybe-test
  (testing "wraps a schema in s/maybe"
    (let [schema (random-maybe 3 stub-gen stub-gen)]
      (is (instance? Maybe schema)))))

(deftest random-conditional-test
  (testing "generates s/conditional schema with predicates"
    (let [schema (random-conditional 3 stub-gen stub-gen)]
      (is (instance? ConditionalSchema schema))))

  (testing "else branch uses s/Any when present"
    (let [schemas (repeatedly 50 #(random-conditional 3 stub-gen stub-gen))
          pairs (map #(.preds-and-schemas ^ConditionalSchema %) schemas)
          with-else (filter #(try (true? ((first (last %)) nil))
                                  (catch Exception _ false))
                            pairs)]
      (is (seq with-else)
          "Some generated conditionals should have an else branch")
      (is (every? #(= s/Any (second (last %))) with-else)
          "All else branches should use s/Any"))))

(deftest random-cond-pre-test
  (testing "generates s/cond-pre with multiple schemas"
    (let [schema (random-cond-pre 3 stub-gen stub-gen)]
      (is (instance? CondPre schema)))))

(deftest random-constrained-test
  (testing "generates s/constrained schema with optional name"
    (let [schema (random-constrained 3 stub-gen stub-gen)]
      (is (instance? Constrained schema)))))

(deftest random-constrained-depth-test
  (testing "passes decremented depth to the value generator"
    (let [called (atom nil)
          val-gen (fn [depth _sch]
                    (reset! called depth)
                    :inner)]
      (random-constrained 4 stub-gen val-gen)
      (is (= 3 @called)))))

(deftest random-vector-test
  (testing "generates a vector schema with one element type"
    (let [schema (random-vector 3 stub-gen stub-gen)]
      (is (vector? schema))
      (is (= 1 (count schema))))))

(deftest random-map-of-test
  (testing "generates map-of schema with primitive keys and random values"
    (let [schema (random-map-of 3 stub-gen stub-gen)]
      (is (map? schema))
      (is (= 1 (count schema))))))

(deftest random-map-test
  (testing "generates a random map or s/Str at depth 0"
    (let [s1 (random-map 2 stub-gen)
          s2 (random-map 0 stub-gen)]
      (is (or (= s1 :stub) (= s1 s/Str)))
      (is (= s2 s/Str))))

  (testing "calls rand-sch with a key count and decremented depth"
    (let [called (atom nil)
          spy    (fn [num-keys depth]
                   (reset! called [num-keys depth])
                   :spy-result)]
      (is (= :spy-result (random-map 3 spy)))
      (is (= 2 (second @called)) "depth should be decremented")
      (is (and (integer? (first @called)) (pos? (first @called)))
          "key count should be a positive integer"))))

(deftest random-with-depth-test
  (testing "calls recursive generator when depth > 1"
    (let [called (atom false)
          stub-recur (fn [_depth _param-1 _param-2]
                       (reset! called true)
                       :recursive-result)
          result (random-with-depth 3 stub-recur stub-gen stub-gen)]
      (is @called "Recursive generator was not called")
      (is (= result :recursive-result))))

  (testing "falls back to random-eq when depth <= 1"
    (with-redefs [random-eq (fn [] :eq-result)]
      (let [stub-recur (fn [& _args] :recursive-result)
            result (random-with-depth 1 stub-recur stub-gen stub-gen)]
        (is (= result :eq-result))))))

(deftest random-schema-value-test
  (testing "respect depth in schema generation"
    (let [depth 3]
      (doseq [_idx (range 10)]
        (let [value (with-redefs [rand-nth first]
                      (random-schema-value depth (fn [_ _] s/Str)))
              helper-value (with-redefs [rand-nth second]
                             (random-schema-at-depth depth nil))]
          (is (some? value))
          (is (<= (max-depth value) (inc depth)))
          (is (<= (max-depth helper-value) (inc depth))
              (str "Max depth exceeded: " (max-depth helper-value)
                   " for value " helper-value)))))))

(deftest random-schema-value-branches-test
  (testing "returns a leaf schema at non-positive depth"
    (with-redefs [rand-nth (fn [coll] (first coll))]
      (is (= s/Str (random-schema-value 0 stub-gen)))))

  (testing "uses the schema generator for composite branches"
    (let [called (atom nil)]
      (with-redefs [rand-nth (fn [coll] (last coll))]
        (let [result (random-schema-value 3
                                          (fn [num-keys depth]
                                            (reset! called [num-keys depth])
                                            :stub))]
          (is (= :stub result))
          (is (= 2 (second @called))))))))

(deftest random-schema-entry-test
  (testing "random-schema-entry generates a valid schema entry"
    (let [key-name :test-key
          depth 2
          num-keys 3
          rand-sch-fn (fn [num-keys depth] {:num-keys num-keys :depth depth})
          [sch-key sch-value] (random-schema-entry key-name depth num-keys rand-sch-fn)]
      (is (or (= sch-key key-name)
              (= sch-key (s/optional-key key-name))))
      (is (<= 1 (:num-keys sch-value) num-keys))
      (is (= (dec depth) (:depth sch-value)))))

  (testing "random-schema-entry generates atomic values when depth <= 0"
    (let [key-name :test-key
          depth 0
          num-keys 3
          rand-sch-fn (fn [_num-keys _depth] :should-not-be-called)
          [sch-key sch-value] (random-schema-entry key-name depth num-keys rand-sch-fn)]
      (is (or (= sch-key key-name)
              (= sch-key (s/optional-key key-name))))
      (is (not= :should-not-be-called sch-value)))))

(deftest random-schema-map-test
  (testing "random-schema-map generates a map with the correct number of keys"
    (let [num-keys 5
          depth 3
          rand-sch-fn (fn [num-keys depth] {:num-keys num-keys :depth depth})
          schema-map (random-schema-map num-keys depth rand-sch-fn)]
      (is (= num-keys (count schema-map)))
      (is (every? #(or (keyword? %) (optional-key? %)) (keys schema-map)))))

  (testing "random-schema-map handles depth <= 0"
    (let [num-keys 3
          depth 0
          rand-sch-fn (fn [_num-keys _depth] nil)
          schema-map (random-schema-map num-keys depth rand-sch-fn)]
      (is (= num-keys (count schema-map)))
      (is (every? #(or (keyword? %) (optional-key? %)) (keys schema-map))))))
