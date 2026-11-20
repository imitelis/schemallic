(ns schemallic.unit.internals.def-macro.error-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [malli.core :as m]
   [schemallic.converter.core]
   [schemallic.internals.def-macro.error :refer [format-conditional-error
                                                 format-validation-error
                                                 malli-schema-message
                                                 native-constraint-message]]
   [schemallic.malli]))

(deftest native-constraint-message-test
  (testing "returns nil without constraint props"
    (is (nil? (native-constraint-message :int nil)))
    (is (nil? (native-constraint-message :int {})))
    (is (nil? (native-constraint-message :string {:closed true})))
    (is (nil? (native-constraint-message nil nil)))))

(deftest native-constraint-message-numeric-test
  (testing "numeric types render value-bound messages"
    (doseq [[tag opts expected] [[:int {:min 18} "must be at least 18"]
                                 [:int {:max 50} "must be at most 50"]
                                 [:int {:min 1 :max 50} "must be at least 1, must be at most 50"]
                                 [:double {:min 0.5} "must be at least 0.5"]
                                 [:float {:max 2.5} "must be at most 2.5"]
                                 [:long {:min 0} "must be at least 0"]
                                 [:number {:min 2} "must be at least 2"]]]
      (testing (str tag " " opts)
        (is (= expected (native-constraint-message tag opts)))))))

(deftest native-constraint-message-string-test
  (testing "strings render character-count messages"
    (doseq [[opts expected] [[{:min 3} "must have at least 3 characters"]
                             [{:max 50} "must have at most 50 characters"]
                             [{:min 2 :max 4} "must have at least 2 characters, must have at most 4 characters"]]]
      (is (= expected (native-constraint-message :string opts))))))

(deftest native-constraint-message-collections-and-unknown-test
  (testing "collections render element-count messages"
    (doseq [[tag opts expected] [[:vector {:min 3} "must have at least 3 elements"]
                                 [:set {:max 1} "must have at most 1 elements"]
                                 [:map {:min 2} "must have at least 2 elements"]
                                 [:map-of {:min 2} "must have at least 2 elements"]
                                 [:tuple {:min 2} "must have at least 2 elements"]
                                 [:list {:max 5} "must have at most 5 elements"]
                                 [:sequential {:min 1} "must have at least 1 elements"]]]
      (testing (str tag " " opts)
        (is (= expected (native-constraint-message tag opts))))))

  (testing "unknown tags fall back to value-bound wording"
    (is (= "must be at least 2" (native-constraint-message :keyword {:min 2})))
    (is (= "must be at most 3" (native-constraint-message nil {:max 3})))))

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

(deftest malli-schema-message-fn-test
  (doseq [[schema expected] [[:string "a string"]
                             [:int "an integer"]
                             [:boolean "a boolean"]
                             [:uuid "a UUID"]]]
    (testing (str "malli-schema-message for " schema)
      (is (= expected (malli-schema-message schema))))))

(deftest malli-schema-message-fn-collections-test
  (doseq [[schema expected] [[[:vector :int] "a vector of an integer"]
                             [[:set :string] "a set of a string"]
                             [[:map-of :keyword :string] "a map from a keyword to a string"]]]
    (testing (str "malli-schema-message for collection " schema)
      (is (= expected (malli-schema-message schema))))))

(deftest malli-schema-message-fn-map-object-test
  (testing "map schema object"
    (let [schema [:map [:id :int] [:name :string]]]
      (is (= "a map with the required structure"
             (malli-schema-message (m/schema schema)))))))

(deftest malli-schema-message-fn-props-test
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
      (is (= "a positive number" (malli-schema-message schema))))))

(deftest malli-schema-message-fn-predicates-test
  (testing "[:fn] with unknown predicate"
    (let [schema [:fn (constantly false)]]
      (is (string? (malli-schema-message schema)))
      (is (re-find #"satisfies" (malli-schema-message schema)))))

  (testing "[:fn] inside [:and] schema"
    (let [schema [:and :int [:fn {:schemallic/prop :positive} pos?]]]
      (is (string? (malli-schema-message schema)))
      (is (re-find #"must satisfy all of" (malli-schema-message schema))))))

(deftest malli-schema-message-native-props-test
  (testing "native :min/:max props render custom schemallic messages"
    (doseq [[schema expected] [[[:int {:min 18}] "must be at least 18"]
                               [[:int {:max 50}] "must be at most 50"]
                               [[:int {:min 1 :max 50}] "must be at least 1, must be at most 50"]
                               [[:double {:min 0.5}] "must be at least 0.5"]
                               [[:string {:min 3}] "must have at least 3 characters"]
                               [[:string {:max 50}] "must have at most 50 characters"]
                               [[:vector {:min 3} :int] "must have at least 3 elements"]
                               [[:set {:max 1} :int] "must have at most 1 elements"]
                               [[:map {:min 2}] "must have at least 2 elements"]
                               [[:tuple {:min 2} :int :string] "must have at least 2 elements"]
                               [[:map-of {:min 2} :keyword :string] "must have at least 2 elements"]]]
      (is (= expected (malli-schema-message schema)))))

  (testing "native :min/:max inside [:and]"
    (let [schema [:and [:int {:min 18}] [:fn {:schemallic/prop :even} even?]]]
      (is (= "must satisfy all of: must be at least 18, must be even"
             (malli-schema-message schema))))))

(deftest malli-schema-message-native-props-strip-opts-test
  (testing "collection nodes with non-constraint props still render their base message"
    (is (= "a vector of an integer" (malli-schema-message [:vector {:closed true} :int])))
    (is (= "a vector of an integer" (malli-schema-message [:vector {:gen/schema [:vector {:min 3} :int]} :int])))
    (is (= "a map from a keyword to a string" (malli-schema-message [:map-of {:closed true} :keyword :string])))))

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

(deftest format-validation-error-with-props-test
  (testing "format-validation-error with prop schemas"
    (let [schema [:and :int [:fn {:schemallic/prop :positive} pos?]]
          explanation {:errors [{:path [] :value -1 :schema [:and :int [:fn {:schemallic/prop :positive} pos?]]}]}
          msg (format-validation-error 'x schema -1 explanation)]
      (is (string? msg))
      (is (re-find #"should be must satisfy all of" msg)))))

(deftest format-validation-error-with-native-props-test
  (testing "format-validation-error renders custom messages for native :min/:max"
    (let [schema [:int {:min 18}]
          explanation {:errors [{:path [] :value 10 :schema schema}]}
          msg (format-validation-error 'x schema 10 explanation)]
      (is (re-find #"should be must be at least 18" msg))
      (is (not (re-find #"should be \[:int" msg)))))

  (testing "format-validation-error renders custom messages for collection :min"
    (let [schema [:vector {:min 3} :int]
          explanation {:errors [{:path [] :value [1 2] :schema schema}]}
          msg (format-validation-error 'x schema [1 2] explanation)]
      (is (re-find #"should be must have at least 3 elements" msg)))))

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
