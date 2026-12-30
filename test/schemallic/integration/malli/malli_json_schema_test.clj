(ns schemallic.integration.malli.malli-json-schema-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.fixtures.models-constrained.core :refer [models-constrained-sample]]
   [schemallic.fixtures.models-transformed.core :refer [models-transformed-sample]]
   [schemallic.integration.aux.malli :refer [closed-object-schema?]]
   [schemallic.malli :as m]))

(defn- nested-subschemas
  [schema]
  (when (map? schema)
    (into [schema]
          (mapcat nested-subschemas
                  (concat (:allOf schema)
                          (:oneOf schema)
                          (:prefixItems schema)
                          [(:items schema) (:additionalProperties schema)]
                          (vals (:properties schema)))))))

(def ^:private expected-keywords
  {"SimpleAge"         {:score {:exclusiveMinimum 0}}
   "SimpleString"      {:username {:minLength 3 :maxLength 12}
                        :code {:pattern some?}
                        :file {:pattern some?}}
   "SimpleNumeric"     {:temp {:exclusiveMinimum -50 :exclusiveMaximum 100}
                        :offset {:exclusiveMaximum 0}
                        :count {:multipleOf 10}}
   "SimpleBounds"      {:lower {:minimum 10 :maximum 100}
                        :upper {:minimum 0 :maximum 90}}
   "SimpleFormats"     {:code {:pattern some?}
                        :date {:format "date"}
                        :request-id {:pattern some?}}
   "MediumProduct"     {:name {:minLength 1 :maxLength 100}
                        :price {:type "number" :exclusiveMinimum 0}
                        :discount {:type "number" :minimum 0 :maximum 1}
                        :tags {:minItems 1 :maxItems 5 :uniqueItems true}}
   "MediumUser"        {:notes {:maxLength 200}
                        :placeholder {:maxLength 0}}
   "MediumTupleConstraints" {:bounded {:minItems 2 :maxItems 2}}
   "MediumMapConstraints"   {:limited {:minItems 1 :maxItems 3}}
   "MediumUniqueness"  {:ids {:minItems 1 :uniqueItems true}
                        :roles {:uniqueItems true}}
   "ComplexUserProfile" {:score {:exclusiveMinimum 0 :multipleOf 2}}
   "ComplexGameCharacter" {:inventory {:minItems 1 :uniqueItems true}
                           :created {:type "string" :format "date-time"}}
   "ComplexOrder"      {:total {:type "number" :exclusiveMinimum 0}}})

(deftest malli-json-schema-generation-test
  (testing "m/json-schema generates valid JSON Schema for all transform and constraint models"
    (doseq [[label schema] (concat @models-transformed-sample @models-constrained-sample)]

      (testing (str "JSON Schema: " label)
        (let [js (m/json-schema schema)]
          (is (map? js))
          (when (closed-object-schema? js)
            (is (map? (:properties js)))
            (is (vector? (:required js)))
            (doseq [req-key (:required js)]
              (is (contains? (:properties js) req-key)
                  (str "Required key " req-key
                       " not in properties for " label)))))))))

(deftest malli-json-schema-constrained-keywords-test
  (let [schemas (into {} (map (juxt first second) @models-constrained-sample))]
    (testing "fixture constraint props surface as JSON Schema keywords"
      (doseq [[label prop-expectations] expected-keywords]
        (testing label
          (let [properties (:properties (m/json-schema (get schemas label)))]
            (doseq [[prop expectations] prop-expectations]
              (let [sub-schemas (nested-subschemas (get properties prop))]
                (doseq [[k v] expectations]
                  (is (some (fn [sub]
                              (let [actual (get sub k)]
                                (if (fn? v) (v actual) (= v actual))))
                            sub-schemas)
                      (str label "/" prop " should have " k " = " v)))))))))
    (testing "all emitted JSON Schema keywords are covered by fixtures"
      (let [all-keywords (set (mapcat keys
                                      (mapcat (comp nested-subschemas m/json-schema second)
                                              @models-constrained-sample)))]
        (is (every? all-keywords
                    [:minLength :maxLength :minItems :maxItems :uniqueItems
                     :minimum :maximum :exclusiveMinimum :exclusiveMaximum
                     :multipleOf :format :pattern]))))))
