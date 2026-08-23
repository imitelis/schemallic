(ns schemallic.integration.schemallic.core.arrow-schema-test
  (:refer-clojure :exclude [def])
  (:require
   [clojure.test :refer [deftest is testing]]
   [malli.core :as m]
   [schema.core]
   [schemallic.core :as s :refer [=>]]
   [schemallic.fixtures.arrow-schemas.core :refer [arrow-fixtures]]
   [schemallic.types.registry :as registry]))

(defn- eval-in-test
  "Eval with *ns* pinned to this namespace -- under `lein test` the ambient
   *ns* at assertion time may not carry this ns's aliases/refers."
  [form]
  (binding [*ns* (find-ns 'schemallic.integration.schemallic.core.arrow-schema-test)]
    (eval form)))

(def single-arity-fixtures
  (filter #(some? (nth % 3)) @arrow-fixtures))

(def multi-arity-fixtures
  (filter #(nil? (nth % 3)) @arrow-fixtures))

(deftest =>-standalone-schema-validates-functions-test
  (testing "Raw s/=> schemas validate function arity and type"
    (doseq [[label schema-form valid-fn valid-input expected-output invalid-non-fn] single-arity-fixtures]
      (let [schema (eval-in-test schema-form)]
        (testing (str label " - schema form is valid Malli")
          (is (some? (m/schema schema))
              (str label " should produce valid Malli schema")))
        (testing (str label " - valid fn passes schema validation (arity check)")
          (is (m/validate schema valid-fn {:registry registry/default-malli-registry})
              (str label " function should pass its s/=> schema")))
        (testing (str label " - valid input produces expected output when called")
          (let [result (if (vector? valid-input)
                         (apply valid-fn valid-input)
                         (valid-fn valid-input))]
            (is (= expected-output result)
                (str label " output mismatch"))))
        (testing (str label " - non-functions rejected by schema")
          (is (not (m/validate schema invalid-non-fn {:registry registry/default-malli-registry}))
              (str label " non-function should be rejected by schema")))))))

;; Multi-arity tests from fixtures
(deftest =>-multi-arity-schema-test
  (testing "Multi-arity s/=> schemas produce correct Malli :function forms"
    (doseq [[label schema-form & _] multi-arity-fixtures]
      (let [schema (eval-in-test schema-form)]
        (testing (str label " - produces valid Malli schema")
          (is (some? (m/schema schema))
              (str label " should produce valid Malli schema"))
          (is (= :function (first (m/form schema)))
              (str label " should be a :function schema")))))))

;; Non-function rejection from fixtures
(deftest =>-fixture-non-functions-rejected-test
  (testing "All fixture schemas reject their non-function values"
    (doseq [[label schema-form _ _ _ invalid-non-fn] single-arity-fixtures]
      (let [schema (eval-in-test schema-form)]
        (testing (str label " rejects " invalid-non-fn)
          (is (not (m/validate schema invalid-non-fn {:registry registry/default-malli-registry}))
              (str label " should reject " (pr-str invalid-non-fn))))))))