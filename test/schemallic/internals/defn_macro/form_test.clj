(ns schemallic.internals.defn-macro.form-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.core :as s]
   [schemallic.internals.defn-macro.form :refer [arg-validation-form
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

(deftest normalize-arities-form-edge-cases-test
  (testing "Empty forms edge case"
    (is (= [] (normalize-arities-form []))
        "Empty forms should return empty vector"))

  (testing "Single arity with docstring and multiple body expressions"
    (let [forms '("A documented function" [x y] (println "debug") (+ x y))]
      (is (= [['[x y] '(println "debug") '(+ x y)]]
             (normalize-arities-form forms))
          "Should remove docstring and wrap remaining forms")))

  (testing "Multi-arity with docstring and complex arities"
    (let [forms '("Multi-arity function"
                  ([x] (inc x))
                  ([x y] (+ x y))
                  ([x y & more] (apply + x y more)))]
      (is (= ['([x] (inc x))
              '([x y] (+ x y))
              '([x y & more] (apply + x y more))]
             (normalize-arities-form forms))
          "Should remove docstring and return arity lists")))

  (testing "Edge case: docstring only"
    (is (= [["docstring only"]]
           (normalize-arities-form ["docstring only"]))
        "Single docstring should be wrapped"))

  (testing "Edge case: mixed list and vector forms"
    (let [forms '([single-arity] (body) [another-vec] (more-body))]
      (is (= [forms] (normalize-arities-form forms))
          "Mixed forms should be wrapped as single arity")))

  (testing "Complex nested structures in bodies"
    (let [forms '("Complex function"
                  ([data]
                   (let [processed (process data)]
                     (if (valid? processed)
                       processed
                       (throw (ex-info "Invalid" {}))))))]
      (is (= ['([data]
                (let [processed (process data)]
                  (if (valid? processed)
                    processed
                    (throw (ex-info "Invalid" {})))))]
             (normalize-arities-form forms)))))

  (testing "Edge case: no docstring but starts with string literal in body"
    (let [forms '([x] "not a docstring" (str x))]
      (is (= [forms] (normalize-arities-form forms))
          "String in body should not be treated as docstring")))

  (testing "Variadic arguments in multi-arity"
    (let [forms '("Variadic function"
                  ([] (default-behavior))
                  ([x & xs] (process-all x xs)))]
      (is (= ['([] (default-behavior))
              '([x & xs] (process-all x xs))]
             (normalize-arities-form forms)))))

  (testing "Empty arity list edge case"
    (let [forms '("Empty arity" ([]))]
      (is (= ['([])] (normalize-arities-form forms)))))

  (testing "Single expression body"
    (let [forms '("Single expr" [x] x)]
      (is (= [['[x] 'x]] (normalize-arities-form forms))))))

(deftest schema->malli-form-test
  (testing "Always returns a conversion form when schema is not detected as Malli"
    (let [schema [:map [:a :int]]
          result (schema->malli-form schema)]
      (is (seq? result))
      (is (= 'clojure.core/-> (first result)))
      (is (= schema (second result)))))

  (testing "Conversion form includes schema->malli and primitives->malli"
    (let [schema 'MySchema
          result (schema->malli-form schema)]
      (is (some #{'schemallic.converter.core/schema->malli} result))
      (is (some #{'schemallic.transformers.malli/primitives->malli} result))))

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

(deftest schema->malli-form-edge-cases-test
  (testing "Complex nested schema structures"
    (let [schema {:user {:profile {:settings {:theme :string}}}}
          result (schema->malli-form schema)]
      (is (= schema (second result)))
      (is (seq? result))))

  (testing "Schema with function calls"
    (let [schema '(s/maybe (s/enum :a :b :c))
          result (schema->malli-form schema)]
      (is (= schema (second result)))))

  (testing "Vector schemas with nested elements"
    (let [schema '[{:id s/Int} s/Str #{s/Keyword}]
          result (schema->malli-form schema)]
      (is (= schema (second result)))))

  (testing "Nil and empty schemas"
    (is (= 'nil (second (schema->malli-form nil))))
    (is (= {} (second (schema->malli-form {}))))
    (is (= [] (second (schema->malli-form [])))))

  (testing "Qualified schema symbols"
    (let [schema 'my.custom.schemas/UserProfile
          result (schema->malli-form schema)]
      (is (= schema (second result)))))

  (testing "Schema with metadata"
    (let [schema (with-meta {:id :int} {:doc "A schema with metadata"})
          result (schema->malli-form schema)]
      (is (= schema (second result)))))

  (testing "Conversion pipeline is always present"
    (let [schemas [s/Int :string {:map "schema"} '[vector-schema] 'CustomType]]
      (doseq [schema schemas]
        (let [result (schema->malli-form schema)]
          (is (some #{'schemallic.converter.core/schema->malli} (flatten result)))
          (is (some #{'schemallic.transformers.malli/primitives->malli} (flatten result))))))))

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

(deftest arg-validation-form-edge-cases-test
  (testing "Complex argument names and types"
    (let [form (arg-validation-form {:name 'complex-arg :type '{:user {:id s/Int :profile {:name s/Str}}}})]
      (is (seq? form))
      (is (some #(= 'complex-arg %) (tree-seq coll? seq form)))))

  (testing "Qualified type names"
    (let [form (arg-validation-form {:name 'user :type 'my.schemas/UserType})]
      (is (some #(= 'my.schemas/UserType %) (tree-seq coll? seq form)))))

  (testing "Function type schemas"
    (let [form (arg-validation-form {:name 'callback :type '(fn [x] x)})]
      (is (some #(= 'callback %) (tree-seq coll? seq form)))))

  (testing "Vector and collection type schemas"
    (let [form (arg-validation-form {:name 'items :type '[{:id s/Int}]})]
      (is (some #(= 'items %) (tree-seq coll? seq form)))))

  (testing "Argument names with special characters"
    (let [form (arg-validation-form {:name 'kebab-case-arg :type 's/Str})]
      (is (some #(= 'kebab-case-arg %) (tree-seq coll? seq form))))

    (let [form (arg-validation-form {:name '*dynamic-var* :type 's/Int})]
      (is (some #(= '*dynamic-var* %) (tree-seq coll? seq form)))))

  (testing "Error message structure contains all required elements"
    (let [form (arg-validation-form {:name 'test-arg :type 'TestSchema})
          nodes (set (tree-seq coll? seq form))]
      (is (contains? nodes "Argument validation failed: "))
      (is (contains? nodes " is not a valid "))
      (is (contains? nodes 'test-arg))
      (is (contains? nodes 'TestSchema))))

  (testing "Nil type schema"
    (let [form (arg-validation-form {:name 'nil-arg :type nil})]
      (is (some #(= 'nil-arg %) (tree-seq coll? seq form)))))

  (testing "Nested validation calls are generated correctly"
    (let [form (arg-validation-form {:name 'x :type 'Schema})
          validation-calls (filter #(and (seq? %) (= 'malli.core/validate (first %)))
                                   (tree-seq coll? seq form))]
      (is (= 1 (count validation-calls)) "Should have exactly one validation call"))))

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

(deftest return-validation-form-edge-cases-test
  (testing "Complex return type schemas"
    (let [form (return-validation-form 'complex-fn '{:result {:status s/Keyword :data [s/Any]}} '((complex-computation)))]
      (is (some #(= 'complex-fn %) (tree-seq coll? seq form)))))

  (testing "Multiple body expressions"
    (let [form (return-validation-form 'multi-body 's/Int '((println "logging") (inc 1) (+ 2 3)))
          body-exprs (filter #(contains? #{'println 'inc '+} %) (tree-seq coll? seq form))]
      (is (>= (count body-exprs) 3) "Should preserve all body expressions")))

  (testing "Qualified function names"
    (let [form (return-validation-form 'my.ns/qualified-fn 's/Str '("result"))]
      (is (some #(= 'my.ns/qualified-fn %) (tree-seq coll? seq form)))))

  (testing "Function type return schemas"
    (let [form (return-validation-form 'fn-returner '(fn [x] (str x)) '((fn [y] (str "hello " y))))]
      (is (seq? form))))

  (testing "Nil return type"
    (let [form (return-validation-form 'nil-fn nil '(nil))]
      (is (some #(= 'nil %) (tree-seq coll? seq form)))))

  (testing "Vector and collection return types"
    (let [form (return-validation-form 'vec-fn '[s/Str] '(["hello" "world"]))]
      (is (some #(= '[s/Str] %) (tree-seq coll? seq form)))))

  (testing "Error message structure for return validation"
    (let [form (return-validation-form 'test-fn 'TestType '((compute-result)))
          nodes (set (tree-seq coll? seq form))]
      (is (contains? nodes "Return value validation failed: function "))
      (is (contains? nodes " returned "))
      (is (contains? nodes " but expected "))
      (is (contains? nodes 'test-fn))
      (is (contains? nodes 'TestType))))

  (testing "Complex nested body expressions"
    (let [form (return-validation-form 'nested-fn 's/Bool
                                       '((let [x (compute-x)]
                                           (if (valid? x)
                                             (process x)
                                             (default-value)))))]
      (is (some #(and (seq? %) (= 'let (first %))) (tree-seq coll? seq form)))))

  (testing "Empty body edge case"
    (let [form (return-validation-form 'empty-fn 's/Any '())]
      (is (seq? form))))

  (testing "Single expression body"
    (let [form (return-validation-form 'simple-fn 's/Int '(42))]
      (is (some #(= 42 %) (tree-seq coll? seq form))))))