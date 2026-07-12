(ns schemallic.unit.comparator.schema-test
  (:require
   [clojure.test :refer [deftest testing]]
   [schemallic.comparator.schema :refer [enum-schema? map-schema?
                                         regex-schema?]]
   [schemallic.unit.comparator.aux.core :refer [not-ok? ok?]]))

(deftest regex-schema?-test
  (testing "valid regex schemas"
    (doseq [m [[:re #"test"]
               [:re #"^[a-z]+$"]
               [:re #""]
               [:re #"foo\d+"]]]
      (ok? (regex-schema? m))))

  (testing "invalid regex schemas"
    (doseq [m [[:enum :a :b]
               [:map [:key :value]]
               [:vector :int]
               [:tuple :int :str]
               [:set :int]
               [:fn pos?]
               [:= 42]]]
      (not-ok? (regex-schema? m))))

  (testing "non-vector inputs"
    (doseq [m [{:re #"test"}
               '(:re #"test")
               #{:re #"test"}
               #"test"
               :re]]
      (not-ok? (regex-schema? m))))

  (testing "edge cases"
    (doseq [m [[] [:re] nil 42 "string"]]
      (not-ok? (regex-schema? m)))))

(deftest enum-schema?-test
  (testing "valid enum schemas"
    (doseq [m [[:enum :a :b :c]
               [:enum 1 2 3]
               [:enum "x" "y"]
               [:enum :single]
               [:enum true false]
               [:enum nil]]]
      (ok? (enum-schema? m))))

  (testing "invalid enum schemas"
    (doseq [m [[:re #"test"]
               [:map [:key :value]]
               [:vector :int]
               [:tuple :int :str]
               [:set :int]
               [:fn pos?]
               [:= 42]]]
      (not-ok? (enum-schema? m))))

  (testing "non-vector inputs"
    (doseq [m [{:enum :a}
               '(:enum :a)
               #{:enum :a}
               :enum
               #{:a :b}]]
      (not-ok? (enum-schema? m))))

  (testing "edge cases"
    (doseq [m [[] [:enum] nil 42 "string"]]
      (not-ok? (enum-schema? m)))))

(deftest map-schema?-test
  (testing "valid map schemas"
    (doseq [m [[:map [:key1 :int] [:key2 :str]]
               [:map [:x :bool]]
               [:map [:nested [:enum :a :b]]]
               [:map]
               [:map [:optional-key {:optional true} :int]]]]
      (ok? (map-schema? m))))

  (testing "invalid map schemas"
    (doseq [m [[:re #"test"]
               [:enum :a :b]
               [:vector :int]
               [:tuple :int :str]
               [:set :int]
               [:fn pos?]
               [:= 42]
               [:map-of :keyword :any]]]
      (not-ok? (map-schema? m))))

  (testing "non-vector inputs"
    (doseq [m [{:map [:key :value]}
               '(:map [:key :value])
               #{:map [:key :value]}
               {:key :value}
               :map]]
      (not-ok? (map-schema? m))))

  (testing "edge cases"
    (doseq [m [[] nil 42 "string"]]
      (not-ok? (map-schema? m)))))

(deftest schema-type-distinction-test
  (let [m1 [:re #"test"]
        m2 [:enum :a :b]
        m3 [:map [:key :value]]]

    (testing "regex schema"
      (ok? (regex-schema? m1))
      (not-ok? (enum-schema? m1))
      (not-ok? (map-schema? m1)))

    (testing "enum schema"
      (not-ok? (regex-schema? m2))
      (ok? (enum-schema? m2))
      (not-ok? (map-schema? m2)))

    (testing "map schema"
      (not-ok? (regex-schema? m3))
      (not-ok? (enum-schema? m3))
      (ok? (map-schema? m3)))))

(deftest complex-nested-schemas-test
  (testing "root schema detection"
    (ok? (map-schema? [:map [:nested [:re #"test"]]]))
    (ok? (map-schema? [:map [:values [:enum :x :y]]]))
    (ok? (enum-schema? [:enum [:map [:a :int]] [:map [:b :str]]]))
    (not-ok? (regex-schema? [:map [:pattern [:re #"test"]]])))

  (testing "real-world schemas"
    (let [m1
          [:map
           [:id :uuid]
           [:name [:re #"^[A-Za-z ]+$"]]
           [:status [:enum :active :inactive]]
           [:metadata [:map-of :keyword :any]]]

          m2
          [:enum
           [:map [:success :bool] [:data :any]]
           [:map [:error :string] [:code :int]]]]

      (ok? (map-schema? m1))
      (not-ok? (enum-schema? m1))
      (not-ok? (regex-schema? m1))

      (ok? (enum-schema? m2))
      (not-ok? (map-schema? m2))
      (not-ok? (regex-schema? m2)))))
