(ns schemallic.unit.internals.defn-macro.check-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.internals.defn-macro.check :refer [check-collection-type
                                                  check-mismatch-type
                                                  check-primitive-type
                                                  check-return-type]])
  (:import
   [clojure.lang ExceptionInfo]
   [java.util Date]))

(deftest check-primitive-type-test
  (testing "Valid primitive types"
    (is (nil? (check-primitive-type 'test-fn true 's/Bool)))
    (is (nil? (check-primitive-type 'test-fn "hello" 's/Str)))
    (is (nil? (check-primitive-type 'test-fn 42 's/Int)))
    (is (nil? (check-primitive-type 'test-fn 3.14 's/Num)))
    (is (nil? (check-primitive-type 'test-fn :keyword 's/Keyword)))
    (is (nil? (check-primitive-type 'test-fn 'symbol 's/Symbol)))
    (is (nil? (check-primitive-type 'test-fn (random-uuid) 's/Uuid)))
    (is (nil? (check-primitive-type 'test-fn (Date.) 's/Inst)))
    (is (nil? (check-primitive-type 'test-fn "anything" 's/Any))))

  (testing "Invalid primitive types throw errors"
    (is (thrown? ExceptionInfo
                 (check-primitive-type 'test-fn "string" 's/Bool)))
    (is (thrown? ExceptionInfo
                 (check-primitive-type 'test-fn 42 's/Str)))
    (is (thrown? ExceptionInfo
                 (check-primitive-type 'test-fn 3.14 's/Int)))
    (is (thrown? ExceptionInfo
                 (check-primitive-type 'test-fn "string" 's/Keyword)))
    (is (thrown? ExceptionInfo
                 (check-primitive-type 'test-fn :keyword 's/Symbol))))

  (testing "Unknown primitive types return nil"
    (is (nil? (check-primitive-type 'test-fn 42 's/UnknownType)))))

(deftest check-collection-type-test
  (let [registry (atom {'CustomMap [:map {:id 's/Int}]
                        'CustomVector [:vector 's/Str]
                        'CustomSet [:set 's/Keyword]
                        'CustomEnum [:enum :red :green :blue]
                        'CustomType [:custom "some-schema"]})]

    (testing "Valid custom map schema"
      (is (nil? (check-collection-type 'test-fn {:id 1} 'CustomMap registry))))

    (testing "Invalid custom map schema"
      (is (thrown? ExceptionInfo
                   (check-collection-type 'test-fn [1 2 3] 'CustomMap registry))))

    (testing "Valid custom vector schema"
      (is (nil? (check-collection-type 'test-fn ["a" "b"] 'CustomVector registry))))

    (testing "Invalid custom vector schema"
      (is (thrown? ExceptionInfo
                   (check-collection-type 'test-fn {:key "value"} 'CustomVector registry))))

    (testing "Valid custom set schema"
      (is (nil? (check-collection-type 'test-fn #{:a :b} 'CustomSet registry))))

    (testing "Invalid custom set schema"
      (is (thrown? ExceptionInfo
                   (check-collection-type 'test-fn [:a :b] 'CustomSet registry))))

    (testing "Valid custom enum schema"
      (is (nil? (check-collection-type 'test-fn :red 'CustomEnum registry))))

    (testing "Invalid custom enum schema"
      (is (thrown? ExceptionInfo
                   (check-collection-type 'test-fn :yellow 'CustomEnum registry))))

    (testing "Unknown custom type defaults to map validation"
      (is (nil? (check-collection-type 'test-fn {:key "value"} 'CustomType registry)))
      (is (thrown? ExceptionInfo
                   (check-collection-type 'test-fn "string" 'CustomType registry))))

    (testing "Non-existent schema in registry"
      (is (nil? (check-collection-type 'test-fn {:key "value"} 'NonExistent registry))))))

(deftest check-mismatch-type-test
  (let [arg-specs [{:name 'x :type 's/Int}
                   {:name 'y :type 's/Str}
                   {:name 'z :type 's/Bool}]]

    (testing "No mismatch when parameter matches return type"
      (is (nil? (check-mismatch-type 'test-fn 'x 's/Int arg-specs)))
      (is (nil? (check-mismatch-type 'test-fn 'y 's/Str arg-specs)))
      (is (nil? (check-mismatch-type 'test-fn 'z 's/Bool arg-specs))))

    (testing "Mismatch when parameter type differs from return type"
      (is (thrown? ExceptionInfo
                   (check-mismatch-type 'test-fn 'x 's/Str arg-specs)))
      (is (thrown? ExceptionInfo
                   (check-mismatch-type 'test-fn 'y 's/Int arg-specs))))

    (testing "No error for non-symbol expressions"
      (is (nil? (check-mismatch-type 'test-fn 42 's/Int arg-specs)))
      (is (nil? (check-mismatch-type 'test-fn "string" 's/Str arg-specs))))

    (testing "No error for symbols not in arg-specs"
      (is (nil? (check-mismatch-type 'test-fn 'unknown-param 's/Int arg-specs))))))

(deftest check-return-type-test
  (let [arg-specs [{:name 'x :type 's/Int}
                   {:name 'y :type 's/Str}]]

    (testing "Valid literal expressions"
      (is (nil? (check-return-type 'test-fn [42] 's/Int arg-specs)))
      (is (nil? (check-return-type 'test-fn ["hello"] 's/Str arg-specs)))
      (is (nil? (check-return-type 'test-fn [{:id 1}] 'CustomMap arg-specs))))

    (testing "Invalid literal expressions"
      (is (thrown? ExceptionInfo
                   (check-return-type 'test-fn ["string"] 's/Int arg-specs)))
      (is (thrown? ExceptionInfo
                   (check-return-type 'test-fn [42] 's/Str arg-specs))))

    (testing "Valid parameter references"
      (is (nil? (check-return-type 'test-fn ['x] 's/Int arg-specs)))
      (is (nil? (check-return-type 'test-fn ['y] 's/Str arg-specs))))

    (testing "Invalid parameter references"
      (is (thrown? ExceptionInfo
                   (check-return-type 'test-fn ['x] 's/Str arg-specs)))
      (is (thrown? ExceptionInfo
                   (check-return-type 'test-fn ['y] 's/Int arg-specs))))

    (testing "No validation when return-type is nil"
      (is (nil? (check-return-type 'test-fn [42] nil arg-specs)))
      (is (nil? (check-return-type 'test-fn ["string"] nil arg-specs))))

    (testing "List expressions are not validated (function calls, etc.)"
      (is (nil? (check-return-type 'test-fn ['(inc 2)] 's/Str arg-specs)))
      (is (nil? (check-return-type 'test-fn ['(str "hello")] 's/Int arg-specs))))

    (testing "Empty body"
      (is (thrown? ExceptionInfo
                   (check-return-type 'test-fn [] 's/Int arg-specs))))))

(deftest check-primitive-type-edge-cases-test
  (testing "Edge cases for each primitive type"
    ;; Boolean edge cases
    (is (nil? (check-primitive-type 'test-fn false 's/Bool)))
    (is (thrown? ExceptionInfo (check-primitive-type 'test-fn nil 's/Bool)))
    (is (thrown? ExceptionInfo (check-primitive-type 'test-fn 0 's/Bool)))

    ;; String edge cases
    (is (nil? (check-primitive-type 'test-fn "" 's/Str)))
    (is (thrown? ExceptionInfo (check-primitive-type 'test-fn nil 's/Str)))
    (is (thrown? ExceptionInfo (check-primitive-type 'test-fn \c 's/Str)))

    ;; Integer edge cases
    (is (nil? (check-primitive-type 'test-fn 0 's/Int)))
    (is (nil? (check-primitive-type 'test-fn -42 's/Int)))
    (is (nil? (check-primitive-type 'test-fn Long/MAX_VALUE 's/Int)))
    (is (thrown? ExceptionInfo (check-primitive-type 'test-fn 3.0 's/Int)))
    (is (nil? (check-primitive-type 'test-fn 42N 's/Int)))

    ;; Number edge cases
    (is (nil? (check-primitive-type 'test-fn 42N 's/Num)))
    (is (nil? (check-primitive-type 'test-fn Float/POSITIVE_INFINITY 's/Num)))
    (is (nil? (check-primitive-type 'test-fn Double/NaN 's/Num)))
    (is (thrown? ExceptionInfo (check-primitive-type 'test-fn "42" 's/Num)))

    ;; Keyword edge cases
    (is (nil? (check-primitive-type 'test-fn ::namespaced 's/Keyword)))
    (is (nil? (check-primitive-type 'test-fn :a/b 's/Keyword)))
    (is (thrown? ExceptionInfo (check-primitive-type 'test-fn "keyword" 's/Keyword)))

    ;; Symbol edge cases
    (is (nil? (check-primitive-type 'test-fn 'namespaced/symbol 's/Symbol)))
    (is (nil? (check-primitive-type 'test-fn 'simple 's/Symbol)))
    (is (thrown? ExceptionInfo (check-primitive-type 'test-fn "symbol" 's/Symbol)))

    ;; UUID edge cases
    (let [uuid (java.util.UUID/randomUUID)]
      (is (nil? (check-primitive-type 'test-fn uuid 's/Uuid)))
      (is (thrown? ExceptionInfo (check-primitive-type 'test-fn (str uuid) 's/Uuid))))

    ;; Instant edge cases
    (is (nil? (check-primitive-type 'test-fn (java.time.Instant/now) 's/Inst)))
    (is (nil? (check-primitive-type 'test-fn (java.sql.Timestamp. 0) 's/Inst)))
    (is (thrown? ExceptionInfo (check-primitive-type 'test-fn "2025-01-01" 's/Inst)))

    ;; Any type accepts everything
    (is (nil? (check-primitive-type 'test-fn nil 's/Any)))
    (is (nil? (check-primitive-type 'test-fn [] 's/Any)))
    (is (nil? (check-primitive-type 'test-fn {:complex "data"} 's/Any)))))

(deftest check-collection-type-edge-cases-test
  (let [registry (atom {'EmptyMap [:map]
                        'NestedMap [:map {:nested [:map {:id 's/Int}]}]
                        'ComplexEnum [:enum :a :b :c 42 "string" nil]
                        'UnknownSchema [:unknown-type "param"]
                        'RecursiveMap [:map {:self 'RecursiveMap}]})]

    (testing "Empty map schema"
      (is (nil? (check-collection-type 'test-fn {} 'EmptyMap registry)))
      (is (nil? (check-collection-type 'test-fn {:extra "allowed"} 'EmptyMap registry)))
      (is (thrown? ExceptionInfo (check-collection-type 'test-fn [] 'EmptyMap registry))))

    (testing "Nested map schemas"
      (is (nil? (check-collection-type 'test-fn {:nested {:id 1}} 'NestedMap registry)))
      (is (thrown? ExceptionInfo (check-collection-type 'test-fn "not-map" 'NestedMap registry))))

    (testing "Complex enum with mixed types"
      (is (nil? (check-collection-type 'test-fn :a 'ComplexEnum registry)))
      (is (nil? (check-collection-type 'test-fn 42 'ComplexEnum registry)))
      (is (nil? (check-collection-type 'test-fn "string" 'ComplexEnum registry)))
      (is (nil? (check-collection-type 'test-fn nil 'ComplexEnum registry)))
      (is (thrown? ExceptionInfo (check-collection-type 'test-fn :d 'ComplexEnum registry))))

    (testing "Unknown schema type defaults to map validation"
      (is (nil? (check-collection-type 'test-fn {:key "value"} 'UnknownSchema registry)))
      (is (thrown? ExceptionInfo (check-collection-type 'test-fn "not-map" 'UnknownSchema registry))))

    (testing "Self-referencing schemas"
      (is (nil? (check-collection-type 'test-fn {:self {:self {}}} 'RecursiveMap registry))))

    (testing "Registry edge cases"
      (is (nil? (check-collection-type 'test-fn {:any "value"} 'NonExistentSchema registry)))
      (is (nil? (check-collection-type 'test-fn "value" 'NonSymbol (atom {42 [:map]})))))))

(deftest check-mismatch-type-edge-cases-test
  (let [complex-specs [{:name 'user :type '{:id s/Int :name s/Str}}
                       {:name 'items :type '[s/Str]}
                       {:name 'config :type 'ConfigSchema}
                       {:name 'callback :type '(fn [x] x)}]]

    (testing "Complex type matching"
      (is (nil? (check-mismatch-type 'test-fn 'user '{:id s/Int :name s/Str} complex-specs)))
      (is (nil? (check-mismatch-type 'test-fn 'items '[s/Str] complex-specs)))
      (is (thrown? ExceptionInfo (check-mismatch-type 'test-fn 'user 's/Str complex-specs))))

    (testing "Function type parameters"
      (is (nil? (check-mismatch-type 'test-fn 'callback '(fn [x] x) complex-specs)))
      (is (thrown? ExceptionInfo (check-mismatch-type 'test-fn 'callback 's/Str complex-specs))))

    (testing "Edge case symbols"
      (is (nil? (check-mismatch-type 'test-fn 'non-existent-param 's/Any complex-specs)))
      (is (nil? (check-mismatch-type 'test-fn 'UPPERCASE-PARAM 's/Str complex-specs))))

    (testing "Empty arg specs"
      (is (nil? (check-mismatch-type 'test-fn 'any-symbol 's/Str []))))

    (testing "Nil return type matching (still validates parameter types)"
      (is (thrown? ExceptionInfo (check-mismatch-type 'test-fn 'user nil complex-specs))))))

(deftest check-return-type-edge-cases-test
  (let [complex-specs [{:name 'x :type '{:nested {:deep s/Int}}}
                       {:name 'fn-param :type '(fn [] "result")}]]

    (testing "Complex nested literal validation (only surface level is checked)"
      (is (nil? (check-return-type 'test-fn '[{:nested {:deep 42}}] '{:nested {:deep s/Int}} complex-specs)))
      (is (nil? (check-return-type 'test-fn '[{:nested {:deep "string"}}] '{:nested {:deep s/Int}} complex-specs))))

    (testing "Function parameters as return values (only checks parameter type match)"
      (is (nil? (check-return-type 'test-fn '['fn-param] '(fn [] "result") complex-specs)))
      (is (nil? (check-return-type 'test-fn '['fn-param] 's/Str complex-specs))))

    (testing "Multiple expressions in body (only last is checked)"
      (is (nil? (check-return-type 'test-fn '[(println "side-effect") 42] 's/Int complex-specs)))
      (is (thrown? ExceptionInfo (check-return-type 'test-fn '[(println "side-effect") "string"] 's/Int complex-specs))))

    (testing "Nested list expressions (function calls) are ignored"
      (is (nil? (check-return-type 'test-fn '[(+ 1 2)] 's/Str complex-specs)))
      (is (nil? (check-return-type 'test-fn '[(map inc [1 2 3])] 's/Bool complex-specs))))

    (testing "Complex return type expressions (only checks if literal types are recognized)"
      (is (nil? (check-return-type 'test-fn '[42] '[s/Str] complex-specs)))
      (is (nil? (check-return-type 'test-fn '["string"] '#{s/Keyword} complex-specs))))

    (testing "Body with only list expressions"
      (is (nil? (check-return-type 'test-fn '[(inc 1) (str "hello")] 's/ComplexType complex-specs))))

    (testing "Nil and empty edge cases"
      (is (thrown? ExceptionInfo (check-return-type 'test-fn '[nil] 's/Str complex-specs)))
      (is (nil? (check-return-type 'test-fn '[nil] 's/Any complex-specs))))))