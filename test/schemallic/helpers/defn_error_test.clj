(ns schemallic.helpers.defn-error-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.helpers.defn-error :refer [compile-validation-error]])
  (:import
   [clojure.lang ExceptionInfo]))

(deftest compile-validation-error-test
  (testing "Basic compile error"
    (is (thrown-with-msg?
         ExceptionInfo
         #"Compile-time validation failed: function test-fn returns 42 but expects s/Str"
         (compile-validation-error 'test-fn 42 's/Str))))

  (testing "Compile error with structure"
    (is (thrown-with-msg?
         ExceptionInfo
         #"expects s/Map \(map\)"
         (compile-validation-error 'test-fn "string" 's/Map :structure "map"))))

  (testing "Compile error with allowed values"
    (is (thrown-with-msg?
         ExceptionInfo
         #"one of \[:red :green :blue\]"
         (compile-validation-error 'test-fn :yellow 's/Enum :allowed-values [:red :green :blue]))))

  (testing "Compile error with parameter type"
    (is (thrown-with-msg?
         ExceptionInfo
         #"parameter type s/Int"
         (compile-validation-error 'test-fn 'x 's/Str :parameter-type 's/Int))))

  (testing "Exception data contains expected keys"
    (try
      (compile-validation-error 'test-fn 42 's/Str :structure "map")
      (catch ExceptionInfo e
        (let [data (ex-data e)]
          (is (= 'test-fn (:function data)))
          (is (= 42 (:return-value data)))
          (is (= 's/Str (:expected-type data)))
          (is (= "map" (:expected-structure data))))))))