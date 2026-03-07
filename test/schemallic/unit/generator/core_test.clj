(ns schemallic.unit.generator.core-test
  (:require
   [clojure.core :as c]
   [clojure.test :refer [deftest is testing]]
   [malli.core :as m]
   [schemallic.checks.schema :refer [atomic-value?]]
   [schemallic.generator.core :refer [random-data
                                      random-edn
                                      random-schema]]
   [schemallic.unit.generator.aux.core :refer [max-depth valid-schema-key?]]))

(deftest random-schema-test
  (testing "random-schema returns a map"
    (is (map? (random-schema)))
    (is (map? (random-schema 3 2))))

  (testing "Keys are valid"
    (let [s (random-schema 4 2)]
      (is (every? valid-schema-key? (keys s)))))

  (testing "Generated schemas are valid data structures"
    (let [s (random-schema 5 3)]
      (doseq [[k v] s]
        (is (valid-schema-key? k))
        (is (some? v)))))

  (testing "random-schema respects depth per top-level key"
    (let [max-allowed 12
          trials 10
          results (repeatedly trials #(max-depth (random-schema 5 3)))]
      (is (some #(<= % max-allowed) results)
          (str "At least one generated schema should respect max depth of " max-allowed))))

  (testing "Zero keys still returns a map"
    (is (map? (random-schema 0 2))))

  (testing "Repeated calls do not throw"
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
      (is (every? #(<= (max-depth %) (+ depth tolerance)) (vals m)))))

  (testing "Repeated calls do not throw"
    (dotimes [_ 10]
      (is (map? (random-edn 3 2))))))

(deftest random-data-test
  (testing "random-data returns a value"
    (is (some? (random-data int?)))
    (is (some? (random-data [:string]))))

  (testing "random-data produces values that conform to the schema"
    (let [schemas [int?
                   string?
                   [:vector int?]
                   [:map [:x int?] [:y string?]]
                   [:set keyword?]]]
      (doseq [schema schemas]
        (let [v (random-data schema)]
          (is (m/validate schema v)
              (str "Value " v " should conform to schema " schema))))))

  (testing "random-data works for nested schemas"
    (let [schema [:map
                  [:id int?]
                  [:data [:vector [:map
                                   [:name string?]
                                   [:age int?]]]]]
          v (random-data schema)]
      (is (m/validate schema v))))

  (testing "random-data works with enum-like schemas"
    (let [schema [:enum :a :b :c]
          v (random-data schema)]
      (is (contains? #{:a :b :c} v))))

  (testing "random-data handles optional keys"
    (let [schema [:map
                  [:req int?]
                  [:opt {:optional true} string?]]
          v (random-data schema)]
      (is (m/validate schema v))))

  (testing "Repeated calls do not throw"
    (dotimes [_ 10]
      (is (some? (random-data [:vector int?])))))

  (testing "Simple schemas generate simple values"
    (is (int? (random-data int?)))
    (is (string? (random-data string?)))
    (is (boolean? (random-data boolean?)))))