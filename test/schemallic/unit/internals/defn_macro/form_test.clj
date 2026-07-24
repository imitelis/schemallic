(ns schemallic.unit.internals.defn-macro.form-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.core :as s]
   [schemallic.internals.defn-macro.form :refer [arg-validation-form destructure-let-form
                                                 normalize-arities-form
                                                 return-validation-form schema->malli-form]]
   [schemallic.unit.internals.aux.defn-macro.form :refer [assert-keys-in-form
                                                          contains-node?]]))

(deftest normalize-arities-form-test
  (testing "basic behavior"
    (is (= [['[a b] '(+ a b)]]
           (normalize-arities-form '([a b] (+ a b)))))
    (is (= ['([a] (inc a))
            '([a b] (+ a b))]
           (normalize-arities-form '("doc" ([a] (inc a)) ([a b] (+ a b)))))))

  (testing "edge cases"
    (is (= [] (normalize-arities-form [])))
    (is (= [["docstring only"]]
           (normalize-arities-form ["docstring only"])))
    (is (= [['[x] 'x]]
           (normalize-arities-form '("doc" [x] x))))))

(deftest schema->malli-form-test
  (testing "conversion pipeline always present"
    (doseq [schema [s/Int :string {:map "schema"} '[vector-schema] 'CustomType nil {} []]]
      (testing (str "schema: " schema)
        (let [result (schema->malli-form schema)]
          (is (seq? result))
          (is (= schema (second result)))
          (is (contains-node? result 'schemallic.protocol/convert))))))

  (testing "complex schema expressions preserved"
    (doseq [schema ['(s/maybe {:a s/Int})
                    '(s/maybe (s/enum :a :b))
                    'my.custom.schemas/UserProfile]]
      (is (= schema (second (schema->malli-form schema)))))))

(deftest arg-validation-form-test
  (let [form (arg-validation-form {:sym 'x :schema 'MySchema})]
    (testing "basic structure"
      (is (= 'clojure.core/when-not (first form)))
      (doseq [sym ['malli.core/validate 'throw 'clojure.core/ex-info]]
        (is (contains-node? form sym))))

    (testing "argument usage"
      (doseq [sym ['x 'MySchema]]
        (is (contains-node? form sym))))

    (testing "error metadata"
      (assert-keys-in-form form [:argument :value :expected-type :malli-schema :explanation]))))

(deftest arg-validation-form-edge-cases-test
  (doseq [[sym schema] [['complex-arg '{:user {:id s/Int}}]
                        ['user 'my.schemas/UserType]
                        ['callback '(fn [x] x)]
                        ['items '[{:id s/Int}]]
                        ['kebab-case-arg 's/Str]
                        ['*dynamic-var* 's/Int]
                        ['nil-arg nil]]]
    (testing (str "arg: " sym)
      (let [form (arg-validation-form {:sym sym :schema schema})]
        (is (contains-node? form sym))))))

(deftest return-validation-form-test
  (let [form (return-validation-form 'my-fn 'MySchema '((inc 2)))]
    (testing "basic structure"
      (is (= 'clojure.core/let (first form)))
      (doseq [sym ['malli.core/validate 'if 'throw 'clojure.core/ex-info]]
        (is (contains-node? form sym))))
    (testing "error metadata"
      (assert-keys-in-form form [:function :value :expected-type :malli-schema :explanation]))))

(deftest return-validation-form-edge-cases-test
  (testing "various schemas"
    (doseq [schema ['s/Int '{:result {:status s/Keyword}} '[s/Str] nil]]
      (testing (str "schema: " schema)
        (is (seq? (return-validation-form 'f schema '(42)))))))

  (testing "multiple body expressions preserved"
    (let [form (return-validation-form 'multi-body 's/Int
                                       '((println "log") (inc 1) (+ 2 3)))]
      (doseq [sym ['println 'inc '+]]
        (is (contains-node? form sym)))))

  (testing "function name included in error"
    (let [form (return-validation-form 'test-fn 'TestType '((compute)))]
      (doseq [sym ['test-fn 'TestType]]
        (is (contains-node? form sym))))))

(deftest arg-validation-form-destructuring-test
  (testing "destructuring spec with temp-sym"
    (let [form (arg-validation-form {:destructuring '{:keys [a b]}
                                     :temp-sym 'arg__123
                                     :schema '{:a s/Int :b s/Str}})]
      (testing "uses temp-sym for validation, not destructuring form"
        (is (contains-node? form 'arg__123))
        (is (not (contains-node? form '{:keys [a b]}))))
      (testing "still has malli validate structure"
        (is (contains-node? form 'malli.core/validate))
        (is (contains-node? form 'throw)))))

  (testing "simple spec with :sym"
    (let [form (arg-validation-form {:sym 'x :schema 's/Int})]
      (is (contains-node? form 'x))
      (is (not (contains-node? form :temp-sym))))))

(deftest destructure-let-form-test
  (testing "wraps body when destructured args present"
    (let [specs [{:sym 'x :schema 's/Int}
                 {:destructuring '{:keys [a]} :temp-sym 'arg__1 :schema '{:a s/Int}}]
          body '((+ x a))]
      (let [form (destructure-let-form specs body)
            inner (first form)]
        (is (= 'clojure.core/let (first inner)))
        (is (vector? (second inner)) "should have binding vector"))))

  (testing "returns body unchanged when no destructured args"
    (let [specs [{:sym 'x :schema 's/Int} {:sym 'y :schema 's/Str}]
          body '((str x y))]
      (is (= body (destructure-let-form specs body)))))

  (testing "returns body unchanged when specs empty"
    (let [body '((+ 1 2))]
      (is (= body (destructure-let-form [] body)))))

  (testing "binding vector contains destructuring form and temp-sym"
    (let [specs [{:destructuring '{:keys [a b]}
                  :temp-sym 'arg__42
                  :schema '{:a s/Int :b s/Str}}]
          body '((str a b))]
      (let [form (destructure-let-form specs body)
            inner (first form)
            bindings (second inner)]
        (is (vector? bindings))
        (is (= '{:keys [a b]} (first bindings)))
        (is (= 'arg__42 (second bindings))))))

  (testing "multiple destructured specs create multiple bindings"
    (let [specs [{:destructuring '{:keys [a]} :temp-sym 'arg__1 :schema '{:a s/Int}}
                 {:destructuring '[x y] :temp-sym 'arg__2 :schema '[s/Int s/Int]}]
          body '((+ a x y))]
      (let [form (destructure-let-form specs body)
            inner (first form)
            bindings (second inner)]
        (is (= 4 (count bindings)) "should have 4 elements: 2 destructured-form/temp-sym pairs")))))
