(ns schemallic.helpers.defn-check-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.helpers.defn-check :refer [check-collection-type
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