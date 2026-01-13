(ns schemallic.helpers.def-error-test
  (:require [clojure.test :refer [deftest is testing]]
            [malli.core :as m]
            [schemallic.helpers.def-error :refer [format-validation-error
                                                  malli-schema-message]]))

(deftest malli-schema-message-test
  (testing "Basic types"
    (is (= "a string" (malli-schema-message :string)))
    (is (= "an integer" (malli-schema-message :int)))
    (is (= "a boolean" (malli-schema-message :boolean)))
    (is (= "a UUID" (malli-schema-message :uuid))))

  (testing "Collections"
    (is (= "a vector of an integer"
           (malli-schema-message [:vector :int])))
    (is (= "a set of a string"
           (malli-schema-message [:set :string])))
    (is (= "a map from a keyword to a string"
           (malli-schema-message [:map-of :keyword :string]))))

  (testing "Map schema"
    (let [schema [:map [:id :int] [:name :string]]]
      (is (= "a map with the required structure"
             (malli-schema-message (m/schema schema)))))))

(deftest format-validation-error-test
  (let [var-name 'x
        schema [:map [:id :int] [:name :string]]
        value {:id "oops" :name 42}
        explanation {:errors [{:path [:id] :value "oops" :schema :int}
                              {:path [:name] :value 42 :schema :string}]}]

    (testing "Error message includes var name, original schema, and value"
      (let [msg (format-validation-error var-name schema value explanation)]
        (is (string? msg))
        (is (re-find #"Schema validation failed for variable 'x'" msg))
        (is (re-find #"\[:id\].*should be an integer" msg))
        (is (re-find #"\[:name\].*should be a string" msg))
        (is (re-find #"Actual value:.*" msg)))))

  (testing "Without explanation"
    (let [msg (format-validation-error 'y :int 42 nil)]
      (is (re-find #"Schema validation failed for variable 'y'" msg))
      (is (re-find #"Expected: :int" msg))
      (is (re-find #"Actual value: 42" msg)))))

