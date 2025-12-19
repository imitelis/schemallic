(ns schemallic.converter.handlers-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schema.core :as s]
   [schemallic.converter.handlers :refer [handle-cond-pre
                                          handle-conditional
                                          handle-constrained
                                          handle-enum
                                          handle-eq
                                          handle-fn
                                          handle-map
                                          handle-map-of
                                          handle-maybe
                                          handle-pred
                                          handle-re
                                          handle-set
                                          handle-vector]]
   [schemallic.converter.helpers :refer [combine-branches]]))

(deftest handle-pred-test
  (testing "handle-pred function"
    (testing "Converts predicate to [:fn predicate]"
      (is (= (handle-pred {:p? pos?}) [:fn pos?])))

    (testing "Works with custom predicates"
      (let [pred even?]
        (is (= (handle-pred {:p? pred}) [:fn pred]))))

    (testing "Works with anonymous functions"
      (let [func #(> % 10)]
        (is (= (handle-pred {:p? func}) [:fn func]))))

    (testing "Works with named-like functions"
      (let [positive? (fn [x] (> x 0))]
        (is (= (handle-pred {:p? positive?}) [:fn positive?]))))))

(deftest handle-cond-pre-test
  (testing "handle-cond-pre function"
    (testing "Converts primitive cond-pre schemas to [:or ...]"
      (let [schemas {:schemas [s/Int s/Str s/Bool]}]
        (is (= (handle-cond-pre identity schemas) [:or s/Int s/Str s/Bool]))))

    (testing "Converts map cond-pre schemas to [:or ...]"
      (let [schemas {:schemas [{:a s/Int} {:b s/Str}]}]
        (is (= (handle-cond-pre identity schemas) [:or {:a s/Int} {:b s/Str}]))))

    (testing "Works with nested schemas"
      (let [inner {:schemas [s/Int s/Str]}
            schemas {:schemas [inner {:c s/Bool}]}]
        (is (= (handle-cond-pre identity schemas)
               [:or {:schemas [s/Int s/Str]} {:c s/Bool}]))))

    (testing "Applies custom mapping function to sub-schemas"
      (let [schemas {:schemas [s/Int s/Str]}
            input-fn #(if (= % s/Int) :int :other)]
        (is (= (handle-cond-pre input-fn schemas) [:or :int :other]))))))

(deftest handle-constrained-test
  (testing "handle-constrained function"
    (testing "Converts constrained schema to [:and base [:fn predicate]]"
      (let [schema (s/constrained s/Int pos?)
            input-fn identity]
        (is (= (handle-constrained input-fn schema)
               [:and s/Int [:fn pos?]]))))

    (testing "Works with non-map base schemas"
      (let [schema (s/constrained s/Str pos?)
            input-fn identity]
        (is (= (handle-constrained input-fn schema)
               [:and s/Str [:fn pos?]]))))

    (testing "Handles string length constraint"
      (let [length-fn #(> (count %) 5)
            schema (s/constrained s/Str length-fn)
            input-fn identity
            result (handle-constrained input-fn schema)
            [_ base-schema [_ pred-fn]] result]
        (is (= base-schema s/Str))
        (is (fn? pred-fn))))

    (testing "Apply s/constrained to a base spec"
      (let [base s/Int
            pred even?
            schema (s/constrained base pred)
            input-fn identity
            result (handle-constrained input-fn schema)
            [_ extracted-base [_ extracted-pred]] result]
        (is (= extracted-base s/Int))
        (is (= extracted-pred even?))))))

(deftest handle-eq-test
  (testing "handle-eq function"
    (testing "Literal value becomes [:= value]"
      (is (= (handle-eq {:v 42}) [:= 42])))

    (testing "Function becomes [:fn function]"
      (is (= (handle-eq {:v inc}) [:fn inc])))

    (testing "Collections become [:fn #(= % v)]"
      (doseq [collection [{:a 1} [1 2 3] #{1 2 3}]]
        (let [[type pred-fn] (handle-eq {:v collection})]
          (is (= type :fn))
          (is (pred-fn collection))
          (is (not (pred-fn (if (map? collection) {:b 2}
                                (if (vector? collection) [4 5 6] #{4 5 6}))))))))

    (testing "Nil becomes [:nil]"
      (is (= (handle-eq {:v nil}) [:nil])))))

(deftest handle-enum-test
  (testing "handle-enum function"
    (testing "Converts enum values to [:enum ...]"
      (is (= (handle-enum {:vs #{1 2 3}}) [:enum 1 3 2])))

    (testing "Enum of strings"
      (is (= (handle-enum {:vs #{"a" "b"}}) [:enum "a" "b"])))

    (testing "Enum with mixed types"
      (is (= (handle-enum {:vs #{:x 42}}) [:enum :x 42])))

    (testing "Enum with single element"
      (is (= (handle-enum {:vs #{true}}) [:enum true])))))

(deftest handle-maybe-test
  (testing "handle-maybe function"
    (testing "Wraps inner schema in [:maybe ...]"
      (is (= (handle-maybe identity {:schema :inner}) [:maybe :inner])))

    (testing "Handles nil schema"
      (is (= (handle-maybe identity {:schema nil}) [:maybe nil])))

    (testing "Handles nested schema"
      (is (= (handle-maybe identity {:schema [:enum 1 2]}) [:maybe [:enum 1 2]])))

    (testing "Handles complex schema"
      (is (= (handle-maybe identity {:schema [:set :int]}) [:maybe [:set :int]])))))

(deftest handle-conditional-test
  (testing "handle-conditional function"
    (testing "Extracts schemas and combines with [:or ...]"
      (with-redefs [combine-branches (fn [xs] (into [:or] xs))]
        (is (= (handle-conditional identity {:preds-and-schemas [[:p1 :s1] [:p2 :s2]]})
               [:or :s1 :s2]))))

    (testing "Single branch"
      (with-redefs [combine-branches (fn [xs] (into [:or] xs))]
        (is (= (handle-conditional identity {:preds-and-schemas [[:p :s]]})
               :s))))

    (testing "Empty branches"
      (with-redefs [combine-branches (fn [xs] (into [:or] xs))]
        (is (= (handle-conditional identity {:preds-and-schemas []})
               [:any]))))

    (testing "Multiple branches"
      (with-redefs [combine-branches (fn [xs] (into [:or] xs))]
        (is (= (handle-conditional identity {:preds-and-schemas [[:p1 :s1] [:p2 :s2] [:p3 :s3]]})
               [:or :s1 :s2 :s3]))))))

(deftest handle-fn-test
  (testing "handle-fn function"
    (testing "Wraps a named function"
      (is (= (handle-fn inc) [:fn inc])))

    (testing "Wraps an anonymous function"
      (let [func #(+ % 10)
            [_ pred] (handle-fn func)]
        (is (fn? pred))))

    (testing "Wraps a multi-arity function"
      (let [func (fn
                   ([x] x)
                   ([x y] (+ x y)))]
        (is (= (handle-fn func) [:fn func]))))

    (testing "Wraps a predicate function"
      (is (= (handle-fn pos?) [:fn pos?])))))

(deftest handle-re-test
  (testing "handle-re function"
    (testing "Wraps a simple regex"
      (let [re #"a.*b"]
        (is (= (str (second (handle-re re))) (str re)))))

    (testing "Wraps a regex with digits"
      (let [re #"foo\d+"]
        (is (= (str (second (handle-re re))) (str re)))))

    (testing "Wraps an empty pattern"
      (let [re #""]
        (is (= (str (second (handle-re re))) (str re)))))

    (testing "Wraps a complex regex pattern"
      (let [re #"^([a-z]+)-(\d{2,4})$"]
        (is (= (str (second (handle-re re))) (str re)))))))

(deftest handle-set-test
  (testing "handle-set function"
    (testing "Single element set"
      (is (= (handle-set identity [:int]) [:set :int])))

    (testing "Empty set"
      (is (= (handle-set identity []) [:set])))

    (testing "Nested set schema"
      (is (= (handle-set identity [[:enum 1 2]]) [:set [:enum 1 2]])))

    (testing "Set with multiple element types"
      (is (= (handle-set identity [:int :str]) [:set :int :str])))))

(deftest handle-vector-test
  (testing "handle-vector function"
    (testing "Single element becomes [:vector element-type]"
      (let [func identity]
        (is (= (handle-vector func [:int]) [:vector :int]))))

    (testing "Multiple elements become [:tuple type1 type2 ...]"
      (let [func identity]
        (is (= (handle-vector func [:int :string]) [:tuple :int :string]))))

    (testing "Empty vector"
      (let [func identity]
        (is (= (handle-vector func []) [:vector]))))

    (testing "Nested vector"
      (let [func identity]
        (is (= (handle-vector func [[:enum 1 2]]) [:vector [:enum 1 2]]))))))

(deftest handle-map-of-test
  (testing "handle-map-of function"
    (testing "Converts map-of to [:map-of key-type value-type]"
      (let [func identity]
        (is (= (handle-map-of func {:a :int}) [:map-of :a :int]))))

    (testing "Map-of with different types"
      (let [func identity]
        (is (= (handle-map-of func {:k :string}) [:map-of :k :string]))))

    (testing "Map-of with nested value"
      (let [func identity]
        (is (= (handle-map-of func {:v [:enum 1 2]}) [:map-of :v [:enum 1 2]]))))

    (testing "Empty map-of"
      (let [func identity]
        (is (= (handle-map-of func {}) [:map-of]))))))

(deftest handle-map-test
  (testing "handle-map function"
    (testing "Converts map to [:map [key schema] ...]"
      (let [func identity]
        (is (= (handle-map func {:a :int :b :string}) [:map [:a :int] [:b :string]]))))

    (testing "Map with single entry"
      (let [func identity]
        (is (= (handle-map func {:x :bool}) [:map [:x :bool]]))))

    (testing "Map with nested schema"
      (let [func identity]
        (is (= (handle-map func {:y [:enum 1 2]}) [:map [:y [:enum 1 2]]]))))

    (testing "Empty map"
      (let [func identity]
        (is (= (handle-map func {}) [:map]))))))
