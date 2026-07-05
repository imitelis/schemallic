(ns schemallic.unit.generator.core-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [malli.core :as m]
   [schemallic.checks.base :refer [atomic-value?]]
   [schemallic.generator.core :refer [random-data
                                      random-edn
                                      random-schema]]
   [schemallic.unit.generator.aux.core :refer [max-depth valid-sch-key?]]))

(deftest random-schema-test
  (testing "random-schema returns a map"
    (is (map? (random-schema)))
    (is (map? (random-schema 3 2)))
    (is (not (empty? (random-schema 3 2)))))

  (testing "Keys are valid"
    (let [schema (random-schema 4 2)]
      (is (every? valid-sch-key? (keys schema)))))

  (testing "Generated schemas are valid data structures"
    (let [schema (random-schema 5 3)]
      (doseq [[sch-key _value] schema]
        (is (valid-sch-key? sch-key)))))

  (testing "random-schema respects depth per top-level key"
    (let [max-allow 12
          trials 10
          results (repeatedly trials #(max-depth (random-schema 5 3)))]
      (is (some #(<= % max-allow) results)
          (str "At least one generated schema should respect max depth of " max-allow))))

  (testing "random-schema respects number of keys"
    (let [num-keys 5
          schema (random-schema num-keys 3)]
      (is (= num-keys (count (keys schema))))))

  (testing "random-schema handles invalid inputs gracefully"
    (is (= {:error "Both num-keys and depth must be non-negative integers."
            :context {:num-keys -1 :depth 2}}
           (random-schema -1 2)))
    (is (= {:error "Both num-keys and depth must be non-negative integers."
            :context {:num-keys 3 :depth -2}}
           (random-schema 3 -2))))

  (testing "Zero keys still returns a map"
    (is (map? (random-schema 0 2))))

  (testing "Repeated calls do not throw"
    (dotimes [_idx 10]
      (is (map? (random-schema 3 2))))))

(deftest random-edn-test
  (testing "random-edn returns a map with keyword keys"
    (let [edn-map (random-edn 3)]
      (is (map? edn-map))
      (is (every? keyword? (keys edn-map)))
      (is (= 3 (count edn-map)))))

  (testing "random-edn values are EDN-like"
    (let [edn-map (random-edn 2)]
      (is (every? #(or (vector? %) (set? %) (map? %) (atomic-value? %))
                  (vals edn-map)))))

  (testing "random-edn respects depth"
    (let [depth 2
          tolerance 1
          edn-map (random-edn depth)]
      (is (every? #(<= (max-depth %) (+ depth tolerance)) (vals edn-map)))))

  (testing "random-edn respects number of keys"
    (let [num-keys 5
          edn-map (random-edn num-keys 2)]
      (is (= num-keys (count (keys edn-map))))))

  (testing "random-edn handles invalid inputs gracefully"
    (is (= {:error "Both num-keys and depth must be non-negative integers."
            :context {:num-keys -1 :depth 2}}
           (random-edn -1 2)))
    (is (= {:error "Both num-keys and depth must be non-negative integers."
            :context {:num-keys 3 :depth -2}}
           (random-edn 3 -2))))

  (testing "Repeated calls do not throw"
    (dotimes [_idx 10]
      (is (map? (random-edn 3 2))))))

(deftest random-data-test
  (testing "random-data returns a value"
    (is (some? (random-data int?)))
    (is (some? (random-data [:string])))
    (is (m/validate int? (random-data int?))))

  (testing "random-data produces values that conform to the schema"
    (let [schemas [int?
                   string?
                   [:vector int?]
                   [:map [:x int?] [:y string?]]
                   [:set keyword?]]]
      (doseq [schema schemas]
        (let [value (random-data schema)]
          (is (m/validate schema value)
              (str "Value " value " should conform to schema " schema))))))

  (testing "random-data works for nested schemas"
    (let [schema [:map
                  [:id int?]
                  [:data [:vector [:map
                                   [:name string?]
                                   [:age int?]]]]]
          value (random-data schema)]
      (is (m/validate schema value))))

  (testing "random-data works with enum-like schemas"
    (let [schema [:enum :a :b :c]
          value (random-data schema)]
      (is (contains? #{:a :b :c} value))))

  (testing "random-data handles optional keys"
    (let [schema [:map
                  [:req int?]
                  [:opt {:optional true} string?]]
          value (random-data schema)]
      (is (m/validate schema value))))

  (testing "Repeated calls do not throw"
    (dotimes [_idx 10]
      (is (some? (random-data [:vector int?])))))

  (testing "Simple schemas generate simple values"
    (is (int?     (random-data int?)))
    (is (string?  (random-data string?)))
    (is (boolean? (random-data boolean?)))
    (is (float?   (random-data float?)))
    (is (number?  (random-data number?)))
    (is (keyword? (random-data keyword?)))
    (is (symbol?  (random-data symbol?)))
    (is (inst?    (random-data inst?)))
    (is (uuid?    (random-data uuid?)))
    (is (map?     (random-data map?)))
    (is (vector?  (random-data vector?)))
    (is (set?     (random-data set?)))))

