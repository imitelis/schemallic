(ns schemallic.integration.schemallic.core.defn-syntax-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.integration.schemallic.aux.sandbox :refer [with-temp-ns]]))

(deftest defn-zero-arg-test
  (testing "s/defn with zero arguments compiles and runs"
    (with-temp-ns
      (eval (list 'schemallic.core/defn 'get-version ':- 'schema.core/Str
                  [] "1.0.0"))
      (is (= "1.0.0" ((resolve 'get-version)))))))

(deftest defn-no-return-type-test
  (testing "s/defn without :- return type compiles"
    (with-temp-ns
      (eval (list 'schemallic.core/defn 'log-message
                  '[msg :- schema.core/Str]
                  '(println msg)))
      (is (some? (resolve 'log-message))))))

(deftest defn-no-return-no-args-test
  (testing "s/defn without return type and without args compiles"
    (with-temp-ns
      (eval (list 'schemallic.core/defn 'now
                  []
                  '(System/currentTimeMillis)))
      (is (some? (resolve 'now))))))
