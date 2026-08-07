(ns schemallic.unit.internals.fn-schema.parse-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schema.core :as s]
   [schemallic.internals.fn-schema.parse :refer [parse-fn-schema-args]]
   [schemallic.types.schema :refer [FnSchemaArgs]]))

(deftest parse-single-arity-test
  (testing "single arity with return type and args"
    (let [m (parse-fn-schema-args '(s/Int s/Int s/Int))]
      (is (= :single-arity (:kind m)))
      (is (= [{:return-type 's/Int :arg-types '(s/Int s/Int)}] (:arities m)))))

  (testing "single arity with no args"
    (let [m (parse-fn-schema-args '(s/Int))]
      (is (= :single-arity (:kind m)))
      (is (= [{:return-type 's/Int :arg-types '()}] (:arities m))))))

(deftest parse-multi-arity-test
  (testing "multi-arity detection and normalization"
    (let [m (parse-fn-schema-args '((=> s/Str s/Str) (=> s/Str s/Str s/Int)))]
      (is (= :multi-arity (:kind m)))
      (is (= [{:return-type 's/Str :arg-types '(s/Str)}
              {:return-type 's/Str :arg-types '(s/Str s/Int)}]
             (:arities m))))))

(deftest parse-edge-cases-test
  (testing "empty args fall through to single arity with nil return type"
    (let [m (parse-fn-schema-args '())]
      (is (= :single-arity (:kind m)))
      (is (nil? (:return-type (first (:arities m)))))))

  (testing "qualified inner => is not multi-arity detection"
    (let [m (parse-fn-schema-args '((s/=> s/Str s/Str) s/Int))]
      (is (= :single-arity (:kind m)))
      (is (= '(s/=> s/Str s/Str) (:return-type (first (:arities m))))))))

(deftest parse-fn-schema-args-conforms-test
  (testing "every supported shape conforms to FnSchemaArgs"
    (doseq [[desc args] [["single primitive" '(s/Int s/Int s/Int)]
                         ["single no args" '(s/Int)]
                         ["multi-arity" '((=> s/Str s/Str) (=> s/Str s/Str s/Int))]
                         ["complex single" '({:id s/Int} s/Str)]]]
      (let [m (parse-fn-schema-args args)]
        (is (= m (s/validate FnSchemaArgs m))
            (str desc " should conform to FnSchemaArgs"))))))
