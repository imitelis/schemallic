(ns schemallic.unit.internals.defn-macro.check-test
  (:require
   [clojure.test :refer [deftest testing]]
   [schemallic.internals.defn-macro.check :refer [check-collection-type check-mismatch-type
                                                  check-primitive-type check-return-type]]
   [schemallic.unit.internals.aux.defn-macro.check :refer [arg-specs fail?
                                                           ok? registry return-specs]])
  (:import
   [java.util Date]))

(deftest check-primitive-type-test
  (testing "valid primitives"
    (doseq [[v t]
            [[true 's/Bool]
             ["hello" 's/Str]
             [42 's/Int]
             [3.14 's/Num]
             [:keyword 's/Keyword]
             ['symbol 's/Symbol]
             [(random-uuid) 's/Uuid]
             [(Date.) 's/Inst]
             ["anything" 's/Any]]]

      (ok? #(check-primitive-type 'test-fn v t))))

  (testing "invalid primitives"
    (doseq [[v t]
            [["string" 's/Bool]
             [42 's/Str]
             [3.14 's/Int]
             ["string" 's/Keyword]
             [:keyword 's/Symbol]]]

      (fail? #(check-primitive-type 'test-fn v t))))

  (testing "unknown primitive"
    (ok? #(check-primitive-type 'test-fn 42 's/UnknownType))))

(deftest check-collection-type-test
  (testing "valid collections"
    (doseq [[v schema]
            [[{:id 1} 'CustomMap]
             [["a" "b"] 'CustomVector]
             [#{:a :b} 'CustomSet]
             [:red 'CustomEnum]]]

      (ok? #(check-collection-type 'test-fn v schema registry))))

  (testing "invalid collections"
    (doseq [[v schema]
            [[[1 2 3] 'CustomMap]
             [{:k "v"} 'CustomVector]
             [[:a :b] 'CustomSet]
             [:yellow 'CustomEnum]]]

      (fail? #(check-collection-type 'test-fn v schema registry))))

  (testing "unknown schemas"
    (ok? #(check-collection-type 'test-fn {:k "v"} 'CustomType registry))
    (fail? #(check-collection-type 'test-fn "string" 'CustomType registry))
    (ok? #(check-collection-type 'test-fn {:k "v"} 'NonExistent registry))))

(deftest check-mismatch-type-test
  (testing "matching parameters"
    (doseq [[sym t] [['x 's/Int] ['y 's/Str] ['z 's/Bool]]]
      (ok? #(check-mismatch-type 'test-fn sym t arg-specs))))

  (testing "mismatches"
    (doseq [[sym t] [['x 's/Str] ['y 's/Int]]]
      (fail? #(check-mismatch-type 'test-fn sym t arg-specs))))

  (testing "ignored expressions"
    (doseq [v [42 "string"]]
      (ok? #(check-mismatch-type 'test-fn v 's/Int arg-specs))))

  (testing "unknown symbols"
    (ok? #(check-mismatch-type 'test-fn 'unknown 's/Int arg-specs))))

(deftest check-mismatch-type-sym-format-test
  (testing "matches using :sym/:schema format (production)"
    (let [specs [{:sym 'a :schema 's/Int}
                 {:sym 'b :schema 's/Str}]]
      (ok? #(check-mismatch-type 'test-fn 'a 's/Int specs))
      (ok? #(check-mismatch-type 'test-fn 'b 's/Str specs))
      (fail? #(check-mismatch-type 'test-fn 'a 's/Str specs))
      (fail? #(check-mismatch-type 'test-fn 'b 's/Int specs))))

  (testing "unknown symbols still pass"
    (let [specs [{:sym 'a :schema 's/Int}]]
      (ok? #(check-mismatch-type 'test-fn 'z 's/Int specs)))))

(deftest check-return-type-test
  (testing "valid literals"
    (doseq [[body t]
            [[[42] 's/Int]
             [["hello"] 's/Str]
             [[{:id 1}] 'CustomMap]]]

      (ok? #(check-return-type 'test-fn body t return-specs))))

  (testing "invalid literals"
    (doseq [[body t]
            [[["string"] 's/Int]
             [[42] 's/Str]]]

      (fail? #(check-return-type 'test-fn body t return-specs))))

  (testing "parameter references"
    (ok? #(check-return-type 'test-fn ['x] 's/Int return-specs))
    (ok? #(check-return-type 'test-fn ['y] 's/Str return-specs))
    (fail? #(check-return-type 'test-fn ['x] 's/Str return-specs)))

  (testing "no return validation"
    (doseq [body [[42] ["string"]]]
      (ok? #(check-return-type 'test-fn body nil return-specs))))

  (testing "function calls ignored"
    (doseq [body [['(inc 2)] ['(str "hello")]]]
      (ok? #(check-return-type 'test-fn body 's/Str return-specs))))

  (testing "empty body"
    (fail? #(check-return-type 'test-fn [] 's/Int return-specs))))
