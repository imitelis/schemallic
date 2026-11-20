(ns schemallic.unit.converter.handlers-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [malli.core :as m]
   [schema.core :as sc]
   [schemallic.converter.core :refer [s->m]]
   [schemallic.converter.handlers :refer [handle-both* handle-cond-pre*
                                          handle-conditional*
                                          handle-constrained* handle-either*
                                          handle-enum* handle-eq* handle-fn*
                                          handle-fn-schema*
                                          handle-fn-schema-vector* handle-map*
                                          handle-map-of* handle-maybe*
                                          handle-pred* handle-re*
                                          handle-recursive* handle-set*
                                          handle-vector*]]
   [schemallic.core :as s]
   [schemallic.transforms.malli :refer [branches->malli var->key]]
   [schemallic.unit.converter.aux.handlers :refer [make-fn-schema
                                                   RecursiveTree schema->malli-kw]])
  (:import
   [clojure.lang ExceptionInfo]))

(deftest handle-pred*-test
  (testing "converts predicate to [:fn predicate]"
    (is (= (handle-pred* {:p? pos?}) [:fn pos?])))

  (testing "works with custom predicates"
    (let [pred even?]
      (is (= (handle-pred* {:p? pred}) [:fn pred]))))

  (testing "works with anonymous functions"
    (let [func #(> % 10)]
      (is (= (handle-pred* {:p? func}) [:fn func]))))

  (testing "works with named-like functions"
    (let [positive? (fn [x] (> x 0))]
      (is (= (handle-pred* {:p? positive?}) [:fn positive?])))))

(deftest handle-eq*-test
  (testing "literal value becomes [:= value]"
    (is (= (handle-eq* {:v 42}) [:= 42])))

  (testing "function becomes [:fn function]"
    (is (= (handle-eq* {:v inc}) [:fn inc])))

  (testing "collections become [:fn #(= % v)]"
    (doseq [collection [{:a 1} [1 2 3] #{1 2 3}]]
      (let [[schema pred-fn] (handle-eq* {:v collection})]
        (is (= schema :fn))
        (is (pred-fn collection))
        (is (not (pred-fn (if (map? collection) {:b 2}
                              (if (vector? collection) [4 5 6] #{4 5 6}))))))))

  (testing "nil becomes [:nil]"
    (is (= (handle-eq* {:v nil}) [:nil]))))

(deftest handle-enum*-test
  (testing "converts enum values to [:enum ...]"
    (is (= (handle-enum* {:vs #{1 2 3}}) [:enum 1 3 2])))

  (testing "enum of strings"
    (is (= (handle-enum* {:vs #{"a" "b"}}) [:enum "a" "b"])))

  (testing "enum with mixed types"
    (is (= (handle-enum* {:vs #{:x 42}}) [:enum :x 42])))

  (testing "enum with single element"
    (is (= (handle-enum* {:vs #{true}}) [:enum true]))))

(deftest handle-either*-test
  (testing "converts Either schemas to [:or ...]"
    (let [schema (s/either s/Str s/Int)]
      (is (= (handle-either* schema identity) [:or s/Str s/Int]))))

  (testing "applies conversion function to sub-schemas"
    (let [schema (s/either s/Int s/Str)
          input-fn #(if (= % s/Int) :int :other)]
      (is (= (handle-either* schema input-fn) [:or :int :other]))))

  (testing "works with more than two schemas"
    (let [schema (s/either s/Int s/Str s/Bool)]
      (is (= (handle-either* schema identity) [:or s/Int s/Str s/Bool]))))

  (testing "works with nested schemas"
    (let [schema (s/either [s/Int] {:a s/Str})]
      (is (= (handle-either* schema identity) [:or [s/Int] {:a s/Str}])))))

(deftest handle-both*-test
  (testing "converts Both schemas to [:and ...]"
    (let [schema (s/both s/Str (s/pred pos?))]
      (is (= (handle-both* schema identity) [:and s/Str (s/pred pos?)]))))

  (testing "applies conversion function to sub-schemas"
    (let [schema (s/both s/Int (s/pred even?))
          input-fn #(if (= % s/Int) :int %)]
      (is (= (handle-both* schema input-fn) [:and :int (s/pred even?)]))))

  (testing "works with more than two schemas"
    (let [schema (s/both s/Str (s/pred pos?) (s/pred #(> (count %) 3)))]
      (is (= (count (handle-both* schema identity)) 4)))
    (is (= :and (first (handle-both* (s/both s/Str s/Int) identity)))))

  (testing "works with nested schemas"
    (let [schema (s/both [s/Int] #{s/Int})]
      (is (= (handle-both* schema identity) [:and [s/Int] #{s/Int}])))))

(deftest handle-maybe*-test
  (testing "wraps inner schema in [:maybe ...]"
    (is (= (handle-maybe* {:schema :inner} identity) [:maybe :inner])))

  (testing "handles nil schema"
    (is (= (handle-maybe* {:schema nil} identity) [:maybe nil])))

  (testing "handles nested schema"
    (is (= (handle-maybe* {:schema [:enum 1 2]} identity) [:maybe [:enum 1 2]])))

  (testing "handles complex schema"
    (is (= (handle-maybe* {:schema [:set :int]} identity) [:maybe [:set :int]]))))

(deftest handle-cond-pre*-test
  (testing "wraps each branch in [:and [:fn pred] schema]"
    (let [schemas {:schemas [odd? s/Int even? s/Str]}]
      (is (= (handle-cond-pre* schemas identity)
             [:or [:and [:fn odd?] s/Int] [:and [:fn even?] s/Str]]))))

  (testing "works with map schemas"
    (let [schemas {:schemas [map? {:a s/Int} string? {:b s/Str}]}]
      (is (= (handle-cond-pre* schemas identity)
             [:or [:and [:fn map?] {:a s/Int}] [:and [:fn string?] {:b s/Str}]]))))

  (testing "works with nested schemas"
    (let [schemas {:schemas [odd? [s/Int] even? {:c s/Bool}]}]
      (is (= (handle-cond-pre* schemas identity)
             [:or [:and [:fn odd?] [s/Int]] [:and [:fn even?] {:c s/Bool}]]))))

  (testing "applies custom mapping function to sub-schemas"
    (let [schemas {:schemas [odd? s/Int even? s/Str]}
          input-fn #(if (= % s/Int) :int :other)]
      (is (= (handle-cond-pre* schemas input-fn)
             [:or [:and [:fn odd?] :int] [:and [:fn even?] :other]])))))

(deftest handle-cond-pre*-drops-unpaired-predicate-test
  (testing "drops unpaired trailing predicate"
    (let [schemas {:schemas [odd? s/Int even?]}]
      (is (= (handle-cond-pre* schemas identity)
             [:or [:and [:fn odd?] s/Int]])))))

(deftest handle-conditional*-test
  (testing "wraps each branch in [:and [:fn pred] schema]"
    (with-redefs [branches->malli (fn [xs] (into [:or] xs))]
      (is (= (handle-conditional* {:preds-and-schemas [[:p1 :s1] [:p2 :s2]]} identity)
             [:or [:and [:fn :p1] :s1] [:and [:fn :p2] :s2]]))))

  (testing "single branch"
    (with-redefs [branches->malli (fn [xs] (into [:or] xs))]
      (is (= (handle-conditional* {:preds-and-schemas [[:p :s]]} identity)
             [:or [:and [:fn :p] :s]]))))

  (testing "empty branches"
    (with-redefs [branches->malli (fn [xs] (into [:or] xs))]
      (is (= (handle-conditional* {:preds-and-schemas []} identity)
             [:or]))))

  (testing "multiple branches"
    (with-redefs [branches->malli (fn [xs] (into [:or] xs))]
      (is (= (handle-conditional* {:preds-and-schemas [[:p1 :s1] [:p2 :s2] [:p3 :s3]]} identity)
             [:or [:and [:fn :p1] :s1] [:and [:fn :p2] :s2] [:and [:fn :p3] :s3]])))))

(deftest handle-constrained*-test
  (testing "converts constrained schema to [:and base [:fn predicate]]"
    (let [schema (s/constrained s/Int pos?)
          input-fn identity]
      (is (= (handle-constrained* schema input-fn)
             [:and s/Int [:fn pos?]]))))

  (testing "works with non-map base schemas"
    (let [schema (s/constrained s/Str pos?)
          input-fn identity]
      (is (= (handle-constrained* schema input-fn)
             [:and s/Str [:fn pos?]]))))

  (testing "handles string length constraint"
    (let [length-fn #(> (count %) 5)
          schema (s/constrained s/Str length-fn)
          input-fn identity
          result (handle-constrained* schema input-fn)
          [_and-kw base-schema [_fn-kw pred-fn]] result]
      (is (= base-schema s/Str))
      (is (fn? pred-fn))))

  (testing "apply s/constrained to a base spec"
    (let [base s/Int
          pred even?
          schema (s/constrained base pred)
          input-fn identity
          result (handle-constrained* schema input-fn)
          [_and-kw extracted-base [_fn-kw extracted-pred]] result]
      (is (= extracted-base s/Int))
      (is (= extracted-pred even?)))))

(deftest handle-fn*-test
  (testing "wraps a named function"
    (is (= (handle-fn* inc) [:fn inc])))

  (testing "wraps an anonymous function"
    (let [func #(+ % 10)
          [_fn-kw pred] (handle-fn* func)]
      (is (fn? pred))))

  (testing "wraps a multi-arity function"
    (let [func (fn
                 ([x] x)
                 ([x y] (+ x y)))]
      (is (= (handle-fn* func) [:fn func]))))

  (testing "wraps a predicate function"
    (is (= (handle-fn* pos?) [:fn pos?]))))

(deftest handle-fn-schema*-test
  (testing "single-arity with primitives"
    (let [fs (make-fn-schema sc/Str [[sc/Int]])
          result (handle-fn-schema* fs identity)]
      (is (= result [:=> [:cat sc/Int] sc/Str]))))

  (testing "single-arity with multiple args"
    (let [fs (make-fn-schema sc/Str [[sc/Int sc/Bool sc/Keyword]])
          result (handle-fn-schema* fs identity)]
      (is (= result [:=> [:cat sc/Int sc/Bool sc/Keyword] sc/Str]))))

  (testing "multi-arity (vector) produces [:or ...]"
    (let [fs (make-fn-schema sc/Str [[sc/Int] [sc/Int sc/Str]])
          result (handle-fn-schema* fs identity)]
      (is (= result [:or [:=> [:cat sc/Int] sc/Str]
                     [:=> [:cat sc/Int sc/Str] sc/Str]]))))

  (testing "applies conversion function to sub-schemas"
    (let [fs (make-fn-schema sc/Str [[sc/Int]])
          result (handle-fn-schema* fs schema->malli-kw)]
      (is (= result [:=> [:cat :int] :string]))))

  (testing "applies conversion to complex input types"
    (let [fs (make-fn-schema sc/Str [[(sc/maybe sc/Int)]])
          result (handle-fn-schema* fs identity)]
      (is (= result [:=> [:cat (sc/maybe sc/Int)] sc/Str]))))

  (testing "multi-arity with conversion function"
    (let [fs (make-fn-schema sc/Int [[sc/Str] [sc/Str sc/Bool]])
          result (handle-fn-schema* fs schema->malli-kw)]
      (is (= result [:or [:=> [:cat :string] :int]
                     [:=> [:cat :string :boolean] :int]])))))

(deftest handle-fn-schema*-zero-args-test
  (testing "single-arity with zero args"
    (let [fs (make-fn-schema sc/Int [[]])
          result (handle-fn-schema* fs identity)]
      (is (= result [:=> [:cat] sc/Int])))))

(deftest handle-fn-schema-vector*-test
  (testing "vector of single-arity schemas"
    (let [fs1 (make-fn-schema sc/Str [[sc/Int]])
          fs2 (make-fn-schema sc/Int [[sc/Str]])
          result (handle-fn-schema-vector* [fs1 fs2] identity)]
      (is (= result [:or [:=> [:cat sc/Int] sc/Str]
                     [:=> [:cat sc/Str] sc/Int]]))))

  (testing "vector with mixed arities"
    (let [fs1 (make-fn-schema sc/Str [[sc/Int]])
          fs2 (make-fn-schema sc/Bool [[sc/Str sc/Int]])
          result (handle-fn-schema-vector* [fs1 fs2] identity)]
      (is (= result [:or [:=> [:cat sc/Int] sc/Str]
                     [:=> [:cat sc/Str sc/Int] sc/Bool]]))))

  (testing "vector with single element"
    (let [fs (make-fn-schema sc/Str [[sc/Int]])
          result (handle-fn-schema-vector* [fs] identity)]
      (is (= result [:or [:=> [:cat sc/Int] sc/Str]]))))

  (testing "applies conversion function"
    (let [fs1 (make-fn-schema sc/Str [[sc/Int]])
          fs2 (make-fn-schema sc/Bool [[sc/Str]])
          result (handle-fn-schema-vector* [fs1 fs2] schema->malli-kw)]
      (is (= result [:or [:=> [:cat :int] :string]
                     [:=> [:cat :string] :boolean]]))))

  (testing "vector of multi-arity schemas"
    (let [fs1 (make-fn-schema sc/Str [[sc/Int] [sc/Int sc/Str]])
          fs2 (make-fn-schema sc/Bool [[sc/Keyword]])
          result (handle-fn-schema-vector* [fs1 fs2] identity)]
      (is (= result [:or
                     [:or [:=> [:cat sc/Int] sc/Str] [:=> [:cat sc/Int sc/Str] sc/Str]]
                     [:=> [:cat sc/Keyword] sc/Bool]])))))

(deftest handle-recursive*-test
  (testing "derives a namespace-qualified registry keyword from a var"
    (is (= :schemallic.unit.converter.aux.handlers/RecursiveTree
           (var->key #'RecursiveTree))))

  (testing "converts a recursive schema to a self-contained [:schema {:registry ...} key]"
    (let [ref-key :schemallic.unit.converter.aux.handlers/RecursiveTree
          result (handle-recursive* (s/recursive #'RecursiveTree) s->m)]
      (is (= [:schema
              {:registry {ref-key [:map {:closed true}
                                   [:value :int]
                                   [:children [:vector [:ref ref-key]]]]}}
              ref-key]
             result))))

  (testing "the emitted form validates leaf and nested trees"
    (let [schema (handle-recursive* (s/recursive #'RecursiveTree) s->m)]
      (is (m/validate schema {:value 1 :children []}))
      (is (m/validate schema {:value 1 :children [{:value 2 :children [{:value 3 :children []}]}]})))))

(deftest handle-recursive*-non-var-error-test
  (testing "throws a clear error for non-var derefables"
    (is (thrown-with-msg? ExceptionInfo
                          #"s/recursive must reference a Var"
                          (handle-recursive* (s/recursive (atom {:x s/Int})) identity)))))

(deftest handle-re*-test
  (testing "wraps a simple regex"
    (let [re #"a.*b"]
      (is (= (str (second (handle-re* re))) (str re)))))

  (testing "wraps a regex with digits"
    (let [re #"foo\d+"]
      (is (= (str (second (handle-re* re))) (str re)))))

  (testing "wraps an empty pattern"
    (let [re #""]
      (is (= (str (second (handle-re* re))) (str re)))))

  (testing "wraps a complex regex pattern"
    (let [re #"^([a-z]+)-(\d{2,4})$"]
      (is (= (str (second (handle-re* re))) (str re))))))

(deftest handle-set*-test
  (testing "single element set"
    (is (= (handle-set* [:int] identity) [:set :int])))

  (testing "empty set"
    (is (= (handle-set* [] identity) [:set])))

  (testing "nested set schema"
    (is (= (handle-set* [[:enum 1 2]] identity) [:set [:enum 1 2]])))

  (testing "set with multiple element types"
    (is (= (handle-set* [:int :str] identity) [:set :int :str])))

  (testing "applies element-level ^{} props to each element"
    (let [s (with-meta [:int] {:schemallic/element-meta [{:min 1}]})]
      (is (= [:set [:int {:min 1}]] (handle-set* s identity))))
    (let [s (with-meta [:int] {:schemallic/element-meta [{:positive true}]})
          result (handle-set* s identity)]
      (is (= :set (first result)))
      (is (= :and (first (second result))))
      (is (= :int (second (second result)))))))

(deftest handle-vector*-test
  (let [func identity]
    (testing "single element becomes [:vector element-type]"
      (is (= (handle-vector* [:int] func) [:vector :int])))

    (testing "multiple elements become [:tuple type1 type2 ...]"
      (is (= (handle-vector* [:int :string] func) [:tuple :int :string])))

    (testing "empty vector"
      (is (= (handle-vector* [] func) [:vector])))

    (testing "nested vector"
      (is (= (handle-vector* [[:enum 1 2]] func) [:vector [:enum 1 2]])))

    (testing "applies element-level ^{} props positionally"
      (let [s (with-meta [:int] {:schemallic/element-meta [{:min 1}]})]
        (is (= [:vector [:int {:min 1}]] (handle-vector* s func))))
      (let [s (with-meta [:int :int] {:schemallic/element-meta [{:positive true} nil]})
            result (handle-vector* s func)]
        (is (= :tuple (first result)))
        (is (= :and (first (second result))))
        (is (= :int (second (second result))))
        (is (= :int (nth result 2)))))))

(deftest handle-map-of*-test
  (let [func identity]
    (testing "converts map-of to [:map-of key-type value-type]"
      (is (= (handle-map-of* {:a :int} func) [:map-of :a :int])))

    (testing "map-of with different types"
      (is (= (handle-map-of* {:k :string} func) [:map-of :k :string])))

    (testing "map-of with nested value"
      (is (= (handle-map-of* {:v [:enum 1 2]} func) [:map-of :v [:enum 1 2]])))

    (testing "empty map-of"
      (is (= (handle-map-of* {} func) [:map-of])))))

(deftest handle-map*-test
  (let [func identity]
    (testing "converts map to [:map [key schema] ...]"
      (is (= (handle-map* {:a :int :b :string} func) [:map {:closed true} [:a :int] [:b :string]])))

    (testing "map with single entry"
      (is (= (handle-map* {:x :bool} func) [:map {:closed true} [:x :bool]])))

    (testing "map with nested schema"
      (is (= (handle-map* {:y [:enum 1 2]} func) [:map {:closed true} [:y [:enum 1 2]]])))

    (testing "empty map"
      (is (= (handle-map* {} func) [:map {:closed true}])))

    (testing "handles optional keys"
      (is (= (handle-map* {(s/optional-key :name) :string} func)
             [:map {:closed true} [:name {:optional true} :string]])))

    (testing "mixed required and optional keys"
      (is (= (handle-map* {:id :int (s/optional-key :email) :string} func)
             [:map {:closed true} [:id :int] [:email {:optional true} :string]])))

    (testing "multiple optional keys"
      (is (= (handle-map* {(s/optional-key :first) :string
                           (s/optional-key :last) :string} func)
             [:map {:closed true} [:first {:optional true} :string]
              [:last {:optional true} :string]])))

    (testing "optional keys with nested schemas"
      (is (= (handle-map* {(s/optional-key :tags) [:vector :string]} func)
             [:map {:closed true} [:tags {:optional true} [:vector :string]]])))

    (testing "complex map with mixed key types"
      (is (= (handle-map* {:id :int
                           :name :string
                           (s/optional-key :email) :string
                           (s/optional-key :age) :int} func)
             [:map {:closed true} [:id :int]
              [:name :string]
              [:email {:optional true} :string]
              [:age {:optional true} :int]])))

    (testing "optional key with enum schema"
      (is (= (handle-map* {(s/optional-key :status) [:enum "active" "inactive"]} func)
             [:map {:closed true} [:status {:optional true} [:enum "active" "inactive"]]])))

    (testing "nested optional structures"
      (is (= (handle-map* {(s/optional-key :profile) {:name :string
                                                      (s/optional-key :bio) :string}} func)
             [:map {:closed true} [:profile {:optional true} {:name :string
                                                              (s/optional-key :bio) :string}]])))

    (testing "optional key ordering preserved"
      (let [input {(s/optional-key :b) :string
                   :a :int
                   (s/optional-key :c) :boolean}
            result (handle-map* input func)]
        (is (= (first result) :map))
        (is (some #(= % [:a :int]) (rest result)))
        (is (some #(= % [:b {:optional true} :string]) (rest result)))
        (is (some #(= % [:c {:optional true} :boolean]) (rest result)))))

    (testing "applies conversion function to optional key values"
      (let [convert-fn (fn [schema] (if (= schema :string) [:string {:min 1}] schema))]
        (is (= (handle-map* {(s/optional-key :name) :string} convert-fn)
               [:map {:closed true} [:name {:optional true} [:string {:min 1}]]]))))

    (testing "entry-level :schemallic/entry-meta applied to entries"
      (let [flat schema->malli-kw]
        (is (= (handle-map* (with-meta {:email s/Str}
                              {:schemallic/entry-meta {:email {:required true :doc "email"}}}) flat)
               [:map {:closed true} [:email {:required true :doc "email"} :string]]))))

    (testing "optional key with entry metadata"
      (let [flat schema->malli-kw]
        (is (= (handle-map* (with-meta {(s/optional-key :email) s/Str}
                              {:schemallic/entry-meta {(s/optional-key :email) {:description "Primary email"}}}) flat)
               [:map {:closed true} [:email {:optional true :description "Primary email"} :string]]))))

    (testing "entry-level (meta v) on IObj value takes precedence over entry-meta"
      (let [flat schema->malli-kw]
        (is (= (handle-map* (with-meta {:x (with-meta 'int {:tag "from-value"})}
                              {:schemallic/entry-meta {:x {:tag "from-entry-meta"}}}) flat)
               [:map {:closed true} [:x {:tag "from-value"} 'int]]))))))
