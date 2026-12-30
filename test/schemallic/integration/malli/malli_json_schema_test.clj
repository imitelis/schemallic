(ns schemallic.integration.malli.malli-json-schema-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.fixtures.models-constrained.core :refer [models-constrained-sample]]
   [schemallic.fixtures.models-constrained.json-schema :refer [expected-keywords]]
   [schemallic.fixtures.models-transformed.core :refer [models-transformed-sample]]
   [schemallic.integration.aux.malli :refer [closed-object-schema? nested-schemas]]
   [schemallic.malli :as m]))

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
              (let [sub-schemas (nested-schemas (get properties prop))]
                (doseq [[k v] expectations]
                  (is (some (fn [sub]
                              (let [actual (get sub k)]
                                (if (fn? v) (v actual) (= v actual))))
                            sub-schemas)
                      (str label "/" prop " should have " k " = " v)))))))))
    (testing "all emitted JSON Schema keywords are covered by fixtures"
      (let [all-keywords (set (mapcat keys
                                      (mapcat (comp nested-schemas m/json-schema second)
                                              @models-constrained-sample)))]
        (is (every? all-keywords
                    [:minLength :maxLength :minItems :maxItems :uniqueItems
                     :minimum :maximum :exclusiveMinimum :exclusiveMaximum
                     :multipleOf :format :pattern]))))))
