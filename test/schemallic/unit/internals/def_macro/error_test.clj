(ns schemallic.unit.internals.def-macro.error-test
  (:require [clojure.test :refer [deftest is testing]]
            [malli.core :as m]
            [malli.error :as me]
            [schemallic.converter.core]
            [schemallic.internals.def-macro.error :refer [format-conditional-error
                                                          format-validation-error
                                                          malli-schema-message]]
            [schemallic.malli]
            [schemallic.transforms.props :refer [wrap-props]]))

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

  (testing "map schema object"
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
                             [:number "a number"]
                             [:keyword "a keyword"]
                             [:symbol "a symbol"]
                             [:inst "an instant"]]]
    (testing (str "Other basic type " schema)
      (is (= expected (malli-schema-message schema)))))

  (testing "enum schemas"
    (is (= "one of (:red :green :blue)"
           (malli-schema-message [:enum :red :green :blue]))))

  (testing ":re schemas with :schemallic/message"
    (is (= "must contain \"admin\""
           (malli-schema-message [:re {:schemallic/message "must contain \"admin\""}
                                  #".*admin.*"])))
    (is (= "match #\".*admin.*\""
           (malli-schema-message [:re #".*admin.*"]))))

  (testing "unknown schemas fallback"
    (is (= "[:custom-type \"param\"]"
           (malli-schema-message [:custom-type "param"])))
    (is (= "unknown-keyword" (malli-schema-message 'unknown-keyword))))

  (testing "malli schema objects"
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
    (testing "error message includes variable, schema, and value"
      (is (string? msg))
      (is (re-find #"Schema validation failed for variable 'x'" msg))
      (is (re-find #"\[:id\].*should be an integer" msg))
      (is (re-find #"\[:name\].*should be a string" msg))
      (is (re-find #"Actual value:.*" msg))))

  (testing "without explanation"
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

(deftest malli-schema-message-fn-test
  (testing "[:fn] with :schemallic/prop metadata"
    (let [schema [:fn {:schemallic/prop :positive
                       :schemallic/message "must be positive"}
                  pos?]]
      (is (= "must be positive" (malli-schema-message schema)))))

  (testing "[:fn] with :schemallic/prop but no message (fallback to prop-messages)"
    (let [schema [:fn {:schemallic/prop :gt
                       :schemallic/val 100}
                  (fn [x] (> x 100))]]
      (is (= "must be greater than 100" (malli-schema-message schema)))))

  (testing "[:fn] with known predicate symbol fallback"
    (let [schema [:fn pos?]]
      (is (= "a positive number" (malli-schema-message schema)))))

  (testing "[:fn] with unknown predicate"
    (let [schema [:fn (constantly false)]]
      (is (string? (malli-schema-message schema)))
      (is (re-find #"satisfies" (malli-schema-message schema)))))

  (testing "[:fn] inside [:and] schema"
    (let [schema [:and :int [:fn {:schemallic/prop :positive} pos?]]]
      (is (string? (malli-schema-message schema)))
      (is (re-find #"must satisfy all of" (malli-schema-message schema))))))

(deftest wrap-props-error-test
  (testing ":error/fn is included in [:fn] opts"
    (let [result (wrap-props :int {:positive true})
          fn-opts (second (nth result 2))]
      (is (fn? (:error/fn fn-opts)))
      (is (= "must be positive" ((:error/fn fn-opts) {:value -1} nil)))))

  (testing ":error/fn for :gt prop"
    (let [result (wrap-props :int {:gt 100})
          fn-opts (second (nth result 2))]
      (is (= "must be greater than 100" ((:error/fn fn-opts) {:value 50} nil)))))

  (testing ":error/fn for :pred prop (fallback)"
    (let [result (wrap-props :int {:pred even?})
          fn-opts (second (nth result 2))]
      (is (re-find #"must satisfy" ((:error/fn fn-opts) {:value 3} nil)))))

  (testing "me/humanize uses :error/fn"
    (let [schema (wrap-props :int {:positive true})
          explanation (m/explain schema -1)
          result (me/humanize explanation)]
      (is (some? result))
      (is (some #(re-find #"must be positive" %) result)))))

(deftest explain-test
  (testing "explain returns error map for invalid data"
    (let [schemallic-explain @(resolve 'schemallic.malli/explain)
          explained (schemallic-explain [:map [:id :int]] {:id "oops"})]
      (is (some? explained))
      (is (contains? explained :errors))
      (is (every? :schema (:errors explained)))))

  (testing "explain returns nil for valid data"
    (let [schemallic-explain @(resolve 'schemallic.malli/explain)]
      (is (nil? (schemallic-explain [:map [:id :int]] {:id 42})))))

  (testing "explain with prop schemas returns errors"
    (let [schema (wrap-props :int {:positive true})
          schemallic-explain @(resolve 'schemallic.malli/explain)
          explained (schemallic-explain schema -1)]
      (is (some? explained))
      (is (contains? explained :errors))
      (is (= 1 (count (:errors explained)))))))

(deftest humanize-test
  (testing "humanize returns messages for invalid data"
    (let [schemallic-humanize @(resolve 'schemallic.malli/humanize)]
      (is (some? (schemallic-humanize [:map [:id :int]] {:id "oops"})))))

  (testing "humanize returns nil for valid data"
    (let [schemallic-humanize @(resolve 'schemallic.malli/humanize)]
      (is (nil? (schemallic-humanize [:map [:id :int]] {:id 42})))))

  (testing "humanize with prop schemas via wrap-props"
    (let [schema (wrap-props :int {:positive true})
          schemallic-humanize @(resolve 'schemallic.malli/humanize)
          result (schemallic-humanize schema -1)]
      (is (some? result))
      (is (some #(re-find #"must be positive" %) result)))))

(deftest format-conditional-error-test
  (testing "formats branch errors"
    (let [errors [{:branch-index 0
                   :predicate-desc "integer?"
                   :schema-desc "an integer"
                   :failed-on :predicate}
                  {:branch-index 1
                   :predicate-desc "#(contains? % :name)"
                   :schema-desc "a map"
                   :failed-on :schema}]
          msg (format-conditional-error errors)]
      (is (string? msg))
      (is (re-find #"conditional branches tried:" msg))
      (is (re-find #"1\. integer\? — predicate failed" msg))
      (is (re-find #"2\. #\(contains\? % :name\) — a map failed" msg))))

  (testing "single branch error"
    (let [errors [{:branch-index 0
                   :predicate-desc "map?"
                   :schema-desc "a map"
                   :failed-on :predicate}]
          msg (format-conditional-error errors)]
      (is (re-find #"1\. map\? — predicate failed" msg)))))

(deftest format-validation-error-with-props-test
  (testing "format-validation-error with prop schemas"
    (let [schema [:and :int [:fn {:schemallic/prop :positive} pos?]]
          explanation {:errors [{:path [] :value -1 :schema [:and :int [:fn {:schemallic/prop :positive} pos?]]}]}
          msg (format-validation-error 'x schema -1 explanation)]
      (is (string? msg))
      (is (re-find #"should be must satisfy all of" msg)))))
