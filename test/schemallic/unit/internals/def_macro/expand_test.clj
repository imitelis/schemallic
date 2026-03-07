(ns schemallic.unit.internals.def-macro.expand-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.core :as s]
   [schemallic.internals.def-macro.expand :refer [regular-def-expansion
                                                  schema-def-expansion
                                                  validated-var-expansion]]))

(deftest validated-var-expansion-test
  (testing "validated-var-expansion produces correct def form"
    (let [var-sym 'x
          schema 's/Int
          value 42
          form (validated-var-expansion var-sym schema value)]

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
          (is (= var-sym def-name))))

      (testing "Def symbol has schemallic metadata"
        (let [def-form (last form)
              def-name (second def-form)
              meta-map (meta def-name)]
          (is (some? meta-map) "Metadata map should exist")
          (is (contains? meta-map :schemallic/validated-var))
          (is (contains? meta-map :schemallic/schema))))))

  (testing "validated-var-expansion with docstring"
    (let [name 'y
          schema 's/Int
          docstring "validated int"
          value 10
          form (validated-var-expansion name schema docstring value)]

      (testing "Docstring metadata is attached"
        (let [def-form (last form)
              def-name (second def-form)
              meta-map (meta def-name)]
          (is (= docstring (:doc meta-map)))))

      (testing "Docstring is emitted in def form"
        (let [def-form (last form)]
          (is (= docstring (nth def-form 2)))))

      (testing "Expansion evaluates correctly"
        (binding [*ns* *ns*]
          (eval `(do
                   (require '[schema.core :as ~'s])
                   (require '[malli.core :as ~'m])
                   (require '[schemallic.converter.core :refer [~'schema->malli]])
                   (require '[schemallic.internals.def-macro.error :refer [~'format-validation-error]])
                   ~form)))

        (is (= 10 (var-get (resolve name)))))))

  (testing "validated-var-expansion throws on invalid value"
    (let [name 'z
          schema 's/Int
          value "not-an-int"
          form (validated-var-expansion name schema value)]

      (binding [*ns* *ns*]
        (is (thrown-with-msg?
             clojure.lang.ExceptionInfo
             #"Schema validation failed"
             (eval `(do
                      (require '[schema.core :as ~'s])
                      (require '[malli.core :as ~'m])
                      (require '[schemallic.converter.core :refer [~'schema->malli]])
                      (require '[schemallic.internals.def-macro.error :refer [~'format-validation-error]])
                      ~form))))))))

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
                   (require '[schemallic.internals.def-macro.registry])
                   (require '[schemallic.internals.def-macro.clopen])
                   ~form)))

        (is (some? (resolve name)) "Schema variable should be created")

        (let [actual-value (var-get (resolve name))]
          (is (some? actual-value) "Schema should have some value")))))

  (testing "Schema-def-expansion with docstring via with-meta"
    (let [name 'my-documented-schema
          docstring "A well-documented schema"
          schema-with-meta `(with-meta {:id s/Int :name s/Str} {:doc ~docstring})
          form (schema-def-expansion name schema-with-meta)]

      (testing "Form structure includes docstring handling"
        (is (seq? form) "Should return a form")
        (is (some #(and (seq? %) (= 'def (first %)))
                  (tree-seq seq? seq form))
            "Should contain a def somewhere in the expansion"))

      (testing "Expansion creates schema with accessible docstring"
        (binding [*ns* *ns*]
          (eval `(do
                   (require '[schema.core :as ~'s])
                   (require '[malli.core :as ~'m])
                   (require '[schemallic.converter.core :refer [~'schema->malli]])
                   (require '[schemallic.internals.def-macro.registry])
                   (require '[schemallic.internals.def-macro.clopen])
                   ~form)))

        (is (some? (resolve name)) "Schema variable should be created")

        (let [actual-value (var-get (resolve name))
              schema-meta (meta actual-value)]
          (is (some? actual-value) "Schema should have some value")
          (is (= docstring (:doc schema-meta)) "Schema metadata should include docstring")))))

  (testing "Schema-def-expansion with direct docstring parameter"
    (let [name 'my-direct-doc-schema
          docstring "Direct docstring parameter"
          schema {:id s/Int :name s/Str}
          form (schema-def-expansion name docstring schema)]

      (testing "Form structure handles direct docstring"
        (is (seq? form) "Should return a form")
        (is (some #(and (seq? %) (= 'def (first %)))
                  (tree-seq seq? seq form))
            "Should contain a def somewhere in the expansion"))

      (testing "Expansion creates schema with direct docstring in var metadata"
        (binding [*ns* *ns*]
          (eval `(do
                   (require '[schema.core :as ~'s])
                   (require '[malli.core :as ~'m])
                   (require '[schemallic.converter.core :refer [~'schema->malli]])
                   (require '[schemallic.internals.def-macro.registry])
                   (require '[schemallic.internals.def-macro.clopen])
                   ~form)))

        (is (some? (resolve name)) "Schema variable should be created")

        (let [schema-var (resolve name)]
          (is (= docstring (-> schema-var meta :doc)) "Var metadata should include docstring"))))))

(deftest regular-def-expansion-test
  (testing "regular-def-expansion without docstring"
    (let [name 'my-var
          value 42
          form (regular-def-expansion name value)]

      (testing "Form is a def"
        (is (seq? form))
        (is (= 'def (first form))))

      (testing "Def name is correct"
        (is (= name (second form))))

      (testing "Def value is correct"
        (is (= value (nth form 2))))))

  (testing "regular-def-expansion with docstring"
    (let [name 'my-var
          docstring "my docstring"
          value 42
          form (regular-def-expansion name docstring value)]

      (testing "Form is a def"
        (is (seq? form))
        (is (= 'def (first form))))

      (testing "Def name has doc metadata"
        (let [def-name (second form)
              meta-map (meta def-name)]
          (is (some? meta-map))
          (is (= docstring (:doc meta-map)))))

      (testing "Docstring is emitted in the def form"
        (is (= docstring (nth form 2))))

      (testing "Def value is correct"
        (is (= value (nth form 3)))))))

(deftest edge-cases-and-error-conditions-test
  (testing "validated-var-expansion with nil docstring"
    (let [name 'nil-doc-var
          schema 's/Str
          value "test"
          form (validated-var-expansion name schema nil value)]

      (testing "Nil docstring doesn't break expansion"
        (is (seq? form)))

      (testing "Metadata doc is nil"
        (let [def-form (last form)
              def-name (second def-form)
              meta-map (meta def-name)]
          (is (nil? (:doc meta-map)))))

      (testing "No docstring emitted in def form when nil"
        (let [def-form (last form)]
          (is (= value (nth def-form 2)) "Value should be directly after symbol when no docstring")))))

  (testing "schema-def-expansion with nil docstring"
    (let [name 'nil-doc-schema
          schema {:test s/Int}
          form (schema-def-expansion name nil schema)]

      (testing "Nil docstring doesn't break schema expansion"
        (is (seq? form)))

      (testing "Schema expansion works with nil docstring"
        (binding [*ns* *ns*]
          (eval `(do
                   (require '[schema.core :as ~'s])
                   (require '[malli.core :as ~'m])
                   (require '[schemallic.converter.core :refer [~'schema->malli]])
                   (require '[schemallic.internals.def-macro.registry])
                   (require '[schemallic.internals.def-macro.clopen])
                   ~form)))

        (is (some? (resolve name))))))

  (testing "regular-def-expansion with nil docstring"
    (let [name 'nil-doc-regular
          value "regular value"
          form (regular-def-expansion name nil value)]

      (testing "Nil docstring normalizes correctly"
        (is (seq? form))
        (is (= 'def (first form))))

      (testing "No docstring metadata when nil"
        (let [def-name (second form)
              meta-map (meta def-name)]
          (is (or (nil? meta-map) (nil? (:doc meta-map))))))

      (testing "Value is in correct position when no docstring"
        (is (= value (nth form 2))))))

  (testing "validated-var-expansion with complex schemas"
    (let [name 'complex-schema-var
          schema '{:user {:id s/Int :name s/Str} :metadata s/Any}
          value {:user {:id 1 :name "test"} :metadata {:created "2025-01-01"}}
          form (validated-var-expansion name schema value)]

      (testing "Complex schema expansion works"
        (is (seq? form)))

      (testing "Complex validation logic is present"
        (is (some #(and (seq? %) (= 'clojure.core/when-not (first %)))
                  (tree-seq seq? seq form))))))

  (testing "metadata preservation in schema-def-expansion"
    (let [name 'meta-preserving-schema
          schema-with-custom-meta (with-meta {:id s/Int} {:custom-key "custom-value"})
          form (schema-def-expansion name schema-with-custom-meta)]

      (testing "Form handles metadata preservation"
        (is (seq? form))
        (is (some #(and (seq? %) (= 'clojure.core/when (first %)))
                  (tree-seq seq? seq form)) "Should have metadata preservation logic")))))