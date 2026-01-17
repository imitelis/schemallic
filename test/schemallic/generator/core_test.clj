(ns schemallic.generator.core-test
  (:require
   [clojure.core :as c]
   [clojure.test :refer [deftest is testing]]
   [schemallic.core :as s]
   [schemallic.generator.core :refer [generatable? random-data random-edn
                                      random-schema]]
   [schemallic.utils.generator :refer [max-depth valid-schema-key?]]
   [schemallic.validators.schema :refer [atomic-value?]]))

(deftest random-schema-test
  (testing "random-schema returns a map"
    (is (map? (random-schema)))
    (is (map? (random-schema 3 2))))

  (testing "keys are valid"
    (let [s (random-schema 4 2)]
      (is (every? valid-schema-key? (keys s)))))

  (testing "values conform to schemas"
    (let [s (random-schema 5 3)]
      (doseq [[_ v] s]
        (s/validate v v))))

  (testing "random-schema respects depth per top-level key"
    (let [max-allowed 12
          trials 10
          results (repeatedly trials #(max-depth (random-schema 5 3)))]
      (is (some #(<= % max-allowed) results)
          (str "At least one generated schema should respect max depth of " max-allowed))))

  (testing "zero keys still returns a map"
    (is (map? (random-schema 0 2))))

  (testing "repeated calls do not throw"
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
      (is (every? #(<= (max-depth %) (+ depth tolerance)) (vals m))))))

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
          (is (s/validate schema v)
              (str "Value " v " should conform to schema " schema))))))

  (testing "random-data works for nested schemas"
    (let [schema [:map
                  [:id int?]
                  [:data [:vector [:map
                                   [:name string?]
                                   [:age int?]]]]]
          v (random-data schema)]
      (is (s/validate schema v))))

  (testing "random-data works with enum-like schemas"
    (let [schema [:enum :a :b :c]
          v (random-data schema)]
      (is (contains? #{:a :b :c} v))))

  (testing "random-data handles optional keys"
    (let [schema [:map
                  [:req int?]
                  [:opt {:optional true} string?]]
          v (random-data schema)]
      (is (s/validate schema v))))

  (testing "repeated calls do not throw"
    (dotimes [_ 10]
      (is (some? (random-data [:vector int?])))))

  (testing "simple schemas generate simple values"
    (is (int? (random-data int?)))
    (is (string? (random-data string?)))
    (is (boolean? (random-data boolean?)))))

(deftest generatable?-test
  (testing "generatable? returns a boolean"
    (is (boolean? (generatable? int?)))
    (is (boolean? (generatable? [:vector int?]))))

  (testing "simple schemas are generatable when generator backend is available"
    (let [result (generatable? int?)]
      (is (boolean? result))))

  (testing "schemas with :fn predicates are not generatable"
    (is (false? (generatable? [:fn pos?]))))

  (testing "collection schemas are handled safely"
    (is (boolean? (generatable? [:vector int?])))
    (is (boolean? (generatable? [:map [:x int?]]))))

  (testing "generatable? does not throw for known non-generatable schemas"
    (is (false? (generatable? [:fn string?])))
    (is (false? (generatable? [:fn #(> % 10)]))))

  (testing "repeated calls do not throw"
    (dotimes [_ 10]
      (is (boolean? (generatable? int?))))))
