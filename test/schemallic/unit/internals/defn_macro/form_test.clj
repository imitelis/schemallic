(ns schemallic.unit.internals.defn-macro.form-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.core :as s]
   [schemallic.internals.defn-macro.form :refer
    [arg-validation-form normalize-arities-form return-validation-form
     schema->malli-form]]
   [schemallic.unit.internals.aux.defn-macro.form :refer [contains-node?]]))

(deftest normalize-arities-form-test
  (testing "basic behavior"
    (is (= [['[a b] '(+ a b)]]
           (normalize-arities-form
            '([a b] (+ a b)))))

    (is (= ['([a] (inc a))
            '([a b] (+ a b))]
           (normalize-arities-form
            '("doc"
              ([a] (inc a))
              ([a b] (+ a b)))))))

  (testing "edge cases"
    (is (= [] (normalize-arities-form [])))

    (is (= [["docstring only"]]
           (normalize-arities-form ["docstring only"])))

    (is (= [['[x] 'x]]
           (normalize-arities-form '("doc" [x] x))))))

(deftest schema->malli-form-test
  (testing "conversion pipeline always present"
    (doseq [schema [s/Int :string {:map "schema"} '[vector-schema] 'CustomType nil {} []]]
      (let [result (schema->malli-form schema)]
        (is (seq? result))
        (is (= schema (second result)))
        (is (contains-node? result 'schemallic.converter.core/schema->malli))
        (is (contains-node? result 'schemallic.transform.malli/primitives->malli)))))

  (testing "complex schema expressions preserved"
    (doseq [schema ['(s/maybe {:a s/Int})
                    '(s/maybe (s/enum :a :b))
                    'my.custom.schemas/UserProfile]]
      (is (= schema (second (schema->malli-form schema)))))))

(deftest arg-validation-form-test
  (let [form (arg-validation-form {:name 'x :type 'MySchema})]

    (testing "basic structure"
      (is (= 'clojure.core/when-not (first form)))
      (is (contains-node? form 'malli.core/validate))
      (is (contains-node? form 'throw))
      (is (contains-node? form 'clojure.core/ex-info)))

    (testing "argument usage"
      (is (contains-node? form 'x))
      (is (contains-node? form 'MySchema)))

    (testing "error metadata"
      (doseq [k [:argument :value :expected-type :malli-schema :explanation]]
        (is (contains-node? form k))))))

(deftest arg-validation-form-edge-cases-test
  (doseq [[name type] [['complex-arg '{:user {:id s/Int}}]
                       ['user 'my.schemas/UserType]
                       ['callback '(fn [x] x)]
                       ['items '[{:id s/Int}]]
                       ['kebab-case-arg 's/Str]
                       ['*dynamic-var* 's/Int]
                       ['nil-arg nil]]]
    (let [form (arg-validation-form {:name name :type type})]
      (is (contains-node? form name)))))

(deftest return-validation-form-test
  (let [form (return-validation-form 'my-fn 'MySchema '((inc 2)))]

    (testing "basic structure"
      (is (= 'clojure.core/let (first form)))
      (is (contains-node? form 'malli.core/validate))
      (is (contains-node? form 'if))
      (is (contains-node? form 'throw))
      (is (contains-node? form 'clojure.core/ex-info)))

    (testing "error metadata"
      (doseq [k [:function :value :expected-type :malli-schema :explanation]]
        (is (contains-node? form k))))))

(deftest return-validation-form-edge-cases-test
  (testing "various schemas"
    (doseq [schema ['s/Int
                    '{:result {:status s/Keyword}}
                    '[s/Str]
                    nil]]
      (is (seq? (return-validation-form 'f schema '(42))))))

  (testing "multiple body expressions preserved"
    (let [form (return-validation-form 'multi-body 's/Int
                                       '((println "log") (inc 1) (+ 2 3)))]
      (doseq [sym ['println 'inc '+]]
        (is (contains-node? form sym)))))

  (testing "function name included in error"
    (let [form (return-validation-form 'test-fn 'TestType '((compute)))]
      (is (contains-node? form 'test-fn))
      (is (contains-node? form 'TestType)))))