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

(deftest malli-schema-message-edge-cases-test
  (testing "Nested collections"
    (is (= "a vector of a set of a string"
           (malli-schema-message [:vector [:set :string]])))
    (is (= "a map from a keyword to a vector of an integer"
           (malli-schema-message [:map-of :keyword [:vector :int]]))))

  (testing "All basic types coverage"
    (is (= "a float" (malli-schema-message :float)))
    (is (= "a double" (malli-schema-message :double)))
    (is (= "a keyword" (malli-schema-message :keyword)))
    (is (= "a symbol" (malli-schema-message :symbol)))
    (is (= "an instant" (malli-schema-message :inst))))

  (testing "Enum schemas"
    (is (= "one of (:red :green :blue)"
           (malli-schema-message [:enum :red :green :blue]))))

  (testing "Unknown schemas fallback"
    (is (= "[:custom-type \"param\"]"
           (malli-schema-message [:custom-type "param"])))
    (is (= "unknown-keyword" (malli-schema-message 'unknown-keyword))))

  (testing "Malli schema objects"
    (let [schema (m/schema [:map [:id :int]])]
      (is (= "a map with the required structure"
             (malli-schema-message schema))))))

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

(deftest format-validation-error-edge-cases-test
  (testing "Multiple error paths"
    (let [explanation {:errors [{:path [:user :id] :value "invalid" :schema :int}
                                {:path [:user :name] :value nil :schema :string}
                                {:path [] :value {} :schema :map}]}]
      (let [msg (format-validation-error 'test-var {:user {:id :int :name :string}} {} explanation)]
        (is (re-find #"path \[:user :id\]" msg))
        (is (re-find #"path \[:user :name\]" msg))
        (is (re-find #"Value should be" msg)))))

  (testing "Empty path errors"
    (let [explanation {:errors [{:path [] :value "wrong-type" :schema :int}]}]
      (let [msg (format-validation-error 'x :int "wrong-type" explanation)]
        (is (re-find #"Value should be an integer" msg))
        (is (not (re-find #"path \[\]" msg)) "Empty path should not show path prefix"))))

  (testing "Complex nested schema names"
    (let [explanation {:errors [{:path [:config :database :port] :value "not-int" :schema :int}]}]
      (let [msg (format-validation-error 'config-var {:config {:database {:port :int}}} {} explanation)]
        (is (re-find #"path \[:config :database :port\]" msg)))))

  (testing "No errors in explanation"
    (let [explanation {:errors []}]
      (let [msg (format-validation-error 'var-name :string 42 explanation)]
        (is (re-find #"Schema validation failed" msg))
        (is (re-find #"Expected: :string" msg))
        (is (not (re-find #"Validation errors:\n" msg)) "Should not show validation errors section when no errors"))))

  (testing "nil explanation"
    (let [msg (format-validation-error 'test nil "value" nil)]
      (is (re-find #"Schema validation failed for variable 'test'" msg))
      (is (re-find #"Expected: nil" msg))
      (is (re-find #"Actual value: \"value\"" msg))
      (is (not (re-find #"Validation errors:" msg))))))

