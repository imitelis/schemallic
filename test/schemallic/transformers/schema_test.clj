(ns schemallic.transformers.schema-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schema.core :as s]
   [schemallic.transformers.schema :refer [schema->type]]))

(deftest schema->type-test
  (testing "String schema"
    (is (= (schema->type s/Str) :string)))
  (testing "Int schema"
    (is (= (schema->type s/Int) :int)))
  (testing "Num schema"
    (is (= (schema->type s/Num) :float)))
  (testing "Boolean schema"
    (is (= (schema->type s/Bool) :boolean)))
  (testing "Keyword schema"
    (is (= (schema->type s/Keyword) :keyword)))
  (testing "Symbol schema"
    (is (= (schema->type s/Symbol) :symbol)))
  (testing "Uuid schema"
    (is (= (schema->type s/Uuid) :uuid)))
  (testing "Inst schema"
    (is (= (schema->type s/Inst) inst?)))
  (testing "Eq schema"
    (is (= (schema->type s/eq) :eq)))
  (testing "Any schema"
    (is (= (schema->type s/Any) :any)))
  (testing "Unknown schema"
    (is (= (schema->type :not-a-schema) nil))))