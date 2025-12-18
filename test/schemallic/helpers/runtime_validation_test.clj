(ns schemallic.helpers.runtime-validation-test
  (:require [clojure.test :refer [deftest is testing]]
            [schemallic.helpers.runtime-validation :refer [arg-validation-form
                                                           convert-to-malli
                                                           parse-args
                                                           parse-return-type
                                                           return-validation-form]]))

(deftest parse-args-test
  (testing "Empty argument vector"
    (is (= [] (parse-args []))))

  (testing "Single typed argument"
    (is (= [{:name 'x :type 's/Int}]
           (parse-args '[x :- s/Int]))))

  (testing "Multiple typed arguments"
    (is (= [{:name 'x :type 's/Int}
            {:name 'y :type 's/Str}]
           (parse-args '[x :- s/Int y :- s/Str]))))

  (testing "Complex type annotations"
    (is (= [{:name 'user :type '{:id s/Int :name s/Str}}
            {:name 'count :type 's/Int}]
           (parse-args '[user :- {:id s/Int :name s/Str} count :- s/Int]))))

  (testing "Nested collection types"
    (is (= [{:name 'items :type '[s/Str]}
            {:name 'scores :type '{s/Keyword s/Int}}]
           (parse-args '[items :- [s/Str] scores :- {s/Keyword s/Int}]))))

  (testing "Invalid argument vectors - incomplete triplets"
    (is (= [] (parse-args '[x])))
    (is (= [] (parse-args '[x :-])))
    (is (= [{:name 'x :type 's/Int}]
           (parse-args '[x :- s/Int y])))
    (is (= [{:name 'x :type 's/Int}]
           (parse-args '[x :- s/Int y :-]))))

  (testing "Malformed arrows - skips invalid entries"
    (is (= [{:name 'y :type 's/Str}]
           (parse-args '[x -> s/Int y :- s/Str])))
    (is (= [{:name 'z :type 's/Bool}]
           (parse-args '[x s/Int y -> s/Str z :- s/Bool]))))

  (testing "Mixed valid and invalid patterns"
    (is (= [{:name 'a :type 's/Int}
            {:name 'd :type 's/Bool}]
           (parse-args '[a :- s/Int b c d :- s/Bool]))))

  (testing "Namespace-qualified types"
    (is (= [{:name 'config :type 'my.ns/Config}]
           (parse-args '[config :- my.ns/Config]))))

  (testing "Keyword and symbol names"
    (is (= [{:name 'some-var :type 's/Str}
            {:name 'other_var :type 's/Int}]
           (parse-args '[some-var :- s/Str other_var :- s/Int])))))

(deftest parse-return-type-test
  (testing "Extracts return type when :- is present"
    (is (= [:int '([a :- :int] (+ a 1))]
           (parse-return-type '(:- :int [a :- :int] (+ a 1))))))

  (testing "Returns nil return type when :- is absent"
    (is (= [nil '([a :- :int] (+ a 1))]
           (parse-return-type '([a :- :int] (+ a 1))))))

  (testing "Handles empty args"
    (is (= [nil '()]
           (parse-return-type '()))))

  (testing "Handles single-element args"
    (is (= [nil '(:-)]
           (parse-return-type '(:-)))))

  (testing "Ignores :- when not in first position"
    (is (= [nil '([:- :int] (+ 1 2))]
           (parse-return-type '([:- :int] (+ 1 2))))))

  (testing "Preserves original args when no return type is present"
    (let [args '([x y] (* x y))]
      (is (= [nil args]
             (parse-return-type args))))))

(deftest convert-to-malli-test
  (testing "Always returns a conversion form when schema is not detected as Malli"
    (let [schema [:map [:a :int]]
          result (convert-to-malli schema)]
      (is (seq? result))
      (is (= 'clojure.core/-> (first result)))
      (is (= schema (second result)))))

  (testing "Conversion form includes schema->malli and unwrap-primitives"
    (let [schema 'MySchema
          result (convert-to-malli schema)]
      (is (some #{'schemallic.converter.core/schema->malli} result))
      (is (some #{'schemallic.interop.malli/unwrap-primitives} result))))

  (testing "Preserves complex schema expressions without evaluation"
    (let [schema '(s/maybe {:a s/Int})
          result (convert-to-malli schema)]
      (is (= schema (second result)))
      (is (seq? result))))

  (testing "Does not eagerly evaluate undefined schemas"
    (let [schema 'NotYetDefinedSchema
          result (convert-to-malli schema)]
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
    (let [form (return-validation-form 'my-fn 'MySchema '((+ 1 2)))]
      (is (seq? form))
      (is (= 'clojure.core/let (first form)))))

  (testing "Introduces a gensymmed result binding"
    (let [form (return-validation-form 'my-fn 'MySchema '((+ 1 2)))
          bindings (second form)]
      (is (vector? bindings))
      (is (= 2 (count bindings)))))

  (testing "Validates result using m/validate"
    (let [form (return-validation-form 'my-fn 'MySchema '((+ 1 2)))]
      (is (some #(= 'malli.core/validate %) (tree-seq coll? seq form)))))

  (testing "Returns result on successful validation"
    (let [form (return-validation-form 'my-fn 'MySchema '((+ 1 2)))]
      (is (some #(= 'if %) (tree-seq coll? seq form)))))

  (testing "Throws ex-info on validation failure"
    (let [form (return-validation-form 'my-fn 'MySchema '((+ 1 2)))]
      (is (some #(= 'throw %) (tree-seq coll? seq form)))
      (is (some #(= 'clojure.core/ex-info %) (tree-seq coll? seq form)))))

  (testing "Error metadata contains expected keys"
    (let [form (return-validation-form 'my-fn 'MySchema '((+ 1 2)))
          nodes (set (tree-seq coll? seq form))]
      (is (contains? nodes :function))
      (is (contains? nodes :value))
      (is (contains? nodes :expected-type))
      (is (contains? nodes :malli-schema))
      (is (contains? nodes :explanation)))))
