(ns schemallic.converter.helpers-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schema.core :as s]
   [schemallic.converter.helpers :refer [bare-function? malli-schema?
                                         map-of-schema? single-element-set?
                                         valid-schema-vector? wrap-bare-type?]]))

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
    (is (map-of-schema? {#{s/Bool} s/Any}))))

(deftest single-element-set?-test
  (testing "True for sets with exactly one element"
    (is (single-element-set? #{s/Str}))
    (is (single-element-set? #{42}))
    (is (single-element-set? #{:keyword}))
    (is (single-element-set? #{"string"})))

  (testing "False for empty sets"
    (is (not (single-element-set? #{}))))

  (testing "False for sets with multiple elements"
    (is (not (single-element-set? #{s/Str s/Int})))
    (is (not (single-element-set? #{1 2 3}))))

  (testing "False for non-sets"
    (is (not (single-element-set? [])))
    (is (not (single-element-set? {})))
    (is (not (single-element-set? "string")))
    (is (not (single-element-set? 42))))

  (testing "Handles complex schema elements"
    (is (single-element-set? #{[s/Int]}))
    (is (single-element-set? #{{:name s/Str}}))))

(deftest valid-schema-vector?-test
  (testing "True for vectors with all valid schema elements"
    (is (valid-schema-vector? [s/Str]))
    (is (valid-schema-vector? [s/Int s/Bool])))

  (testing "True for empty vectors"
    (is (valid-schema-vector? [])))

  (testing "False for vectors with invalid elements"
    (is (not (valid-schema-vector? [nil])))
    (is (not (valid-schema-vector? [:keyword "string" 42]))))

  (testing "False for non-vectors"
    (is (not (valid-schema-vector? {})))
    (is (not (valid-schema-vector? #{})))
    (is (not (valid-schema-vector? "string")))
    (is (not (valid-schema-vector? 42))))

  (testing "Handles nested schema vectors"
    (is (valid-schema-vector? [[s/Int s/Str]]))
    (is (valid-schema-vector? [{:name s/Str} {:id s/Int}]))))

(deftest bare-function?-test
  (testing "True for plain functions"
    (is (bare-function? inc))
    (is (bare-function? dec))
    (is (bare-function? pos?))
    (is (bare-function? even?)))

  (testing "True for anonymous functions"
    (is (bare-function? #(+ % 1)))
    (is (bare-function? (fn [x] (* x 2)))))

  (testing "True for multi-arity functions"
    (let [multi-fn (fn
                     ([x] x)
                     ([x y] (+ x y)))]
      (is (bare-function? multi-fn))))

  (testing "False for Schema wrapper instances"
    (is (not (bare-function? s/Str)))
    (is (not (bare-function? s/Int)))
    (is (not (bare-function? (s/pred pos?)))))

  (testing "False for non-functions"
    (is (not (bare-function? {})))
    (is (not (bare-function? [])))
    (is (not (bare-function? #{})))
    (is (not (bare-function? "string")))
    (is (not (bare-function? 42)))
    (is (not (bare-function? :keyword))))

  (testing "Works with custom predicates"
    (let [custom-pred (fn [x] (> x 10))]
      (is (bare-function? custom-pred)))))

(deftest wrap-bare-type?-test
  (testing "True when result is keyword and input was not a primitive"
    (is (wrap-bare-type? s/Str :string))
    (is (wrap-bare-type? s/Int :int))
    (is (wrap-bare-type? s/Bool :boolean))

    (is (wrap-bare-type? {:name s/Str} :map))
    (is (wrap-bare-type? [s/Str s/Int] :vector))
    (is (wrap-bare-type? #{s/Str} :set)))

  (testing "False when result is keyword but input was already a primitive"
    (is (not (wrap-bare-type? :string :string)))
    (is (not (wrap-bare-type? :int :int)))
    (is (not (wrap-bare-type? :boolean :boolean)))
    (is (not (wrap-bare-type? :keyword :keyword)))
    (is (not (wrap-bare-type? :uuid :uuid))))

  (testing "False when result is not a keyword"
    (is (not (wrap-bare-type? s/Str [:string])))
    (is (not (wrap-bare-type? {:name s/Str} [:map [:name :string]])))
    (is (not (wrap-bare-type? [s/Int] [:vector :int])))

    (is (not (wrap-bare-type? s/Str {:type :string})))

    (is (not (wrap-bare-type? s/Str "string")))
    (is (not (wrap-bare-type? s/Int 42))))

  (testing "True when result is non-primitive keyword"
    (is (wrap-bare-type? {:data s/Any} :any))
    (is (wrap-bare-type? s/Str :custom-type)))

  (testing "Complex schema inputs"
    (is (wrap-bare-type? (s/maybe s/Str) :string))
    (is (wrap-bare-type? (s/conditional string? s/Str) :string))

    (let [custom-pred (fn [x] (> x 0))]
      (is (wrap-bare-type? custom-pred :fn)))))