(ns schemallic.interop.schema-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schema.core :as s]
   [schemallic.interop.schema :refer [schema->type]]))

(deftest test-schema->type
  (testing "string schema"
    (is (= (schema->type s/Str) :string)))
  (testing "int schema"
    (is (= (schema->type s/Int) :int)))
  (testing "num schema"
    (is (= (schema->type s/Num) number?))) ;; matches the original
  (testing "boolean schema"
    (is (= (schema->type s/Bool) :boolean)))
  (testing "keyword schema"
    (is (= (schema->type s/Keyword) :keyword)))
  (testing "symbol schema"
    (is (= (schema->type s/Symbol) :symbol)))
  (testing "uuid schema"
    (is (= (schema->type s/Uuid) uuid?)))
  (testing "inst schema"
    (is (= (schema->type s/Inst) inst?)))
  (testing "eq schema"
    (is (= (schema->type s/eq) :eq)))
  (testing "any schema"
    (is (= (schema->type s/Any) :any)))
  (testing "unknown schema"
    (is (= (schema->type :not-a-schema) nil))))
