(ns schemallic.helpers.converter-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.helpers.converter :refer [handle-conditional
                                         handle-enum
                                         handle-eq
                                         handle-fn
                                         handle-map
                                         handle-map-of
                                         handle-maybe
                                         handle-re
                                         handle-set
                                         handle-vector]]
   [schemallic.helpers.malli :refer [combine-branches]]))

(deftest test-handle-eq
  (testing "handle-eq function"
    (testing "literal value becomes [:= value]"
      (is (= (handle-eq {:v 42}) [:= 42])))
    (testing "function becomes [:fn function]"
      (is (= (handle-eq {:v inc}) [:fn inc])))
    (testing "collections become [:fn #(= % v)]"
      (doseq [v [{:a 1} [1 2 3] #{1 2 3}]]
        (let [[tag f] (handle-eq {:v v})]
          (is (= tag :fn))
          (is (f v))
          (is (not (f (if (map? v) {:b 2}
                          (if (vector? v) [4 5 6] #{4 5 6}))))))))
    (testing "nil becomes [:nil]"
      (is (= (handle-eq {:v nil}) [:nil])))))

(deftest test-handle-enum
  (testing "handle-enum function"
    (testing "converts enum values to [:enum ...]"
      (is (= (handle-enum {:vs #{1 2 3}}) [:enum 1 3 2])))))

(deftest test-handle-maybe
  (testing "handle-maybe function"
    (testing "wraps inner schema in [:maybe ...]"
      (let [f identity]
        (is (= (handle-maybe f {:schema :inner}) [:maybe :inner]))))))

(deftest test-handle-conditional
  (testing "handle-conditional function"
    (testing "extracts schemas and combines with [:or ...]"
      (let [f identity
            s {:preds-and-schemas [[:p1 :s1] [:p2 :s2]]}]
        (with-redefs [combine-branches (fn [xs] (into [:or] xs))]
          (is (= (handle-conditional f s) [:or :s1 :s2])))))))

(deftest test-handle-fn
  (testing "handle-fn function"
    (testing "wraps function in [:fn ...]"
      (let [f inc]
        (is (= (handle-fn f) [:fn inc]))))))

(deftest test-handle-re
  (testing "handle-re function"
    (testing "wraps regex pattern in [:re ...]"
      (let [r #"a.*b"]
        (is (= (str (second (handle-re r))) (str r)))))))

(deftest test-handle-set
  (testing "handle-set function"
    (testing "converts set to [:set element-type]"
      (let [f identity]
        (is (= (handle-set f [:int]) [:set :int]))))))

(deftest test-handle-vector
  (testing "handle-vector function"
    (testing "single element becomes [:vector element-type]"
      (let [f identity]
        (is (= (handle-vector f [:int]) [:vector :int]))))
    (testing "multiple elements become [:tuple type1 type2 ...]"
      (let [f identity]
        (is (= (handle-vector f [:int :string]) [:tuple :int :string]))))))

(deftest test-handle-map
  (testing "handle-map function"
    (testing "converts map to [:map [key schema] ...]"
      (let [f identity]
        (is (= (handle-map f {:a :int :b :string}) [:map [:a :int] [:b :string]]))))))

(deftest test-handle-map-of
  (testing "handle-map-of function"
    (testing "converts map-of to [:map-of key-type value-type]"
      (let [f identity]
        (is (= (handle-map-of f {:a :int}) [:map-of :a :int]))))))