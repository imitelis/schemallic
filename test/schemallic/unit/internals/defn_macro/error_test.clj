(ns schemallic.unit.internals.defn-macro.error-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.internals.defn-macro.error :refer [compile-validation-error]])
  (:import
   [clojure.lang ExceptionInfo]))

(deftest compile-validation-error-test
  (testing "Basic compile error"
    (is (thrown-with-msg?
         ExceptionInfo
         #"Compile-time validation failed: function test-fn returns 42 but expects s/Str"
         (compile-validation-error 'test-fn 42 's/Str))))

  (testing "Compile error with structure"
    (is (thrown-with-msg?
         ExceptionInfo
         #"expects s/Map \(map\)"
         (compile-validation-error 'test-fn "string" 's/Map :structure "map"))))

  (testing "Compile error with allowed values"
    (is (thrown-with-msg?
         ExceptionInfo
         #"one of \[:red :green :blue\]"
         (compile-validation-error 'test-fn :yellow 's/Enum :allowed-values [:red :green :blue]))))

  (testing "Compile error with parameter type"
    (is (thrown-with-msg?
         ExceptionInfo
         #"parameter type s/Int"
         (compile-validation-error 'test-fn 'x 's/Str :parameter-type 's/Int))))

  (testing "Exception data contains expected keys"
    (try
      (compile-validation-error 'test-fn 42 's/Str :structure "map")
      (catch ExceptionInfo e
        (let [data (ex-data e)]
          (is (= 'test-fn (:function data)))
          (is (= 42 (:return-value data)))
          (is (= 's/Str (:expected-type data)))
          (is (= "map" (:expected-structure data))))))))

(deftest compile-validation-error-edge-cases-test
  (testing "Complex data structures in error messages"
    (is (thrown-with-msg?
         ExceptionInfo
         #"returns \{:nested \{:deep \"value\"\}\}"
         (compile-validation-error 'complex-fn {:nested {:deep "value"}} 'MapSchema))))

  (testing "Function objects in return values"
    (let [fn-obj (fn [x] (inc x))]
      (is (thrown-with-msg?
           ExceptionInfo
           #"returns #object\[.*fn.*\]"
           (compile-validation-error 'fn-test fn-obj 's/Str)))))

  (testing "Large collections in error messages"
    (let [large-vec (vec (range 100))]
      (is (thrown-with-msg?
           ExceptionInfo
           #"returns \[0 1 2.*\]"
           (compile-validation-error 'vec-test large-vec 's/Str)))))

  (testing "Multiple optional parameters together (structure takes precedence)"
    (is (thrown-with-msg?
         ExceptionInfo
         #"expects MyEnum.*\(map\)"
         (compile-validation-error 'multi-test 'param 'MyEnum
                                   :structure "map"
                                   :allowed-values [:a :b :c]
                                   :parameter-type 's/Str))))

  (testing "Nil and empty values in different contexts"
    (is (thrown-with-msg?
         ExceptionInfo
         #"returns nil but expects s/Str"
         (compile-validation-error 'nil-test nil 's/Str)))

    (is (thrown-with-msg?
         ExceptionInfo
         #"returns \[\] but expects s/Map"
         (compile-validation-error 'empty-test [] 's/Map :structure "map")))

    (is (thrown-with-msg?
         ExceptionInfo
         #"returns \{\} but expects s/Vector"
         (compile-validation-error 'empty-map-test {} 's/Vector :structure "vector"))))

  (testing "Special characters and symbols in function names"
    (is (thrown-with-msg?
         ExceptionInfo
         #"function my-test\+fn"
         (compile-validation-error 'my-test+fn 42 's/Str)))

    (is (thrown-with-msg?
         ExceptionInfo
         #"function \*global\*"
         (compile-validation-error '*global* "value" 's/Int))))

  (testing "Qualified symbols and namespaces"
    (is (thrown-with-msg?
         ExceptionInfo
         #"function my\.ns/qualified-fn"
         (compile-validation-error 'my.ns/qualified-fn :keyword 's/Str)))

    (is (thrown-with-msg?
         ExceptionInfo
         #"expects my\.schema/CustomType"
         (compile-validation-error 'test 42 'my.schema/CustomType))))

  (testing "Edge cases in allowed values"
    (is (thrown-with-msg?
         ExceptionInfo
         #"one of \[nil :a \"string\" 42\]"
         (compile-validation-error 'mixed-enum :invalid 'MixedEnum
                                   :allowed-values [nil :a "string" 42]))))

  (testing "Deeply nested parameter types"
    (is (thrown-with-msg?
         ExceptionInfo
         #"parameter type \{:config \{:db \{:host s/Str\}\}\}"
         (compile-validation-error 'nested-param 'config-var '{:simple s/Str}
                                   :parameter-type '{:config {:db {:host s/Str}}}))))

  (testing "Exception data completeness for all parameter combinations"
    (try
      (compile-validation-error 'full-test 'return-val 'ExpectedType
                                :structure "set"
                                :allowed-values [:red :green :blue]
                                :parameter-type 'ParamType)
      (catch ExceptionInfo e
        (let [data (ex-data e)]
          (is (= 'full-test (:function data)))
          (is (= 'return-val (:return-value data)))
          (is (= 'ExpectedType (:expected-type data)))
          (is (= "set" (:expected-structure data)))
          (is (= [:red :green :blue] (:allowed-values data)))
          (is (= 'ParamType (:parameter-type data)))))))

  (testing "Error message precedence (structure takes precedence over other options)"
    ;; When structure is provided, it appears in the message (others are still in data but not message)
    (is (thrown-with-msg?
         ExceptionInfo
         #"expects TestType.*\(set\)"
         (compile-validation-error 'precedence-test 'val 'TestType
                                   :structure "set"
                                   :allowed-values [:x :y]
                                   :parameter-type 'OtherType))))

  (testing "Unicode and special characters in values"
    (is (thrown-with-msg?
         ExceptionInfo
         #"returns \"🚀 unicode test 测试\""
         (compile-validation-error 'unicode-test "🚀 unicode test 测试" 's/Int)))

    (is (thrown-with-msg?
         ExceptionInfo
         #"returns \"line1\\nline2\\ttab\""
         (compile-validation-error 'escape-test "line1\nline2\ttab" 's/Bool)))))