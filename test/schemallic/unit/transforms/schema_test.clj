(ns schemallic.unit.transforms.schema-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.core :as s]
   [schemallic.transforms.schema :refer [binding->schema-key primitive->type
                                         schema->form schema->key
                                         sym->keyword]]))

(deftest sym->keyword-test
  (testing "symbol to keyword"
    (is (= :name (sym->keyword 'name)))
    (is (= :user-name (sym->keyword 'user-name))))
  (testing "string to keyword"
    (is (= :name (sym->keyword "name")))
    (is (= :foo (sym->keyword "foo"))))
  (testing "keyword passthrough"
    (is (= :name (sym->keyword :name)))
    (is (= :user/name (sym->keyword :user/name))))
  (testing "other types passthrough"
    (is (= 42 (sym->keyword 42)))
    (is (nil? (sym->keyword nil)))))

(deftest binding->schema-key-test
  (testing ":keys bindings"
    (is (= {"a" :a "b" :b "c" :c}
           (binding->schema-key {:keys ['a 'b 'c]}))))
  (testing ":strs bindings"
    (is (= {"a" "a" "b" "b"}
           (binding->schema-key {:strs ['a 'b]}))))
  (testing ":syms bindings"
    (is (= {"name" 'name "age" 'age}
           (binding->schema-key {:syms ['name 'age]}))))
  (testing "explicit bindings"
    (is (= '{user-name :name user-age :age}
           (binding->schema-key '{user-name :name user-age :age}))))
  (testing "mixed :keys + explicit"
    (is (= '{"id" :id "name" :name user-name :user-name}
           (binding->schema-key '{:keys [id name] user-name :user-name}))))
  (testing "nil for non-map"
    (is (nil? (binding->schema-key '[x y])))
    (is (nil? (binding->schema-key 'not-a-map)))))

(deftest primitive->type-test
  (testing "primitive schemas"
    (doseq [[schema expected] [[s/Str [:string]]
                               [s/Int [:int]]
                               [s/Num [:number]]
                               [s/Bool [:boolean]]
                               [s/Keyword [:keyword]]
                               [s/Symbol [:symbol]]
                               [s/Uuid [:uuid]]
                               [s/Inst [:inst]]]]
      (is (= (primitive->type schema) expected))))

  (testing "literal and any schemas"
    (is (= (primitive->type s/eq) :eq))
    (is (= (primitive->type s/Any) [:any])))

  (testing "unknown schemas return nil"
    (is (= (primitive->type :not-a-schema) nil))
    (is (= (primitive->type {:nested s/Str}) nil))
    (is (= (primitive->type [s/Int s/Str]) nil))
    (is (= (primitive->type (s/maybe s/Str)) nil))
    (is (= (primitive->type (s/optional-key :foo)) nil))))

(deftest schema->key-test
  (testing "converts Prismatic primitives to Malli keywords"
    (is (= :int (schema->key s/Int)))
    (is (= :string (schema->key s/Str)))
    (is (= :number (schema->key s/Num)))
    (is (= :boolean (schema->key s/Bool)))
    (is (= :keyword (schema->key s/Keyword)))
    (is (= :symbol (schema->key s/Symbol)))
    (is (= :uuid (schema->key s/Uuid)))
    (is (= :any (schema->key s/Any))))

  (testing "returns nil for non-primitives"
    (is (nil? (schema->key {:id s/Int})))
    (is (nil? (schema->key [s/Str])))
    (is (nil? (schema->key (s/pred pos?))))))

(deftest schema->form-test
  (testing "non-Malli schemas are wrapped in a convert call"
    (doseq [schema [s/Int :string {:map "schema"} '[vector-schema] 'CustomType nil {} []]]
      (testing (str "schema: " schema)
        (let [result (schema->form schema)]
          (is (seq? result))
          (is (= (list 'schemallic.converter.protocol/convert schema) result))))))

  (testing "complex schema expressions preserved"
    (doseq [schema ['(s/maybe {:a s/Int})
                    '(s/maybe (s/enum :a :b))
                    'my.custom.schemas/UserProfile]]
      (is (= (list 'schemallic.converter.protocol/convert schema)
             (schema->form schema))))))
