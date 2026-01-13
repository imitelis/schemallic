(ns schemallic.helpers.def-expand-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.core :as s]
   [schemallic.helpers.def-expand :refer [schema-def-expansion
                                          validated-var-expansion]]))

(deftest validated-var-expansion-test
  (testing "validated-var-expansion produces correct def form"
    (let [name 'x
          schema 's/Int
          value 42
          form (validated-var-expansion name schema value)]

      (testing "Form should be a list (seq)"
        (is (seq? form)))

      (testing "Form starts with let"
        (is (= 'clojure.core/let (first form))))

      (testing "Contains validation logic"
        (is (some #(and (seq? %) (= 'clojure.core/when-not (first %))) (tree-seq seq? seq form))))

      (testing "Def form has the correct name"
        (let [def-form (last form)
              def-name (second def-form)]
          (is (= 'def (first def-form)))
          (is (= name (if (symbol? def-name) def-name (symbol (name def-name)))))))

      (testing "Def symbol has schemallic metadata"
        (let [def-form (last form)
              def-name (second def-form)
              meta-map (meta def-name)]
          (is (some? meta-map) "Metadata map should exist")
          (is (contains? meta-map :schemallic/validated-var))
          (is (contains? meta-map :schemallic/schema)))))))

(deftest schema-def-expansion-test
  (testing "Schema-def-expansion works correctly"
    (let [name 'my-test-schema
          schema s/Str
          form (schema-def-expansion name schema)]

      (testing "Form structure is reasonable"
        (is (seq? form) "Should return a form")
        (is (some #(and (seq? %) (= 'def (first %)))
                  (tree-seq seq? seq form))
            "Should contain a def somewhere in the expansion"))

      (testing "Expansion creates working schema definition"
        (binding [*ns* *ns*]
          (eval `(do
                   (require '[schema.core :as ~'s])
                   (require '[malli.core :as ~'m])
                   (require '[schemallic.converter.core :refer [~'schema->malli]])
                   (require '[schemallic.helpers.schema-registry])
                   (require '[schemallic.helpers.schema-clopen])
                   ~form)))

        (is (some? (resolve name)) "Schema variable should be created")

        (let [actual-value (var-get (resolve name))]
          (is (some? actual-value) "Schema should have some value"))))))