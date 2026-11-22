(ns schemallic.unit.internals.defn-macro.check-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schema.core :as s]
   [schemallic.internals.def-macro.protocol :refer [default-registry store]]
   [schemallic.internals.def-macro.registry]
   [schemallic.internals.defn-macro.check :refer [check-collection-structure
                                                  check-collection-type check-enum-value
                                                  check-mismatch-type check-primitive-type
                                                  check-return-type resolve-schema-form
                                                  resolve-symbol-var]]
   [schemallic.unit.internals.aux.defn-macro.check :refer [arg-specs fail?
                                                           ok? registry return-specs]])
  (:import
   [java.util Date]))

(defn- validation-error-data [f]
  (try
    (f)
    nil
    (catch clojure.lang.ExceptionInfo e
      (ex-data e))))

(deftest check-primitive-type-test
  (testing "valid boolean, string and integer"
    (ok? #(check-primitive-type 'test-fn true 's/Bool))
    (ok? #(check-primitive-type 'test-fn "hello" 's/Str))
    (ok? #(check-primitive-type 'test-fn 42 's/Int))))

(deftest check-primitive-type-numeric-and-symbol-test
  (testing "valid num and symbol, invalid num"
    (ok? #(check-primitive-type 'test-fn 3.14 's/Num))
    (ok? #(check-primitive-type 'test-fn 'symbol 's/Symbol))
    (fail? #(check-primitive-type 'test-fn 3.14 's/Int))))

(deftest check-primitive-type-keyword-test
  (testing "valid keyword and invalid string/symbol literals"
    (ok? #(check-primitive-type 'test-fn :keyword 's/Keyword))
    (fail? #(check-primitive-type 'test-fn "string" 's/Keyword))
    (fail? #(check-primitive-type 'test-fn :keyword 's/Symbol))))

(deftest check-primitive-type-invalid-scalars-test
  (testing "invalid boolean and string literals"
    (fail? #(check-primitive-type 'test-fn "string" 's/Bool))
    (fail? #(check-primitive-type 'test-fn 42 's/Str))
    (fail? #(check-primitive-type 'test-fn 42 's/Bool))))

(deftest check-primitive-type-uuid-and-inst-test
  (testing "valid uuid, inst and any values"
    (ok? #(check-primitive-type 'test-fn (random-uuid) 's/Uuid))
    (ok? #(check-primitive-type 'test-fn (Date.) 's/Inst))
    (ok? #(check-primitive-type 'test-fn "anything" 's/Any))))

(deftest check-primitive-type-unknown-primitive-test
  (testing "unknown primitive passes"
    (ok? #(check-primitive-type 'test-fn 42 's/UnknownType))))

(deftest check-primitive-type-any-collection-test
  (testing "s/Any accepts non-scalar values"
    (ok? #(check-primitive-type 'test-fn [1 2] 's/Any))))

(deftest check-primitive-type-nil-return-type-test
  (testing "nil return type is a no-op"
    (ok? #(check-primitive-type 'test-fn 42 nil))))

(deftest check-collection-structure-test
  (testing "registered collection shapes"
    (ok? #(check-collection-structure 'test-fn {:a 1} 's/Any :map))
    (ok? #(check-collection-structure 'test-fn [1 2] 's/Any :vector))
    (ok? #(check-collection-structure 'test-fn #{1 2} 's/Any :set)))

  (testing "mismatched collection shapes"
    (let [data (validation-error-data
                #(check-collection-structure 'test-fn [1 2] 's/Any :map))]
      (is (= "map" (:expected-structure data))))
    (let [data (validation-error-data
                #(check-collection-structure 'test-fn {:a 1} 's/Any :vector))]
      (is (= "vector" (:expected-structure data))))
    (let [data (validation-error-data
                #(check-collection-structure 'test-fn [1 2] 's/Any :set))]
      (is (= "set" (:expected-structure data)))))

  (testing "unknown kinds default to map-like"
    (ok? #(check-collection-structure 'test-fn {:a 1} 's/Any :custom))
    (is (nil? (:expected-structure
               (validation-error-data
                #(check-collection-structure 'test-fn [1 2] 's/Any :custom)))))))

(deftest check-collection-structure-error-data-test
  (testing "mismatch errors keep the standard error code"
    (doseq [[value kind structure]
            [[[1 2] :map "map"]
             [{:a 1} :vector "vector"]
             [[1 2] :set "set"]]]
      (let [data (validation-error-data
                  #(check-collection-structure 'test-fn value 's/Any kind))]
        (is (= :defn-macro/compile-validation (:code data)))
        (is (= structure (:expected-structure data)))))))

(deftest check-enum-value-test
  (testing "allowed values"
    (ok? #(check-enum-value 'test-fn :red 's/Any [:enum :red :green]))
    (ok? #(check-enum-value 'test-fn :green 's/Any [:enum :red :green])))

  (testing "invalid values"
    (let [data (validation-error-data
                #(check-enum-value 'test-fn :blue 's/Any [:enum :red :green]))]
      (is (= '(:red :green) (:allowed-values data))))))

(deftest check-enum-value-error-data-test
  (testing "enum errors keep the standard error code"
    (doseq [[value enum]
            [[:blue [:enum :red :green]]
             ["c" [:enum "a" "b"]]]]
      (let [data (validation-error-data
                  #(check-enum-value 'test-fn value 's/Any enum))]
        (is (= :defn-macro/compile-validation (:code data)))
        (is (= (rest enum) (:allowed-values data)))))))

(deftest check-collection-type-test
  (testing "valid map collection"
    (ok? #(check-collection-type 'test-fn {:id 1} 'CustomMap registry))))

(deftest check-collection-type-vector-test
  (testing "valid vector and invalid map"
    (ok? #(check-collection-type 'test-fn ["a" "b"] 'CustomVector registry))
    (fail? #(check-collection-type 'test-fn {:k "v"} 'CustomVector registry))
    (ok? #(check-collection-type 'test-fn [] 'CustomVector registry))))

(deftest check-collection-type-set-test
  (testing "valid set and invalid vector"
    (ok? #(check-collection-type 'test-fn #{:a :b} 'CustomSet registry))
    (fail? #(check-collection-type 'test-fn [:a :b] 'CustomSet registry))
    (ok? #(check-collection-type 'test-fn #{} 'CustomSet registry))))

(deftest check-collection-type-enum-test
  (testing "valid and invalid enum values"
    (ok? #(check-collection-type 'test-fn :red 'CustomEnum registry))
    (fail? #(check-collection-type 'test-fn :yellow 'CustomEnum registry))
    (ok? #(check-collection-type 'test-fn :green 'CustomEnum registry))))

(deftest check-collection-type-invalid-map-test
  (testing "invalid vector for map schema"
    (fail? #(check-collection-type 'test-fn [1 2 3] 'CustomMap registry))))

(deftest check-collection-type-unknown-schema-test
  (testing "unknown and unregistered schemas"
    (ok? #(check-collection-type 'test-fn {:k "v"} 'CustomType registry))
    (ok? #(check-collection-type 'test-fn {:k "v"} 'NonExistent registry))
    (fail? #(check-collection-type 'test-fn [] 'CustomType registry))))

(deftest check-collection-type-unknown-non-map-test
  (testing "unknown map-like schema rejects non-maps"
    (fail? #(check-collection-type 'test-fn "string" 'CustomType registry))))

(deftest check-collection-type-nil-value-test
  (testing "nil is not a map"
    (fail? #(check-collection-type 'test-fn nil 'CustomMap registry))))

(deftest check-collection-type-error-data-test
  (testing "collection errors carry the expected structure"
    (doseq [[value return-type structure]
            [[[1 2] 'CustomMap "map"]
             [{:k 1} 'CustomVector "vector"]
             [[:a] 'CustomSet "set"]
             ["string" 'CustomType nil]]]
      (let [data (validation-error-data
                  #(check-collection-type 'test-fn value return-type registry))]
        (is (= :defn-macro/compile-validation (:code data)))
        (is (= structure (:expected-structure data))))))

  (testing "enum errors carry the allowed values"
    (let [data (validation-error-data
                #(check-collection-type 'test-fn :yellow 'CustomEnum registry))]
      (is (= '(:red :green :blue) (:allowed-values data))))))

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
    (is (= #'schema.core/Keyword (resolve-symbol-var 'schema.core/Keyword)))))

(deftest resolve-symbol-var-unresolvable-test
  (testing "unresolvable symbols return nil"
    (is (nil? (resolve-symbol-var 'NoSuchSchema)))
    (is (nil? (resolve-symbol-var 's/NoSuchThing)))
    (is (nil? (resolve-symbol-var 'schema.core/NoSuchThing)))))

(deftest resolve-schema-form-test
  (testing "symbols stored in the registry resolve directly"
    (let [reg @default-registry
          sym 'CustomResolved]
      (store reg sym [:vector :int])
      (try
        (is (= [:vector :int] (resolve-schema-form 'CustomResolved reg)))
        (finally
          (swap! (:registry reg) dissoc sym))))))

(deftest resolve-schema-form-schema-core-aliases-test
  (testing "symbols resolving to schema.core vars canonicalize to malli"
    (is (= [:int] (resolve-schema-form 's/Int @default-registry)))
    (is (= [:string] (resolve-schema-form 's/Str @default-registry)))
    (is (= [:int] (resolve-schema-form 'schema.core/Int @default-registry)))))

(deftest resolve-schema-form-objects-test
  (testing "schema objects convert directly"
    (is (= [:int] (resolve-schema-form s/Int @default-registry)))))

(deftest resolve-schema-form-unresolvable-test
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
      (fail? #(check-return-type 'test-fn body t return-specs)))))

(deftest check-return-type-parameter-references-test
  (testing "parameter references"
    (ok? #(check-return-type 'test-fn ['x] 's/Int return-specs))
    (ok? #(check-return-type 'test-fn ['y] 's/Str return-specs))
    (fail? #(check-return-type 'test-fn ['x] 's/Str return-specs))))

(deftest check-return-type-no-validation-test
  (testing "no return validation"
    (doseq [body [[42] ["string"]]]
      (ok? #(check-return-type 'test-fn body nil return-specs))))
  (testing "no validation for non-literal body"
    (ok? #(check-return-type 'test-fn [3.14] nil return-specs))))

(deftest check-return-type-function-calls-test
  (testing "function calls ignored"
    (doseq [body [['(inc 2)] ['(str "hello")]]]
      (ok? #(check-return-type 'test-fn body 's/Str return-specs))))
  (testing "empty body"
    (fail? #(check-return-type 'test-fn [] 's/Int return-specs))))
