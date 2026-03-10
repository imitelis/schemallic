(ns schemallic.unit.comparer.schema-test
  (:require
   [clojure.test :refer [deftest testing]]
   [schemallic.comparer.schema :refer
    [enum-schema? map-schema? regex-schema?]]
   [schemallic.unit.comparer.aux.core :refer [not-ok? ok?]]))

(deftest regex-schema?-test
  (testing "valid regex schemas"
    (doseq [s [[:re #"test"]
               [:re #"^[a-z]+$"]
               [:re #""]
               [:re #"foo\d+"]]]
      (ok? (regex-schema? s))))

  (testing "invalid regex schemas"
    (doseq [s [[:enum :a :b]
               [:map [:key :value]]
               [:vector :int]
               [:tuple :int :str]
               [:set :int]
               [:fn pos?]
               [:= 42]]]
      (not-ok? (regex-schema? s))))

  (testing "non-vector inputs"
    (doseq [s [{:re #"test"}
               '(:re #"test")
               #{:re #"test"}
               #"test"
               :re]]
      (not-ok? (regex-schema? s))))

  (testing "edge cases"
    (doseq [s [[] [:re] nil 42 "string"]]
      (not-ok? (regex-schema? s)))))

(deftest enum-schema?-test
  (testing "valid enum schemas"
    (doseq [s [[:enum :a :b :c]
               [:enum 1 2 3]
               [:enum "x" "y"]
               [:enum :single]
               [:enum true false]
               [:enum nil]]]
      (ok? (enum-schema? s))))

  (testing "invalid enum schemas"
    (doseq [s [[:re #"test"]
               [:map [:key :value]]
               [:vector :int]
               [:tuple :int :str]
               [:set :int]
               [:fn pos?]
               [:= 42]]]
      (not-ok? (enum-schema? s))))

  (testing "non-vector inputs"
    (doseq [s [{:enum :a}
               '(:enum :a)
               #{:enum :a}
               :enum
               #{:a :b}]]
      (not-ok? (enum-schema? s))))

  (testing "edge cases"
    (doseq [s [[] [:enum] nil 42 "string"]]
      (not-ok? (enum-schema? s)))))

(deftest map-schema?-test
  (testing "valid map schemas"
    (doseq [s [[:map [:key1 :int] [:key2 :str]]
               [:map [:x :bool]]
               [:map [:nested [:enum :a :b]]]
               [:map]
               [:map [:optional-key {:optional true} :int]]]]
      (ok? (map-schema? s))))

  (testing "invalid map schemas"
    (doseq [s [[:re #"test"]
               [:enum :a :b]
               [:vector :int]
               [:tuple :int :str]
               [:set :int]
               [:fn pos?]
               [:= 42]
               [:map-of :keyword :any]]]
      (not-ok? (map-schema? s))))

  (testing "non-vector inputs"
    (doseq [s [{:map [:key :value]}
               '(:map [:key :value])
               #{:map [:key :value]}
               {:key :value}
               :map]]
      (not-ok? (map-schema? s))))

  (testing "edge cases"
    (doseq [s [[] nil 42 "string"]]
      (not-ok? (map-schema? s)))))

(deftest schema-type-distinction-test
  (let [regex      [:re #"test"]
        enum       [:enum :a :b]
        map-schema [:map [:key :value]]]

    (testing "regex schema"
      (ok? (regex-schema? regex))
      (not-ok? (enum-schema? regex))
      (not-ok? (map-schema? regex)))

    (testing "enum schema"
      (not-ok? (regex-schema? enum))
      (ok? (enum-schema? enum))
      (not-ok? (map-schema? enum)))

    (testing "map schema"
      (not-ok? (regex-schema? map-schema))
      (not-ok? (enum-schema? map-schema))
      (ok? (map-schema? map-schema)))))

(deftest complex-nested-schemas-test
  (testing "root schema detection"
    (ok? (map-schema? [:map [:nested [:re #"test"]]]))
    (ok? (map-schema? [:map [:values [:enum :x :y]]]))
    (ok? (enum-schema? [:enum [:map [:a :int]] [:map [:b :str]]]))
    (not-ok? (regex-schema? [:map [:pattern [:re #"test"]]])))

  (testing "real-world schemas"
    (let [user-schema
          [:map
           [:id :uuid]
           [:name [:re #"^[A-Za-z ]+$"]]
           [:status [:enum :active :inactive]]
           [:metadata [:map-of :keyword :any]]]

          response-schema
          [:enum
           [:map [:success :bool] [:data :any]]
           [:map [:error :string] [:code :int]]]]

      (ok? (map-schema? user-schema))
      (not-ok? (enum-schema? user-schema))
      (not-ok? (regex-schema? user-schema))

      (ok? (enum-schema? response-schema))
      (not-ok? (map-schema? response-schema))
      (not-ok? (regex-schema? response-schema)))))
