(ns schemallic.integration.malli.malli-json-schema-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.fixtures.models-constrained.core :refer [models-constrained-sample]]
   [schemallic.fixtures.models-transformed.core :refer [models-transformed-sample]]
   [schemallic.integration.aux.malli :refer [closed-object-schema? nested-schemas]]
   [schemallic.malli :as m]))

(defn- matches? [expected actual]
  (cond
    (fn? expected) (expected actual)
    (map? expected) (and (map? actual)
                         (= (set (keys expected)) (set (keys actual)))
                         (every? (fn [[k v]] (matches? v (get actual k))) expected))
    :else (= expected actual)))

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
  (let [all-keywords (atom #{})]
    (testing "fixture :json-schema/expected metadata matches generated JSON Schema"
      (doseq [[label schema] @models-constrained-sample]
        (testing label
          (let [expected (-> schema meta :json-schema/expected)
                properties (:properties (m/json-schema schema))]
            (is (map? expected) (str label " should declare :json-schema/expected metadata"))
            (doseq [[prop expectations] expected]
              (let [sub-schemas (nested-schemas (get properties prop))]
                (doseq [[k v] expectations]
                  (swap! all-keywords conj k)
                  (is (some #(matches? v (get % k)) sub-schemas)
                      (str label "/" prop " should have " k " = " v)))))))))
    (testing "all emitted JSON Schema keywords are covered by fixtures"
      (is (every? @all-keywords
                  [:minLength :maxLength :minItems :maxItems :uniqueItems
                   :minimum :maximum :exclusiveMinimum :exclusiveMaximum
                   :multipleOf :format :pattern :not
                   :x-schemallic-props])))))
