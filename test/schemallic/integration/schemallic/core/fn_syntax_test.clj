(ns schemallic.integration.schemallic.core.fn-syntax-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [malli.core :as m]
   [schemallic.core :as s]
   [schemallic.fixtures.functions.core :refer [functions-sample]]))

(deftest =>-produces-valid-malli-schemas-test
  (testing "s/defn functions carry :malli/schema metadata from s/=>"
    (doseq [[label valid-fn _] @functions-sample]
      (let [malli-schema (:malli/schema (meta valid-fn))]
        (testing (str label " has :malli/schema")
          (is (some? malli-schema)
              (str label " should have :malli/schema metadata from s/=>")))
        (testing (str label " schema is valid")
          (is (some? (m/schema malli-schema))
              (str label " s/=> output should be a valid Malli schema")))))))

(deftest =>-schemas-validate-functions-test
  (testing "s/=> produced schemas validate their functions"
    (doseq [[label valid-fn _] @functions-sample]
      (let [malli-schema (:malli/schema (meta valid-fn))]
        (when malli-schema
          (testing (str label " validates function object")
            (is (true? (m/validate malli-schema valid-fn))
                (str label " function should pass its s/=> schema"))))))))

(deftest =>-single-arity-schema-form-test
  (testing "s/=> single-arity produces correct Malli form"
    (let [result (s/=> s/Int s/Int s/Int)]
      (is (vector? result))
      (is (= :-> (first result)))
      (is (= 4 (count result)))
      (is (some? (m/schema result))
          "should be a valid Malli schema"))))

(deftest =>-multi-arity-schema-form-test
  (testing "s/=> multi-arity produces correct Malli form"
    (let [result (s/=> (s/=> s/Str s/Str)
                       (s/=> s/Str s/Str s/Int))]
      (is (vector? result))
      (is (= :function (first result)))
      (is (some? (m/schema result))
          "should be a valid Malli schema"))))

#_(deftest =>-def-test
  (testing "s/def with s/=> defines a Malli schema var"
    (s/def AddFn (s/=> s/Int s/Int s/Int))
    (is (vector? AddFn))
    (is (= :-> (first AddFn)))
    (is (some? (m/schema AddFn))
        "defined schema should be valid Malli")))
