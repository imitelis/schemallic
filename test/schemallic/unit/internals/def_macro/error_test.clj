(ns schemallic.unit.internals.def-macro.error-test
  (:require [clojure.test :refer [deftest is testing]]
            [malli.core :as m]
            [schemallic.internals.def-macro.error :refer [format-validation-error
                                                          malli-schema-message]]))

(deftest malli-schema-message-test
  (doseq [[schema expected] [[:string "a string"]
                             [:int "an integer"]
                             [:boolean "a boolean"]
                             [:uuid "a UUID"]]]
    (testing (str "malli-schema-message for " schema)
      (is (= expected (malli-schema-message schema)))))

  (doseq [[schema expected] [[[:vector :int] "a vector of an integer"]
                             [[:set :string] "a set of a string"]
                             [[:map-of :keyword :string] "a map from a keyword to a string"]]]
    (testing (str "malli-schema-message for collection " schema)
      (is (= expected (malli-schema-message schema)))))

  (testing "Map schema object"
    (let [schema [:map [:id :int] [:name :string]]]
      (is (= "a map with the required structure"
             (malli-schema-message (m/schema schema)))))))

(deftest malli-schema-message-edge-cases-test
  (doseq [[schema expected] [[[:vector [:set :string]] "a vector of a set of a string"]
                             [[:map-of :keyword [:vector :int]] "a map from a keyword to a vector of an integer"]]]
    (testing (str "Nested collection " schema)
      (is (= expected (malli-schema-message schema)))))

  (doseq [[schema expected] [[:float "a float"]
                             [:double "a double"]
                             [:keyword "a keyword"]
                             [:symbol "a symbol"]
                             [:inst "an instant"]]]
    (testing (str "Other basic type " schema)
      (is (= expected (malli-schema-message schema)))))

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
                              {:path [:name] :value 42 :schema :string}]}
        msg (format-validation-error var-name schema value explanation)]
    (testing "Error message includes variable, schema, and value"
      (is (string? msg))
      (is (re-find #"Schema validation failed for variable 'x'" msg))
      (is (re-find #"\[:id\].*should be an integer" msg))
      (is (re-find #"\[:name\].*should be a string" msg))
      (is (re-find #"Actual value:.*" msg))))

  (testing "Without explanation"
    (let [msg (format-validation-error 'y :int 42 nil)]
      (is (re-find #"Schema validation failed for variable 'y'" msg))
      (is (re-find #"Expected: :int" msg))
      (is (re-find #"Actual value: 42" msg)))))

(deftest format-validation-error-edge-cases-test
  (doseq [[desc explanation var-name expected-msg] [["Multiple error paths"
                                                     {:errors [{:path [:user :id] :value "invalid" :schema :int}
                                                               {:path [:user :name] :value nil :schema :string}
                                                               {:path [] :value {} :schema :map}]}
                                                     'test-var
                                                     ["path \\[:user :id\\]" "path \\[:user :name\\]" "Value should be"]]
                                                    ["Empty path errors"
                                                     {:errors [{:path [] :value "wrong-type" :schema :int}]}
                                                     'x
                                                     ["Value should be an integer" "(?<!path \\[\\])"]]
                                                    ["Complex nested schema paths"
                                                     {:errors [{:path [:config :database :port] :value "not-int" :schema :int}]}
                                                     'config-var
                                                     ["path \\[:config :database :port\\]"]]]]
    (testing desc
      (let [msg (format-validation-error var-name {} {} explanation)]
        (doseq [re expected-msg]
          (is (re-find (re-pattern re) msg))))))

  (doseq [[desc var-name schema value explanation expected-msg] [["No errors in explanation" 'var-name :string 42 {:errors []} ["Schema validation failed" "Expected: :string"]]
                                                                 ["Nil explanation" 'test nil "value" nil ["Schema validation failed for variable 'test'" "Expected: nil" "Actual value: \"value\""]]]]
    (testing desc
      (let [msg (format-validation-error var-name schema value explanation)]
        (doseq [re expected-msg]
          (is (re-find (re-pattern re) msg)))))))
