(ns schemallic.unit.transforms.schema-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.core :as s]
   [schemallic.transforms.schema :refer [primitive->type schema->malli-key]]))

(deftest primitive->type-test
  (testing "primitive schemas"
    (doseq [[schema expected] [[s/Str [:string]]
                               [s/Int [:int]]
                               [s/Num [:float]]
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
