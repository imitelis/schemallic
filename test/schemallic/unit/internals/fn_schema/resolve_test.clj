(ns schemallic.unit.internals.fn-schema.resolve-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schema.core :as s]
   [schemallic.internals.fn-schema.resolve :refer [resolve-schema-type
                                                   resolve-symbol
                                                   schema->malli-key]]))

(deftest schema->malli-key-test
  (testing "converts Prismatic primitives to Malli keywords"
    (is (= :int (schema->malli-key s/Int)))
    (is (= :string (schema->malli-key s/Str)))
    (is (= :float (schema->malli-key s/Num)))
    (is (= :boolean (schema->malli-key s/Bool)))
    (is (= :keyword (schema->malli-key s/Keyword)))
    (is (= :symbol (schema->malli-key s/Symbol)))
    (is (= :uuid (schema->malli-key s/Uuid)))
    (is (= :any (schema->malli-key s/Any))))

  (testing "returns nil for non-primitives"
    (is (nil? (schema->malli-key {:id s/Int})))
    (is (nil? (schema->malli-key [s/Str])))
    (is (nil? (schema->malli-key (s/pred pos?))))))

(deftest resolve-symbol-test
  (testing "resolves known vars to their values"
    (is (some? (resolve-symbol 's/Int)))
    (is (some? (resolve-symbol 's/Str)))
    (is (= (resolve-symbol 's/Int) (resolve-symbol 's/Int))))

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
    (is (= :boolean (resolve-schema-type s/Bool))))

  (testing "emits runtime conversion for complex types"
    (let [result (resolve-schema-type {:id s/Int})]
      (is (seq? result))
      (is (= 'schemallic.protocol/convert (first result))))))
