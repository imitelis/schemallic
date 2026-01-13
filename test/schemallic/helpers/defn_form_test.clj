(ns schemallic.helpers.defn-form-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.helpers.defn-form :refer [arg-validation-form
                                         normalize-arities-form
                                         return-validation-form
                                         schema->malli-form]]))

(deftest normalize-arities-form-test
  (testing "Single-arity function forms"
    (let [forms ['[a b] '(+ a b)]]
      (is (= (normalize-arities-form forms)
             [forms])
          "Single arity should be wrapped in a vector")))

  (testing "Multi-arity function forms"
    (let [forms '([a] (inc a)
                      [a b] (+ a b))]
      (is (= (normalize-arities-form forms)
             [forms])
          "Multi-arity should be wrapped in a vector")))

  (testing "Empty forms"
    (is (= (normalize-arities-form [])
           [])
        "Empty forms should return empty vector")))

(deftest schema->malli-form-test
  (testing "Always returns a conversion form when schema is not detected as Malli"
    (let [schema [:map [:a :int]]
          result (schema->malli-form schema)]
      (is (seq? result))
      (is (= 'clojure.core/-> (first result)))
      (is (= schema (second result)))))

  (testing "Conversion form includes schema->malli and unwrap-primitives"
    (let [schema 'MySchema
          result (schema->malli-form schema)]
      (is (some #{'schemallic.converter.core/schema->malli} result))
      (is (some #{'schemallic.interop.malli/unwrap-primitives} result))))

  (testing "Preserves complex schema expressions without evaluation"
    (let [schema '(s/maybe {:a s/Int})
          result (schema->malli-form schema)]
      (is (= schema (second result)))
      (is (seq? result))))

  (testing "Does not eagerly evaluate undefined schemas"
    (let [schema 'NotYetDefinedSchema
          result (schema->malli-form schema)]
      (is (seq? result))
      (is (= 'NotYetDefinedSchema (second result))))))

(deftest arg-validation-form-test
  (testing "Generates a when-not validation form"
    (let [form (arg-validation-form {:name 'x :type 'MySchema})]
      (is (seq? form))
      (is (= 'clojure.core/when-not (first form)))))

  (testing "Validation uses m/validate"
    (let [form (arg-validation-form {:name 'x :type 'MySchema})]
      (is (some #(= 'malli.core/validate %) (tree-seq coll? seq form)))))

  (testing "Validation checks argument symbol"
    (let [form (arg-validation-form {:name 'x :type 'MySchema})]
      (is (some #(= 'x %) (tree-seq coll? seq form)))))

  (testing "Throws ex-info on validation failure"
    (let [form (arg-validation-form {:name 'x :type 'MySchema})]
      (is (some #(= 'throw %) (tree-seq coll? seq form)))
      (is (some #(= 'clojure.core/ex-info %) (tree-seq coll? seq form)))))

  (testing "Error metadata contains expected keys"
    (let [form (arg-validation-form {:name 'x :type 'MySchema})
          nodes (set (tree-seq coll? seq form))]
      (is (contains? nodes :argument))
      (is (contains? nodes :value))
      (is (contains? nodes :expected-type))
      (is (contains? nodes :malli-schema))
      (is (contains? nodes :explanation)))))

(deftest return-validation-form-test
  (testing "Generates a let form wrapping the body"
    (let [form (return-validation-form 'my-fn 'MySchema '((inc 2)))]
      (is (seq? form))
      (is (= 'clojure.core/let (first form)))))

  (testing "Introduces a gensymmed result binding"
    (let [form (return-validation-form 'my-fn 'MySchema '((inc 2)))
          bindings (second form)]
      (is (vector? bindings))
      (is (= 2 (count bindings)))))

  (testing "Validates result using m/validate"
    (let [form (return-validation-form 'my-fn 'MySchema '((inc 2)))]
      (is (some #(= 'malli.core/validate %) (tree-seq coll? seq form)))))

  (testing "Returns result on successful validation"
    (let [form (return-validation-form 'my-fn 'MySchema '((inc 2)))]
      (is (some #(= 'if %) (tree-seq coll? seq form)))))

  (testing "Throws ex-info on validation failure"
    (let [form (return-validation-form 'my-fn 'MySchema '((inc 2)))]
      (is (some #(= 'throw %) (tree-seq coll? seq form)))
      (is (some #(= 'clojure.core/ex-info %) (tree-seq coll? seq form)))))

  (testing "Error metadata contains expected keys"
    (let [form (return-validation-form 'my-fn 'MySchema '((inc 2)))
          nodes (set (tree-seq coll? seq form))]
      (is (contains? nodes :function))
      (is (contains? nodes :value))
      (is (contains? nodes :expected-type))
      (is (contains? nodes :malli-schema))
      (is (contains? nodes :explanation)))))