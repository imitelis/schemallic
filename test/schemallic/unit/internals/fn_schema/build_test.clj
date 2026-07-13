(ns schemallic.unit.internals.fn-schema.build-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [malli.core :as m]
   [schema.core :as s]
   [schemallic.internals.fn-schema.build :refer [build-fn-schema
                                                 build-multi-arity-schema]]))

(deftest build-fn-schema-test
  (testing "single-arity with all primitives"
    (is (= [:-> :int :int :int]
           (build-fn-schema s/Int [s/Int s/Int])))
    (is (= [:-> :string :string]
           (build-fn-schema s/Str [s/Str])))
    (is (= [:-> :boolean :int :string]
           (build-fn-schema s/Str [s/Bool s/Int]))))
  (testing "complex return type emits runtime conversion"
    (let [result (build-fn-schema {:id s/Int} [s/Str])]
      (is (= :string (second result)))
      (is (seq? (nth result 2))))))

(deftest build-fn-schema-valid-malli-test
  (testing "produced schemas are valid Malli"
    (doseq [[desc ret args] [["int -> int" s/Int [s/Int]]
                             ["str -> str" s/Str [s/Str]]
                             ["int,int -> int" s/Int [s/Int s/Int]]]]
      (testing desc
        (let [sch (m/schema (build-fn-schema ret args))]
          (is (some? sch))
          (is (= :-> (m/type sch))))))))

(deftest build-multi-arity-schema-test
  (testing "two arities"
    (let [result (build-multi-arity-schema
                  '((=> s/Int s/Int)
                    (=> s/Int s/Int s/Int)))]
      (is (= :function (first result)))
      (is (= 2 (count (rest result))))))
  (testing "three arities"
    (let [result (build-multi-arity-schema
                  '((=> s/Str)
                    (=> s/Str s/Int)
                    (=> s/Str s/Int s/Int)))]
      (is (= :function (first result)))
      (is (= 3 (count (rest result)))))))
