(ns schemallic.unit.internals.defn-macro.check-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schema.core :as s]
   [schemallic.internals.def-macro.protocol :refer [default-registry store]]
   [schemallic.internals.def-macro.registry]
   [schemallic.internals.defn-macro.check :refer [check-collection-type check-mismatch-type
                                                  check-primitive-type check-return-type
                                                  resolve-schema-form resolve-symbol-var]]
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

(deftest check-mismatch-type-alias-test
  (testing "schema aliases resolving to the same primitive pass"
    (ok? #(check-mismatch-type 'test-fn 'x 'schema.core/Int
                               [{:sym 'x :schema 's/Int}]))
    (ok? #(check-mismatch-type 'test-fn 'x 's/Int
                               [{:sym 'x :schema 'schema.core/Int}])))

  (testing "unresolvable schemas skip the check instead of false-positiving"
    (ok? #(check-mismatch-type 'test-fn 'x 'NoSuchSchema
                               [{:sym 'x :schema 's/Int}]))
    (ok? #(check-mismatch-type 'test-fn 'x 's/Int
                               [{:sym 'x :schema 'NoSuchSchema}])))

  (testing "genuine primitive mismatches still fail"
    (fail? #(check-mismatch-type 'test-fn 'x 's/Str
                                 [{:sym 'x :schema 's/Int}]))))

(deftest check-mismatch-type-widening-test
  (testing "primitive widening: s/Int is-a s/Num"
    (ok? #(check-mismatch-type 'test-fn 'x 's/Num
                               [{:sym 'x :schema 's/Int}]))
    (ok? #(check-mismatch-type 'test-fn 'x 'schema.core/Num
                               [{:sym 'x :schema 's/Int}])))

  (testing "widening is one-directional: s/Num is not s/Int"
    (fail? #(check-mismatch-type 'test-fn 'x 's/Int
                                 [{:sym 'x :schema 's/Num}])))

  (testing "everything is-a s/Any"
    (ok? #(check-mismatch-type 'test-fn 'x 's/Any
                               [{:sym 'x :schema 's/Int}]))
    (ok? #(check-mismatch-type 'test-fn 'x 's/Any
                               [{:sym 'x :schema 's/Str}])))

  (testing "exact matches still pass, unrelated primitives still fail"
    (ok? #(check-mismatch-type 'test-fn 'x 's/Str
                               [{:sym 'x :schema 's/Str}]))
    (fail? #(check-mismatch-type 'test-fn 'x 's/Keyword
                                 [{:sym 'x :schema 's/Int}]))))

(deftest check-mismatch-type-complex-alias-test
  (let [reg @default-registry
        identical-shape [:map {:closed true}
                         [:id :int]
                         [:name :string]
                         [:gpa [:maybe :number]]]
        different-shape [:map {:closed true}
                         [:id :int]
                         [:name :string]
                         [:salary :number]]]
    (store reg 'SchemaStudent identical-shape)
    (store reg 'SchemaCollegeStudent identical-shape)
    (store reg 'SchemaEmployee different-shape)
    (try
      (testing "structurally-equal schemas under different names pass"
        (ok? #(check-mismatch-type 'test-fn 'x 'SchemaCollegeStudent
                                   [{:sym 'x :schema 'SchemaStudent}]))
        (ok? #(check-mismatch-type 'test-fn 'x 'SchemaStudent
                                   [{:sym 'x :schema 'SchemaCollegeStudent}]))
        (ok? #(check-mismatch-type 'test-fn 'x 'SchemaStudent
                                   [{:sym 'x :schema 'SchemaStudent}])))

      (testing "structurally-different schemas still fail"
        (fail? #(check-mismatch-type 'test-fn 'x 'SchemaEmployee
                                     [{:sym 'x :schema 'SchemaStudent}]))
        (fail? #(check-mismatch-type 'test-fn 'x 'SchemaStudent
                                     [{:sym 'x :schema 'SchemaEmployee}])))
      (finally
        (swap! (:registry reg) dissoc 'SchemaStudent 'SchemaCollegeStudent 'SchemaEmployee)))))

(deftest check-mismatch-type-fn-bearing-skip-test
  (let [reg @default-registry
        fn-schema 'CustomFn]
    (store reg fn-schema [:fn pos?])
    (try
      (testing "fn-bearing return schemas skip instead of false-positiving"
        (ok? #(check-mismatch-type 'test-fn 'x 'CustomFn
                                   [{:sym 'x :schema 's/Int}])))

      (testing "fn-bearing parameter schemas skip"
        (ok? #(check-mismatch-type 'test-fn 'x 's/Int
                                   [{:sym 'x :schema 'CustomFn}])))

      (finally
        (swap! (:registry reg) dissoc fn-schema)))))

(deftest resolve-symbol-var-test
  (testing "schema.core aliases resolve via the schema.core fallback"
    (is (= #'schema.core/Int (resolve-symbol-var 's/Int)))
    (is (= #'schema.core/Str (resolve-symbol-var 's/Str))))

  (testing "fully-qualified symbols resolve directly"
    (is (= #'schema.core/Keyword (resolve-symbol-var 'schema.core/Keyword))))

  (testing "unresolvable symbols return nil"
    (is (nil? (resolve-symbol-var 'NoSuchSchema)))
    (is (nil? (resolve-symbol-var 's/NoSuchThing)))))

(deftest resolve-schema-form-test
  (testing "symbols stored in the registry resolve directly"
    (let [reg @default-registry
          sym 'CustomResolved]
      (store reg sym [:vector :int])
      (try
        (is (= [:vector :int] (resolve-schema-form 'CustomResolved reg)))
        (finally
          (swap! (:registry reg) dissoc sym)))))

  (testing "symbols resolving to schema.core vars canonicalize to malli"
    (is (= [:int] (resolve-schema-form 's/Int @default-registry)))
    (is (= [:string] (resolve-schema-form 's/Str @default-registry)))
    (is (= [:int] (resolve-schema-form 'schema.core/Int @default-registry))))

  (testing "schema objects convert directly"
    (is (= [:int] (resolve-schema-form s/Int @default-registry))))

  (testing "unresolvable symbols return nil"
    (is (nil? (resolve-schema-form 'NoSuchSchema @default-registry)))))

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
