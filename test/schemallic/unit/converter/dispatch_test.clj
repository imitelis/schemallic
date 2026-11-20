(ns schemallic.unit.converter.dispatch-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schema.core :as sc]
   [schemallic.converter.dispatch :refer [resolve-type]]
   [schemallic.core :as s]
   [schemallic.unit.converter.aux.handlers :refer [RecursiveTree]]))

(deftest resolve-type-test
  (testing "schema primitives"
    (is (= :primitive (resolve-type s/Str)))
    (is (= :primitive (resolve-type s/Int)))
    (is (= :primitive (resolve-type s/Bool))))

  (testing "wrapper types"
    (is (= :predicate (resolve-type (s/pred odd?))))
    (is (= :eq (resolve-type (s/eq 42))))
    (is (= :enum (resolve-type (s/enum :a :b))))
    (is (= :maybe (resolve-type (s/maybe s/Int))))
    (is (= :constrained (resolve-type (s/constrained s/Int pos?))))
    (is (= :both (resolve-type (s/both s/Str (s/pred pos?)))))
    (is (= :cond-pre (resolve-type (s/cond-pre s/Int s/Str))))
    (is (= :conditional (resolve-type (s/conditional odd? s/Int even? s/Str))))
    (is (= :either (resolve-type (s/either s/Str s/Int))))
    (is (= :recursive (resolve-type (s/recursive #'RecursiveTree)))))

  (testing "bare types"
    (is (= :fn (resolve-type (fn [x] x))))
    (is (= :re (resolve-type #"foo\d+"))))

  (testing "fnSchema types"
    (let [fs (sc/=> s/Str [[(sc/->One s/Int false "x")]])]
      (is (= :fn-schema (resolve-type fs))))
    (let [fs (sc/=> s/Str [[(sc/->One s/Int false "x")]
                           [(sc/->One s/Int false "x") (sc/->One s/Str false "y")]])]
      (is (= :fn-schema (resolve-type fs)))))

  (testing "fnSchema vector"
    (let [fs1 (sc/=> s/Str [[(sc/->One s/Int false "x")]])
          fs2 (sc/=> s/Int [[(sc/->One s/Str false "y")]])]
      (is (= :fn-schema-vector (resolve-type [fs1 fs2]))))
    (let [fs (sc/=> s/Bool [[(sc/->One s/Keyword false "k")]])]
      (is (= :fn-schema-vector (resolve-type [fs])))))

  (testing "collections"
    (is (= :set (resolve-type #{s/Int})))
    (is (= :vector (resolve-type [s/Int s/Str])))
    (is (= :map-of (resolve-type {s/Str s/Int})))
    (is (= :map (resolve-type {:a s/Int}))))

  (testing "fallback for unrecognized values"
    (is (= :fallback (resolve-type 42)))
    (is (= :fallback (resolve-type "hello")))
    (is (= :fallback (resolve-type :foo)))
    (is (= :fallback (resolve-type true)))))

(deftest resolve-type-malli-schemas-test
  (testing "malli schemas"
    (is (= :malli (resolve-type [:string])))
    (is (= :malli (resolve-type [:map [:id :int]])))
    (is (= :malli (resolve-type [:or :string :int])))))
