(ns schemallic.unit.converter.dispatch-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schema.core :as sc]
   [schemallic.checks.malli :refer [malli-schema?]]
   [schemallic.checks.schema :refer [map-of-schema?]]
   [schemallic.converter.dispatch :refer [resolve-type]]
   [schemallic.core :as s]))

(deftest malli-schema?-test
  (testing "True for vectors starting with keywords"
    (is (malli-schema? [:string]))
    (is (malli-schema? [:int]))
    (is (malli-schema? [:boolean]))
    (is (malli-schema? [:map [:name :string]]))
    (is (malli-schema? [:vector :int]))
    (is (malli-schema? [:or :string :int])))

  (testing "False for empty vectors"
    (is (not (malli-schema? []))))

  (testing "False for vectors starting with non-keywords"
    (is (not (malli-schema? ["string"])))
    (is (not (malli-schema? [42])))
    (is (not (malli-schema? [nil])))
    (is (not (malli-schema? [true]))))

  (testing "False for non-vectors"
    (is (not (malli-schema? {})))
    (is (not (malli-schema? #{})))
    (is (not (malli-schema? "string")))
    (is (not (malli-schema? 42)))
    (is (not (malli-schema? :keyword))))

  (testing "Handles complex Malli schemas"
    (is (malli-schema? [:map [:id :int] [:name :string]]))
    (is (malli-schema? [:maybe [:vector :string]]))))

(deftest map-of-schema?-test
  (testing "True for single-entry map with non-keyword key"
    (is (map-of-schema? {s/Str s/Int}))
    (is (map-of-schema? {s/Int s/Bool}))
    (is (map-of-schema? {"string-key" :value}))
    (is (map-of-schema? {42 :number-key})))

  (testing "False for maps with keyword keys (regular Schema maps)"
    (is (not (map-of-schema? {:name s/Str})))
    (is (not (map-of-schema? {:id s/Int :name s/Str}))))

  (testing "False for empty maps"
    (is (not (map-of-schema? {}))))

  (testing "False for maps with multiple entries"
    (is (not (map-of-schema? {s/Str s/Int s/Int s/Bool}))))

  (testing "False for non-maps"
    (is (not (map-of-schema? [])))
    (is (not (map-of-schema? #{})))
    (is (not (map-of-schema? "string")))
    (is (not (map-of-schema? 42))))

  (testing "Handles complex schema keys"
    (is (map-of-schema? {[s/Int] s/Str}))
    (is (map-of-schema? {#{s/Bool} s/Any})))

  (testing "False for optional-key maps (regular Schema maps)"
    (is (not (map-of-schema? {(s/optional-key :actions) []})))
    (is (not (map-of-schema? {(s/optional-key :name) s/Str})))))

(deftest resolve-type-test
  (testing "Malli schemas"
    (is (= :malli (resolve-type [:string])))
    (is (= :malli (resolve-type [:map [:id :int]])))
    (is (= :malli (resolve-type [:or :string :int]))))

  (testing "Schema primitives"
    (is (= :primitive (resolve-type s/Str)))
    (is (= :primitive (resolve-type s/Int)))
    (is (= :primitive (resolve-type s/Bool))))

  (testing "Wrapper types"
    (is (= :predicate (resolve-type (s/pred odd?))))
    (is (= :eq (resolve-type (s/eq 42))))
    (is (= :enum (resolve-type (s/enum :a :b))))
    (is (= :maybe (resolve-type (s/maybe s/Int))))
    (is (= :constrained (resolve-type (s/constrained s/Int pos?))))
    (is (= :both (resolve-type (s/both s/Str (s/pred pos?)))))
    (is (= :cond-pre (resolve-type (s/cond-pre s/Int s/Str))))
    (is (= :conditional (resolve-type (s/conditional odd? s/Int even? s/Str))))
    (is (= :either (resolve-type (s/either s/Str s/Int)))))

  (testing "Bare types"
    (is (= :fn (resolve-type (fn [x] x))))
    (is (= :re (resolve-type #"foo\d+"))))

  (testing "FnSchema types"
    (let [fs (sc/=> s/Str [[(sc/->One s/Int false "x")]])]
      (is (= :fn-schema (resolve-type fs))))
    (let [fs (sc/=> s/Str [[(sc/->One s/Int false "x")]
                           [(sc/->One s/Int false "x") (sc/->One s/Str false "y")]])]
      (is (= :fn-schema (resolve-type fs)))))

  (testing "FnSchema vector"
    (let [fs1 (sc/=> s/Str [[(sc/->One s/Int false "x")]])
          fs2 (sc/=> s/Int [[(sc/->One s/Str false "y")]])]
      (is (= :fn-schema-vector (resolve-type [fs1 fs2]))))
    (let [fs (sc/=> s/Bool [[(sc/->One s/Keyword false "k")]])]
      (is (= :fn-schema-vector (resolve-type [fs])))))

  (testing "Collections"
    (is (= :set (resolve-type #{s/Int})))
    (is (= :vector (resolve-type [s/Int s/Str])))
    (is (= :map-of (resolve-type {s/Str s/Int})))
    (is (= :map (resolve-type {:a s/Int}))))

  (testing "Fallback for unrecognized values"
    (is (= :fallback (resolve-type 42)))
    (is (= :fallback (resolve-type "hello")))
    (is (= :fallback (resolve-type :foo)))
    (is (= :fallback (resolve-type true)))))
