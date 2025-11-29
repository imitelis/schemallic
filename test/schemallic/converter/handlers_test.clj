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

(deftest test-handle-pred
  (testing "handle-pred function"
    (testing "converts predicate to [:fn predicate]"
      (is (= (handle-pred {:p? pos?}) [:fn pos?])))

    (testing "works with custom predicates"
      (let [p even?]
        (is (= (handle-pred {:p? p}) [:fn p]))))

    (testing "works with anonymous functions"
      (let [f #(> % 10)]
        (is (= (handle-pred {:p? f}) [:fn f]))))

    (testing "works with named-like functions"
      (let [positive? (fn [x] (> x 0))]
        (is (= (handle-pred {:p? positive?}) [:fn positive?]))))))

(deftest test-handle-cond-pre
  (testing "handle-cond-pre function"
    (testing "converts primitive cond-pre schemas to [:or ...]"
      (let [s {:schemas [s/Int s/Str s/Bool]}]
        (is (= (handle-cond-pre identity s) [:or s/Int s/Str s/Bool]))))

    (testing "converts map cond-pre schemas to [:or ...]"
      (let [s {:schemas [{:a s/Int} {:b s/Str}]}]
        (is (= (handle-cond-pre identity s) [:or {:a s/Int} {:b s/Str}]))))

    (testing "works with nested schemas"
      (let [inner {:schemas [s/Int s/Str]}
            s {:schemas [inner {:c s/Bool}]}]
        (is (= (handle-cond-pre identity s)
               [:or {:schemas [s/Int s/Str]} {:c s/Bool}]))))

    (testing "applies custom mapping function to sub-schemas"
      (let [s {:schemas [s/Int s/Str]}
            f #(if (= % s/Int) :int :other)]
        (is (= (handle-cond-pre f s) [:or :int :other]))))))

(deftest test-handle-constrained
  (testing "handle-constrained function"
    (testing "converts constrained schema to [:and base [:fn predicate]]"
      (let [s (s/constrained s/Int pos?)
            f identity]
        (is (= (handle-constrained f s)
               [:and s/Int [:fn pos?]]))))

    (testing "works with non-map base schemas"
      (let [s (s/constrained s/Str pos?)
            f identity]
        (is (= (handle-constrained f s)
               [:and s/Str [:fn pos?]]))))

    (testing "handles string length constraint"
      (let [f #(> (count %) 5)
            s (s/constrained s/Str f)
            i identity
            r (handle-constrained i s)
            [_ b [_ p]] r]
        (is (= b s/Str))
        (is (fn? p))))

    (testing "apply s/constrained to a base spec"
      (let [b s/Int
            p even?
            s (s/constrained b p)
            f identity
            r (handle-constrained f s)
            [_ bc [_ fp]] r]
        (is (= bc s/Int))
        (is (= fp even?))))))

(deftest test-handle-eq
  (testing "handle-eq function"
    (testing "literal value becomes [:= value]"
      (is (= (handle-eq {:v 42}) [:= 42])))

    (testing "function becomes [:fn function]"
      (is (= (handle-eq {:v inc}) [:fn inc])))

    (testing "collections become [:fn #(= % v)]"
      (doseq [v [{:a 1} [1 2 3] #{1 2 3}]]
        (let [[t f] (handle-eq {:v v})]
          (is (= t :fn))
          (is (f v))
          (is (not (f (if (map? v) {:b 2}
                          (if (vector? v) [4 5 6] #{4 5 6}))))))))

    (testing "nil becomes [:nil]"
      (is (= (handle-eq {:v nil}) [:nil])))))

(deftest test-handle-enum
  (testing "handle-enum function"
    (testing "converts enum values to [:enum ...]"
      (is (= (handle-enum {:vs #{1 2 3}}) [:enum 1 3 2])))

    (testing "enum of strings"
      (is (= (handle-enum {:vs #{"a" "b"}}) [:enum "a" "b"])))

    (testing "enum with mixed types"
      (is (= (handle-enum {:vs #{:x 42}}) [:enum :x 42])))

    (testing "enum with single element"
      (is (= (handle-enum {:vs #{true}}) [:enum true])))))

(deftest test-handle-maybe
  (testing "handle-maybe function"
    (testing "wraps inner schema in [:maybe ...]"
      (is (= (handle-maybe identity {:schema :inner}) [:maybe :inner])))

    (testing "handles nil schema"
      (is (= (handle-maybe identity {:schema nil}) [:maybe nil])))

    (testing "handles nested schema"
      (is (= (handle-maybe identity {:schema [:enum 1 2]}) [:maybe [:enum 1 2]])))

    (testing "handles complex schema"
      (is (= (handle-maybe identity {:schema [:set :int]}) [:maybe [:set :int]])))))

(deftest test-handle-conditional
  (testing "handle-conditional function"
    (testing "extracts schemas and combines with [:or ...]"
      (with-redefs [combine-branches (fn [xs] (into [:or] xs))]
        (is (= (handle-conditional identity {:preds-and-schemas [[:p1 :s1] [:p2 :s2]]})
               [:or :s1 :s2]))))

    (testing "single branch"
      (with-redefs [combine-branches (fn [xs] (into [:or] xs))]
        (is (= (handle-conditional identity {:preds-and-schemas [[:p :s]]})
               [:or :s]))))

    (testing "empty branches"
      (with-redefs [combine-branches (fn [xs] (into [:or] xs))]
        (is (= (handle-conditional identity {:preds-and-schemas []})
               [:or]))))

    (testing "multiple branches"
      (with-redefs [combine-branches (fn [xs] (into [:or] xs))]
        (is (= (handle-conditional identity {:preds-and-schemas [[:p1 :s1] [:p2 :s2] [:p3 :s3]]})
               [:or :s1 :s2 :s3]))))))

(deftest test-handle-fn
  (testing "handle-fn function"
    (testing "wraps a named function"
      (is (= (handle-fn inc) [:fn inc])))

    (testing "wraps an anonymous function"
      (let [f #(+ % 10)
            [_ p] (handle-fn f)]
        (is (fn? p))))

    (testing "wraps a multi-arity function"
      (let [f (fn
                ([x] x)
                ([x y] (+ x y)))]
        (is (= (handle-fn f) [:fn f]))))

    (testing "wraps a predicate function"
      (is (= (handle-fn pos?) [:fn pos?])))))

(deftest test-handle-re
  (testing "handle-re function"
    (testing "wraps a simple regex"
      (let [r #"a.*b"]
        (is (= (str (second (handle-re r))) (str r)))))

    (testing "wraps a regex with digits"
      (let [r #"foo\d+"]
        (is (= (str (second (handle-re r))) (str r)))))

    (testing "wraps an empty pattern"
      (let [r #""]
        (is (= (str (second (handle-re r))) (str r)))))

    (testing "wraps a complex regex pattern"
      (let [r #"^([a-z]+)-(\d{2,4})$"]
        (is (= (str (second (handle-re r))) (str r)))))))

(deftest test-handle-set
  (testing "handle-set function"
    (testing "single element set"
      (is (= (handle-set identity [:int]) [:set :int])))

    (testing "empty set"
      (is (= (handle-set identity []) [:set])))

    (testing "nested set schema"
      (is (= (handle-set identity [[:enum 1 2]]) [:set [:enum 1 2]])))

    (testing "set with multiple element types"
      (is (= (handle-set identity [:int :str]) [:set :int :str])))))

(deftest test-handle-vector
  (testing "handle-vector function"
    (testing "single element becomes [:vector element-type]"
      (let [f identity]
        (is (= (handle-vector f [:int]) [:vector :int]))))

    (testing "multiple elements become [:tuple type1 type2 ...]"
      (let [f identity]
        (is (= (handle-vector f [:int :string]) [:tuple :int :string]))))

    (testing "empty vector"
      (let [f identity]
        (is (= (handle-vector f []) [:vector]))))

    (testing "nested vector"
      (let [f identity]
        (is (= (handle-vector f [[:enum 1 2]]) [:vector [:enum 1 2]]))))))

(deftest test-handle-map-of
  (testing "handle-map-of function"
    (testing "converts map-of to [:map-of key-type value-type]"
      (let [f identity]
        (is (= (handle-map-of f {:a :int}) [:map-of :a :int]))))

    (testing "map-of with different types"
      (let [f identity]
        (is (= (handle-map-of f {:k :string}) [:map-of :k :string]))))

    (testing "map-of with nested value"
      (let [f identity]
        (is (= (handle-map-of f {:v [:enum 1 2]}) [:map-of :v [:enum 1 2]]))))

    (testing "empty map-of"
      (let [f identity]
        (is (= (handle-map-of f {}) [:map-of]))))))

(deftest test-handle-map
  (testing "handle-map function"
    (testing "converts map to [:map [key schema] ...]"
      (let [f identity]
        (is (= (handle-map f {:a :int :b :string}) [:map [:a :int] [:b :string]]))))

    (testing "map with single entry"
      (let [f identity]
        (is (= (handle-map f {:x :bool}) [:map [:x :bool]]))))

    (testing "map with nested schema"
      (let [f identity]
        (is (= (handle-map f {:y [:enum 1 2]}) [:map [:y [:enum 1 2]]]))))

    (testing "empty map"
      (let [f identity]
        (is (= (handle-map f {}) [:map]))))))
