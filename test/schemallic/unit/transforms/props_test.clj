(ns schemallic.unit.transforms.props-test
  (:require
   [clojure.set :as set]
   [clojure.test :refer [deftest is testing]]
   [malli.core :as m]
   [schemallic.core :as s]
   [schemallic.transforms.props :refer [extract-all-props merge-type-props resolve-props-source
                                        split-props wrap-props]]
   [schemallic.types.props :refer [native-type-props type-level-props]]))

(deftest type-level-props-test
  (testing "contains expected keys"
    (is (contains? type-level-props :min))
    (is (contains? type-level-props :max))
    (is (contains? type-level-props :gt))
    (is (contains? type-level-props :re))
    (is (contains? type-level-props :pred))
    (is (not (contains? type-level-props :doc)))
    (is (not (contains? type-level-props :description)))))

(deftest native-type-props-test
  (testing "is a subset of type-level-props"
    (is (set/subset? native-type-props type-level-props))
    (is (contains? native-type-props :min))
    (is (contains? native-type-props :max))
    (is (= 2 (count native-type-props)))))

(deftest wrap-props-test
  (testing "returns base unchanged when props is empty"
    (is (= :int (wrap-props :int {})))
    (is (= [:string] (wrap-props [:string] {}))))

  (testing "wraps with :and and :fn for non-native props"
    (let [result (wrap-props :int {:positive true})]
      (is (= :and (first result)))
      (is (= :int (second result)))
      (is (= 3 (count result)))
      (let [fn-vec (nth result 2)]
        (is (= :fn (first fn-vec)))
        (is (map? (second fn-vec)))
        (is (= :positive (:schemallic/prop (second fn-vec))))
        (is (fn? (nth fn-vec 2))))))

  (testing "multiple props produce multiple :fn constraints"
    (let [result (wrap-props :int {:positive true :even true})]
      (is (= 4 (count result)))
      (is (= :and (first result)))
      (is (= :int (second result)))
      (is (every? #(and (= :fn (first %)) (map? (second %)) (fn? (nth % 2)))
                  (drop 2 result)))))

  (testing "produces valid malli schema"
    (is (m/validate (wrap-props :int {:min 1}) 5))
    (is (not (m/validate (wrap-props :int {:positive true}) -1))))

  (testing "includes :schemallic/message in :fn opts"
    (let [result (wrap-props :int {:positive true})
          fn-opts (second (nth result 2))]
      (is (= "must be positive" (:schemallic/message fn-opts)))))

  (testing "includes :schemallic/value in :fn opts"
    (let [result (wrap-props :int {:gt 100})
          fn-opts (second (nth result 2))]
      (is (= 100 (:schemallic/value fn-opts))))))

(deftest split-props-test
  (testing "returns [nil nil] for nil input"
    (is (= [nil nil] (split-props nil))))

  (testing "separates type-level from entry-level props"
    (let [[t-props e-props] (split-props {:min 1 :doc "age" :gt 0 :description "Person's age"})]
      (is (= {:min 1 :gt 0} t-props))
      (is (= {:doc "age" :description "Person's age"} e-props))))

  (testing "returns empty maps for no type-level props"
    (let [[t-props e-props] (split-props {:doc "note"})]
      (is (= {} t-props))
      (is (= {:doc "note"} e-props))))

  (testing "returns empty maps for empty input"
    (let [[t-props e-props] (split-props {})]
      (is (= {} t-props))
      (is (= {} e-props)))))

(deftest merge-type-props-test
  (testing "returns converted unchanged when type-props is empty"
    (is (= :int (merge-type-props :int {})))
    (is (= [:string] (merge-type-props [:string] {}))))

  (testing "merges native props into vector type"
    (let [result (merge-type-props [:int] {:min 1 :max 100})]
      (is (= [:int {:min 1 :max 100}] result))))

  (testing "merges native props into existing prop map"
    (let [result (merge-type-props [:map {:closed true} [:x :int]] {:min 1})]
      (is (= [:map {:closed true :min 1} [:x :int]] result))))

  (testing "wraps non-native props via wrap-props"
    (let [result (merge-type-props :int {:positive true})]
      (is (= :and (first result)))
      (is (= :int (second result)))
      (let [fn-vec (nth result 2)]
        (is (= :fn (first fn-vec)))
        (is (map? (second fn-vec)))
        (is (= :positive (:schemallic/prop (second fn-vec))))
        (is (fn? (nth fn-vec 2))))))

  (testing "combines native merge with non-native wrap"
    (let [result (merge-type-props [:int] {:min 1 :positive true})]
      (is (= :and (first result)))
      (is (= :int (first (second result))))
      (is (= {:min 1} (second (second result))))))

  (testing "non-vector base becomes [base native]"
    (let [result (merge-type-props :int {:min 1})]
      (is (= [:int {:min 1}] result)))))

