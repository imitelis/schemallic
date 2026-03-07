(ns schemallic.unit.comparer.schema-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.comparer.schema :refer [enum-schema? map-schema? regex-schema?]]))

(deftest regex-schema?-test
  (testing "Correctly identifies regex schemas"
    (is (true? (regex-schema? [:re #"test"])))
    (is (true? (regex-schema? [:re #"^[a-z]+$"])))
    (is (true? (regex-schema? [:re #""])))
    (is (true? (regex-schema? [:re #"foo\d+"]))))

  (testing "Rejects non-regex schemas"
    (is (false? (regex-schema? [:enum :a :b])))
    (is (false? (regex-schema? [:map [:key :value]])))
    (is (false? (regex-schema? [:vector :int])))
    (is (false? (regex-schema? [:tuple :int :str])))
    (is (false? (regex-schema? [:set :int])))
    (is (false? (regex-schema? [:fn pos?])))
    (is (false? (regex-schema? [:= 42]))))

  (testing "Rejects non-vector structures"
    (is (false? (regex-schema? {:re #"test"})))
    (is (false? (regex-schema? '(:re #"test"))))
    (is (false? (regex-schema? #{:re #"test"})))
    (is (false? (regex-schema? #"test")))
    (is (false? (regex-schema? :re))))

  (testing "Rejects vectors with wrong first element"
    (is (false? (regex-schema? [:regex #"test"])))
    (is (false? (regex-schema? ["re" #"test"])))
    (is (false? (regex-schema? [1 #"test"])))
    (is (false? (regex-schema? [nil #"test"]))))

  (testing "Edge cases"
    (is (false? (regex-schema? [])))
    (is (false? (regex-schema? [:re])))
    (is (false? (regex-schema? nil)))
    (is (false? (regex-schema? 42)))
    (is (false? (regex-schema? "string")))))

(deftest enum-schema?-test
  (testing "Correctly identifies enum schemas"
    (is (true? (enum-schema? [:enum :a :b :c])))
    (is (true? (enum-schema? [:enum 1 2 3])))
    (is (true? (enum-schema? [:enum "x" "y"])))
    (is (true? (enum-schema? [:enum :single])))
    (is (true? (enum-schema? [:enum true false])))
    (is (true? (enum-schema? [:enum nil]))))

  (testing "Rejects non-enum schemas"
    (is (false? (enum-schema? [:re #"test"])))
    (is (false? (enum-schema? [:map [:key :value]])))
    (is (false? (enum-schema? [:vector :int])))
    (is (false? (enum-schema? [:tuple :int :str])))
    (is (false? (enum-schema? [:set :int])))
    (is (false? (enum-schema? [:fn pos?])))
    (is (false? (enum-schema? [:= 42]))))

  (testing "Rejects non-vector structures"
    (is (false? (enum-schema? {:enum :a})))
    (is (false? (enum-schema? '(:enum :a))))
    (is (false? (enum-schema? #{:enum :a})))
    (is (false? (enum-schema? :enum)))
    (is (false? (enum-schema? #{:a :b}))))

  (testing "Rejects vectors with wrong first element"
    (is (false? (enum-schema? [:enums :a :b])))
    (is (false? (enum-schema? ["enum" :a :b])))
    (is (false? (enum-schema? [1 :a :b])))
    (is (false? (enum-schema? [nil :a :b]))))

  (testing "Edge cases"
    (is (false? (enum-schema? [])))
    (is (false? (enum-schema? [:enum])))
    (is (false? (enum-schema? nil)))
    (is (false? (enum-schema? 42)))
    (is (false? (enum-schema? "string")))))

(deftest map-schema?-test
  (testing "Correctly identifies map schemas"
    (is (true? (map-schema? [:map [:key1 :int] [:key2 :str]])))
    (is (true? (map-schema? [:map [:x :bool]])))
    (is (true? (map-schema? [:map [:nested [:enum :a :b]]])))
    (is (true? (map-schema? [:map])))
    (is (true? (map-schema? [:map [:optional-key {:optional true} :int]]))))

  (testing "Rejects non-map schemas"
    (is (false? (map-schema? [:re #"test"])))
    (is (false? (map-schema? [:enum :a :b])))
    (is (false? (map-schema? [:vector :int])))
    (is (false? (map-schema? [:tuple :int :str])))
    (is (false? (map-schema? [:set :int])))
    (is (false? (map-schema? [:fn pos?])))
    (is (false? (map-schema? [:= 42])))
    (is (false? (map-schema? [:map-of :keyword :any]))))

  (testing "Rejects non-vector structures"
    (is (false? (map-schema? {:map [:key :value]})))
    (is (false? (map-schema? '(:map [:key :value]))))
    (is (false? (map-schema? #{:map [:key :value]})))
    (is (false? (map-schema? {:key :value})))
    (is (false? (map-schema? :map))))

  (testing "Rejects vectors with wrong first element"
    (is (false? (map-schema? [:maps [:key :value]])))
    (is (false? (map-schema? ["map" [:key :value]])))
    (is (false? (map-schema? [1 [:key :value]])))
    (is (false? (map-schema? [nil [:key :value]]))))

  (testing "Edge cases"
    (is (false? (map-schema? [])))
    (is (false? (map-schema? nil)))
    (is (false? (map-schema? 42)))
    (is (false? (map-schema? "string")))))

(deftest schema-type-distinction-test
  (testing "Different schema types are correctly distinguished"
    (let [regex-schema [:re #"test"]
          enum-schema [:enum :a :b]
          map-schema [:map [:key :value]]]

      (is (true? (regex-schema? regex-schema)))
      (is (false? (enum-schema? regex-schema)))
      (is (false? (map-schema? regex-schema)))

      (is (false? (regex-schema? enum-schema)))
      (is (true? (enum-schema? enum-schema)))
      (is (false? (map-schema? enum-schema)))

      (is (false? (regex-schema? map-schema)))
      (is (false? (enum-schema? map-schema)))
      (is (true? (map-schema? map-schema))))))

(deftest complex-nested-schemas-test
  (testing "Nested schemas are correctly identified by their root type"
    (is (true? (map-schema? [:map [:nested [:re #"test"]]])))
    (is (true? (map-schema? [:map [:values [:enum :x :y]]])))
    (is (true? (enum-schema? [:enum [:map [:a :int]] [:map [:b :str]]])))
    (is (false? (regex-schema? [:map [:pattern [:re #"test"]]]))))

  (testing "Complex real-world schemas"
    (let [user-schema [:map
                       [:id :uuid]
                       [:name [:re #"^[A-Za-z ]+$"]]
                       [:status [:enum :active :inactive]]
                       [:metadata [:map-of :keyword :any]]]
          response-schema [:enum
                           [:map [:success :bool] [:data :any]]
                           [:map [:error :string] [:code :int]]]]

      (is (true? (map-schema? user-schema)))
      (is (false? (enum-schema? user-schema)))
      (is (false? (regex-schema? user-schema)))

      (is (true? (enum-schema? response-schema)))
      (is (false? (map-schema? response-schema)))
      (is (false? (regex-schema? response-schema))))))