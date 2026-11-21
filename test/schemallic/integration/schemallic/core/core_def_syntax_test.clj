(ns schemallic.integration.schemallic.core.core-def-syntax-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.core :as s]
   [schemallic.integration.schemallic.aux.sandbox :refer [with-temp-ns]]))

(deftest core-def-syntax-invalid-syntax-throws-test
  (testing "s/def with invalid syntax throws"
    (with-temp-ns
      (is (thrown? Exception
                   (eval '(schemallic.core/def foo)))))))

(deftest core-def-syntax-plain-docstring-test
  (testing "s/def with plain docstring defines var with doc"
    (with-temp-ns
      (eval '(schemallic.core/def my-val "A plain value" 42))
      (let [v (resolve 'my-val)]
        (is (= 42 @v))
        (is (= "A plain value" (:doc (meta v))))
        (is (not (contains? (meta v) :schemallic/schema)))))))

(deftest core-def-syntax-schema-docstring-test
  (testing "s/def schema with docstring preserves :doc on var"
    (with-temp-ns
      (eval (list 'schemallic.core/def 'MyVec "A vector schema" [s/Int]))
      (let [v (resolve 'MyVec)]
        (is (var? v))
        (is (= "A vector schema" (:doc (meta v))))
        (is (vector? (:schemallic/schema (meta v))))
        (is (vector? (:schemallic/malli (meta v))))))))
