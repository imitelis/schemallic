(ns schemallic.unit.checks.schema-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schema.core :as sc]
   [schemallic.checks.schema :refer [fn-schema-vector? map-of-schema?
                                     raw-function? schema-element?
                                     schema-primitive? single-element-set?
                                     valid-schema-vector?]]
   [schemallic.core :as s]))

(deftest map-of-schema?-test
  (testing "map-of schemas (single non-keyword-keyed entry)"
    (is (map-of-schema? {s/Str s/Int}))
    (is (map-of-schema? {s/Keyword s/Any}))
    (is (map-of-schema? {s/Symbol s/Str}))
    (is (map-of-schema? {'foo s/Int})))

  (testing "non-map-of schemas"
    (is (not (map-of-schema? s/Str)))
    (is (not (map-of-schema? s/Int)))
    (is (not (map-of-schema? [s/Str])))
    (is (not (map-of-schema? {:a s/Int})))
    (is (not (map-of-schema? {s/Str s/Int s/Keyword s/Str})))
    (is (not (map-of-schema? nil)))
    (is (not (map-of-schema? {})))))

(deftest schema-primitive?-test
  (testing "true for schema.core primitive types"
    (is (schema-primitive? s/Str))
    (is (schema-primitive? s/Int))
    (is (schema-primitive? s/Num))
    (is (schema-primitive? s/Bool))
    (is (schema-primitive? s/Keyword))
    (is (schema-primitive? s/Symbol))
    (is (schema-primitive? s/Uuid))
    (is (schema-primitive? s/Inst))
    (is (schema-primitive? s/Any)))

  (testing "true for Java classes that map to schema primitives"
    (is (schema-primitive? String))
    (is (schema-primitive? Boolean)))

  (testing "false for non-primitive schema types"
    (is (not (schema-primitive? (s/maybe s/Str))))
    (is (not (schema-primitive? (s/enum :a :b :c))))
    (is (not (schema-primitive? (s/pred pos?)))))

  (testing "false for regular values"
    (is (not (schema-primitive? "string")))
    (is (not (schema-primitive? 42)))
    (is (not (schema-primitive? :keyword)))
    (is (not (schema-primitive? true)))
    (is (not (schema-primitive? nil))))

  (testing "false for collections"
    (is (not (schema-primitive? [s/Str])))
    (is (not (schema-primitive? #{s/Int})))
    (is (not (schema-primitive? {:name s/Str}))))

  (testing "false for functions"
    (is (not (schema-primitive? inc)))
    (is (not (schema-primitive? pos?)))
    (is (not (schema-primitive? #(> % 0)))))

  (testing "false for other Java classes"
    (is (not (schema-primitive? Integer)))))

(deftest schema-element?-test
  (testing "correctly identifies schema elements"
    (is (schema-element? s/Int))
    (is (not (schema-element? "not-a-schema"))))

  (testing "keywords are valid"
    (is (schema-element? :foo)))

  (testing "vectors are valid"
    (is (schema-element? [1 2 3])))

  (testing "maps are valid"
    (is (schema-element? {:a 1})))

  (testing "pattern instances are valid"
    (is (schema-element? (re-pattern "\\d+"))))

  (testing "schema types are valid"
    (doseq [typ [s/Str s/Int s/Num s/Bool s/Uuid s/Keyword s/Symbol]]
      (is (schema-element? typ))))

  (testing "symbols are valid"
    (is (schema-element? 'sym)))

  (testing "invalid types return false"
    (is (not (schema-element? 3.14)))
    (is (not (schema-element? 42)))
    (is (not (schema-element? nil)))
    (is (not (schema-element? Object)))))

(deftest raw-function?-test
  (testing "true for plain functions"
    (is (raw-function? inc))
    (is (raw-function? dec))
    (is (raw-function? pos?))
    (is (raw-function? even?)))

  (testing "true for anonymous functions"
    (is (raw-function? #(+ % 1)))
    (is (raw-function? (fn [x] (* x 2)))))

  (testing "true for multi-arity functions"
    (let [multi-fn (fn
                     ([x] x)
                     ([x y] (+ x y)))]
      (is (raw-function? multi-fn))))

  (testing "false for Schema wrapper instances"
    (is (not (raw-function? s/Str)))
    (is (not (raw-function? s/Int)))
    (is (not (raw-function? (s/pred pos?)))))

  (testing "false for non-functions"
    (is (not (raw-function? {})))
    (is (not (raw-function? [])))
    (is (not (raw-function? #{})))
    (is (not (raw-function? "string")))
    (is (not (raw-function? 42)))
    (is (not (raw-function? :keyword))))

  (testing "works with custom predicates"
    (let [custom-pred (fn [x] (> x 10))]
      (is (raw-function? custom-pred)))))

(deftest single-element-set?-test
  (testing "true for sets with exactly one element"
    (is (single-element-set? #{s/Str}))
    (is (single-element-set? #{42}))
    (is (single-element-set? #{:keyword}))
    (is (single-element-set? #{"string"})))

  (testing "false for empty sets"
    (is (not (single-element-set? #{}))))

  (testing "false for sets with multiple elements"
    (is (not (single-element-set? #{s/Str s/Int})))
    (is (not (single-element-set? #{1 2 3}))))

  (testing "false for non-sets"
    (is (not (single-element-set? [])))
    (is (not (single-element-set? {})))
    (is (not (single-element-set? "string")))
    (is (not (single-element-set? 42))))

  (testing "handles complex schema elements"
    (is (single-element-set? #{[s/Int]}))
    (is (single-element-set? #{{:name s/Str}}))))

(deftest valid-schema-vector-elements-test
  (testing "true for vectors with all valid schema elements"
    (is (valid-schema-vector? [s/Str]))
    (is (valid-schema-vector? [s/Int s/Bool])))

  (testing "true for empty vectors"
    (is (valid-schema-vector? [])))

  (testing "false for vectors with invalid elements"
    (is (not (valid-schema-vector? [nil])))
    (is (not (valid-schema-vector? [:keyword "string" 42]))))

  (testing "false for non-vectors"
    (is (not (valid-schema-vector? {})))
    (is (not (valid-schema-vector? #{})))
    (is (not (valid-schema-vector? "string")))
    (is (not (valid-schema-vector? 42))))

  (testing "handles nested schema vectors"
    (is (valid-schema-vector? [[s/Int s/Str]]))
    (is (valid-schema-vector? [{:name s/Str} {:id s/Int}]))))

(deftest fn-schema-vector-fn-schemas-test
  (testing "true for vectors of FnSchema instances"
    (is (fn-schema-vector? [(sc/=> sc/Int sc/Str)]))
    (is (fn-schema-vector? [(sc/=> sc/Bool sc/Int) (sc/=> sc/Str sc/Num)])))

  (testing "false for empty vectors"
    (is (not (fn-schema-vector? []))))

  (testing "false for vectors with non-FnSchema elements"
    (is (not (fn-schema-vector? [s/Str])))
    (is (not (fn-schema-vector? [s/Int s/Bool])))
    (is (not (fn-schema-vector? [(s/pred pos?)]))))

  (testing "false for mixed vectors"
    (is (not (fn-schema-vector? [(sc/=> sc/Int sc/Str) s/Str]))))

  (testing "false for non-vectors"
    (is (not (fn-schema-vector? {})))
    (is (not (fn-schema-vector? #{})))
    (is (not (fn-schema-vector? "string")))
    (is (not (fn-schema-vector? 42)))
    (is (not (fn-schema-vector? nil)))))

(deftest valid-schema-vector-mixed-elements-test
  (testing "mixed valid schema elements"
    (is (valid-schema-vector? [s/Str :keyword]))
    (is (valid-schema-vector? [s/Str {:a s/Int}]))
    (is (not (valid-schema-vector? [s/Str (Object.)])))))

(deftest fn-schema-vector-mixed-fn-schemas-test
  (testing "fn schemas mixed with non-fn elements"
    (is (fn-schema-vector? [(sc/=> sc/Int sc/Str)]))
    (is (not (fn-schema-vector? [(sc/=> sc/Int sc/Str) nil])))
    (is (not (fn-schema-vector? [inc])))))
