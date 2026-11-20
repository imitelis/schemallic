(ns schemallic.unit.internals.fn-schema.resolve-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schema.core :as s]
   [schemallic.internals.fn-schema.resolve :refer [resolve-schema-type
                                                   resolve-symbol]]))

(deftest resolve-symbol-test
  (testing "resolves known vars to their values"
    (is (some? (resolve-symbol 's/Int)))
    (is (some? (resolve-symbol 's/Str)))
    (is (= (resolve-symbol 's/Int) (resolve-symbol 's/Int)))))

(deftest resolve-symbol-fallback-test
  (testing "returns the original symbol if unresolvable"
    (let [unknown (gensym "unknown-")]
      (is (= unknown (resolve-symbol unknown)))))

  (testing "passes through non-symbols"
    (is (= 42 (resolve-symbol 42)))
    (is (= "hello" (resolve-symbol "hello")))
    (is (nil? (resolve-symbol nil)))))

(deftest resolve-schema-type-test
  (testing "resolves resolved primitive vars to keywords"
    (is (= :int (resolve-schema-type s/Int)))
    (is (= :string (resolve-schema-type s/Str)))
    (is (= :boolean (resolve-schema-type s/Bool)))))

(deftest resolve-schema-type-complex-test
  (testing "emits runtime conversion for complex types"
    (let [result (resolve-schema-type {:id s/Int})]
      (is (seq? result))
      (is (= 'schemallic.converter.protocol/convert (first result))))))

(deftest resolve-schema-type-quoted-symbol-test
  (testing "unwraps quoted primitive symbols before resolving"
    (is (= :int (resolve-schema-type 'schema.core/Int)))
    (is (= :string (resolve-schema-type 'schema.core/Str)))
    (is (= :boolean (resolve-schema-type 'schema.core/Bool)))))

(deftest resolve-schema-type-quoted-map-test
  (testing "unwraps quoted complex forms and emits runtime conversion"
    (let [result (resolve-schema-type ''{:id s/Int})]
      (is (seq? result))
      (is (= 'schemallic.converter.protocol/convert (first result)))
      (is (= '{:id s/Int} (second result))))))