(deftest resolve-props-source-test
  (testing "returns (meta v) when non-nil"
    (let [v (with-meta 'int {:min 1})]
      (is (= {:min 1} (resolve-props-source v :x {})))))

  (testing "returns nil when value has no metadata and entry-meta is empty"
    (is (nil? (resolve-props-source 'int :x {}))))

  (testing "falls back to entry-meta for plain keyword key"
    (is (= {:min 1 :doc "age"} (resolve-props-source 'int :x {:x {:min 1 :doc "age"}}))))

  (testing "metadata on value takes precedence over entry-meta"
    (let [v (with-meta 'int {:from-value true})]
      (is (= {:from-value true} (resolve-props-source v :x {:x {:from-entry true}})))))

  (testing "falls back to entry-meta[k] when (meta v) returns empty map"
    (let [v (with-meta 'int {})]
      (is (= {:min 1} (resolve-props-source v :x {:x {:min 1}})))))

  (testing "uses :k field for optional-key lookup"
    (let [opt-k (s/optional-key :email)]
      (is (= {:min 1} (resolve-props-source 'string opt-k {:email {:min 1}})))))

  (testing "returns nil when key not found in entry-meta and no metadata"
    (is (nil? (resolve-props-source 'string :missing {:other {:min 1}})))))

(deftest extract-all-props-test
  (testing "returns empty props when no metadata"
    (let [{:keys [type-props entry-props v-to-convert is-nested]}
          (extract-all-props :x 'int {})]
      (is (= nil type-props))
      (is (= nil entry-props))
      (is (= 'int v-to-convert))
      (is (not is-nested))))

  (testing "extracts props from IObj metadata"
    (let [v (with-meta 'int {:min 1 :doc "age"})
          {:keys [type-props entry-props v-to-convert is-nested]}
          (extract-all-props :x v {})]
      (is (= {:min 1} type-props))
      (is (= {:doc "age"} entry-props))
      (is (= 'int v-to-convert))
      (is (false? is-nested))))

  (testing "falls back to entry-meta for non-IObj values"
    (let [{:keys [type-props entry-props v-to-convert]}
          (extract-all-props :x 'int {:x {:min 1 :doc "age"}})]
      (is (= {:min 1} type-props))
      (is (= {:doc "age"} entry-props))
      (is (= 'int v-to-convert))))

  (testing "metadata on value takes precedence over entry-meta"
    (let [v (with-meta 'int {:from-value true})
          {:keys [entry-props]}
          (extract-all-props :x v {:x {:from-entry true}})]
      (is (= {:from-value true} entry-props))))

  (testing "nested map keeps its metadata and is-nested is true"
    (let [v (with-meta {:bio 'string} {:closed true})
          {:keys [v-to-convert is-nested]}
          (extract-all-props :profile v {})]
      (is (= v v-to-convert))
      (is (true? is-nested))))

  (testing "nested set keeps its metadata and is-nested is true"
    (let [v (with-meta #{'keyword} {:description "tags"})
          {:keys [v-to-convert is-nested]}
          (extract-all-props :tags v {})]
      (is (= v v-to-convert))
      (is (true? is-nested))))

  (testing "optional key lookup uses :k from s/optional-key"
    (let [{:keys [type-props]}
          (extract-all-props (s/optional-key :email) 'string
                             {(s/optional-key :email) {:min 1}})]
      (is (= {:min 1} type-props))))

  (testing "strips metadata from non-nested IObj values"
    (let [v (with-meta 'int {:some-prop true})
          {:keys [v-to-convert is-nested]}
          (extract-all-props :x v {})]
      (is (nil? (meta v-to-convert)))
      (is (not is-nested)))))
