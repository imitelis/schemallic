(ns schemallic.helpers.compile-validation-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.helpers.compile-validation :refer [check-custom check-mismatch
                                                  check-primitive
                                                  compile-error detect-arities
                                                  validate-output]])
  (:import
   [clojure.lang ExceptionInfo]
   [java.util Date]))

(deftest compile-error-test
  (testing "Basic compile error"
    (is (thrown-with-msg?
         ExceptionInfo
         #"Compile-time validation failed: function test-fn returns 42 but expects s/Str"
         (compile-error 'test-fn 42 's/Str))))

  (testing "Compile error with structure"
    (is (thrown-with-msg?
         ExceptionInfo
         #"expects s/Map \(map\)"
         (compile-error 'test-fn "string" 's/Map :structure "map"))))

  (testing "Compile error with allowed values"
    (is (thrown-with-msg?
         ExceptionInfo
         #"one of \[:red :green :blue\]"
         (compile-error 'test-fn :yellow 's/Enum :allowed-values [:red :green :blue]))))

  (testing "Compile error with parameter type"
    (is (thrown-with-msg?
         ExceptionInfo
         #"parameter type s/Int"
         (compile-error 'test-fn 'x 's/Str :parameter-type 's/Int))))

  (testing "Exception data contains expected keys"
    (try
      (compile-error 'test-fn 42 's/Str :structure "map")
      (catch ExceptionInfo e
        (let [data (ex-data e)]
          (is (= 'test-fn (:function data)))
          (is (= 42 (:return-value data)))
          (is (= 's/Str (:expected-type data)))
          (is (= "map" (:expected-structure data))))))))

(deftest check-primitive-test
  (testing "Valid primitive types"
    (is (nil? (check-primitive 'test-fn true 's/Bool)))
    (is (nil? (check-primitive 'test-fn "hello" 's/Str)))
    (is (nil? (check-primitive 'test-fn 42 's/Int)))
    (is (nil? (check-primitive 'test-fn 3.14 's/Num)))
    (is (nil? (check-primitive 'test-fn :keyword 's/Keyword)))
    (is (nil? (check-primitive 'test-fn 'symbol 's/Symbol)))
    (is (nil? (check-primitive 'test-fn (random-uuid) 's/Uuid)))
    (is (nil? (check-primitive 'test-fn (Date.) 's/Inst)))
    (is (nil? (check-primitive 'test-fn "anything" 's/Any))))

  (testing "Invalid primitive types throw errors"
    (is (thrown? ExceptionInfo
                 (check-primitive 'test-fn "string" 's/Bool)))
    (is (thrown? ExceptionInfo
                 (check-primitive 'test-fn 42 's/Str)))
    (is (thrown? ExceptionInfo
                 (check-primitive 'test-fn 3.14 's/Int)))
    (is (thrown? ExceptionInfo
                 (check-primitive 'test-fn "string" 's/Keyword)))
    (is (thrown? ExceptionInfo
                 (check-primitive 'test-fn :keyword 's/Symbol))))

  (testing "Unknown primitive types return nil"
    (is (nil? (check-primitive 'test-fn 42 's/UnknownType)))))

(deftest check-custom-test
  (let [registry (atom {'CustomMap [:map {:id 's/Int}]
                        'CustomVector [:vector 's/Str]
                        'CustomSet [:set 's/Keyword]
                        'CustomEnum [:enum :red :green :blue]
                        'CustomType [:custom "some-schema"]})]

    (testing "Valid custom map schema"
      (is (nil? (check-custom 'test-fn {:id 1} 'CustomMap registry))))

    (testing "Invalid custom map schema"
      (is (thrown? ExceptionInfo
                   (check-custom 'test-fn [1 2 3] 'CustomMap registry))))

    (testing "Valid custom vector schema"
      (is (nil? (check-custom 'test-fn ["a" "b"] 'CustomVector registry))))

    (testing "Invalid custom vector schema"
      (is (thrown? ExceptionInfo
                   (check-custom 'test-fn {:key "value"} 'CustomVector registry))))

    (testing "Valid custom set schema"
      (is (nil? (check-custom 'test-fn #{:a :b} 'CustomSet registry))))

    (testing "Invalid custom set schema"
      (is (thrown? ExceptionInfo
                   (check-custom 'test-fn [:a :b] 'CustomSet registry))))

    (testing "Valid custom enum schema"
      (is (nil? (check-custom 'test-fn :red 'CustomEnum registry))))

    (testing "Invalid custom enum schema"
      (is (thrown? ExceptionInfo
                   (check-custom 'test-fn :yellow 'CustomEnum registry))))

    (testing "Unknown custom type defaults to map validation"
      (is (nil? (check-custom 'test-fn {:key "value"} 'CustomType registry)))
      (is (thrown? ExceptionInfo
                   (check-custom 'test-fn "string" 'CustomType registry))))

    (testing "Non-existent schema in registry"
      (is (nil? (check-custom 'test-fn {:key "value"} 'NonExistent registry))))))

(deftest check-mismatch-test
  (let [arg-specs [{:name 'x :type 's/Int}
                   {:name 'y :type 's/Str}
                   {:name 'z :type 's/Bool}]]

    (testing "No mismatch when parameter matches return type"
      (is (nil? (check-mismatch 'test-fn 'x 's/Int arg-specs)))
      (is (nil? (check-mismatch 'test-fn 'y 's/Str arg-specs)))
      (is (nil? (check-mismatch 'test-fn 'z 's/Bool arg-specs))))

    (testing "Mismatch when parameter type differs from return type"
      (is (thrown? ExceptionInfo
                   (check-mismatch 'test-fn 'x 's/Str arg-specs)))
      (is (thrown? ExceptionInfo
                   (check-mismatch 'test-fn 'y 's/Int arg-specs))))

    (testing "No error for non-symbol expressions"
      (is (nil? (check-mismatch 'test-fn 42 's/Int arg-specs)))
      (is (nil? (check-mismatch 'test-fn "string" 's/Str arg-specs))))

    (testing "No error for symbols not in arg-specs"
      (is (nil? (check-mismatch 'test-fn 'unknown-param 's/Int arg-specs))))))

(deftest detect-arities-test
  (testing "Single-arity function forms"
    (let [forms ['[a b] '(+ a b)]]
      (is (= (detect-arities forms)
             [forms])
          "Single arity should be wrapped in a vector")))

  (testing "Multi-arity function forms"
    (let [forms '([a] (inc a)
                      [a b] (+ a b))]
      (is (= (detect-arities forms)
             [forms])
          "Multi-arity should be wrapped in a vector")))

  (testing "Empty forms"
    (is (= (detect-arities [])
           [])
        "Empty forms should return empty vector")))

(deftest validate-output-test
  (let [arg-specs [{:name 'x :type 's/Int}
                   {:name 'y :type 's/Str}]]

    (testing "Valid literal expressions"
      (is (nil? (validate-output 'test-fn [42] 's/Int arg-specs)))
      (is (nil? (validate-output 'test-fn ["hello"] 's/Str arg-specs)))
      (is (nil? (validate-output 'test-fn [{:id 1}] 'CustomMap arg-specs))))

    (testing "Invalid literal expressions"
      (is (thrown? ExceptionInfo
                   (validate-output 'test-fn ["string"] 's/Int arg-specs)))
      (is (thrown? ExceptionInfo
                   (validate-output 'test-fn [42] 's/Str arg-specs))))

    (testing "Valid parameter references"
      (is (nil? (validate-output 'test-fn ['x] 's/Int arg-specs)))
      (is (nil? (validate-output 'test-fn ['y] 's/Str arg-specs))))

    (testing "Invalid parameter references"
      (is (thrown? ExceptionInfo
                   (validate-output 'test-fn ['x] 's/Str arg-specs)))
      (is (thrown? ExceptionInfo
                   (validate-output 'test-fn ['y] 's/Int arg-specs))))

    (testing "No validation when return-type is nil"
      (is (nil? (validate-output 'test-fn [42] nil arg-specs)))
      (is (nil? (validate-output 'test-fn ["string"] nil arg-specs))))

    (testing "List expressions are not validated (function calls, etc.)"
      (is (nil? (validate-output 'test-fn ['(inc 2)] 's/Str arg-specs)))
      (is (nil? (validate-output 'test-fn ['(str "hello")] 's/Int arg-specs))))

    (testing "Empty body"
      (is (thrown? ExceptionInfo
                   (validate-output 'test-fn [] 's/Int arg-specs))))))