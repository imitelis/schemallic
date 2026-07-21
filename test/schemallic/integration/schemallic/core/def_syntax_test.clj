(ns schemallic.integration.schemallic.core.def-syntax-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.core :as s]
   [schemallic.integration.schemallic.aux.sandbox :refer [with-temp-ns]]))

(deftest def-syntax-error-test
  (testing "s/def with invalid syntax throws"
    (with-temp-ns
      (is (thrown? Exception
                   (eval '(schemallic.core/def foo)))))))

(deftest def-regular-with-docstring-test
  (testing "s/def with plain docstring defines var with doc"
    (with-temp-ns
      (eval '(schemallic.core/def my-val "A plain value" 42))
      (let [v (resolve 'my-val)]
        (is (= 42 @v))
        (is (= "A plain value" (:doc (meta v))))
        (is (nil? (:schemallic/schema (meta v))))))))

(deftest def-schema-docstring-test
  (testing "s/def schema with docstring preserves :doc on var"
    (with-temp-ns
      (eval (list 'schemallic.core/def 'MyVec "A vector schema" [s/Int]))
      (let [v (resolve 'MyVec)]
        (is (some? v))
        (is (= "A vector schema" (:doc (meta v))))
        (is (some? (:schemallic/schema (meta v))))
        (is (some? (:schemallic/malli (meta v))))))))
