(ns schemallic.unit.internals.defn-macro.error-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.internals.defn-macro.error :refer [compile-validation-error]]
   [schemallic.unit.internals.aux.defn-macro.error :refer [throws-msg?]])
  (:import
   [clojure.lang ExceptionInfo]))

(deftest compile-validation-error-test
  (testing "basic error message"
    (throws-msg?
     #"Compile-time validation failed"
     #(compile-validation-error 'test-fn 42 's/Str {})))

  (testing "structure information"
    (throws-msg?
     #"map"
     #(compile-validation-error 'test-fn "string" 's/Map {:structure "map"})))

  (testing "allowed values"
    (throws-msg?
     #"red"
     #(compile-validation-error 'test-fn :yellow 'Enum
                                {:allowed-values [:red :green :blue]})))

  (testing "parameter type"
    (throws-msg?
     #"parameter type"
     #(compile-validation-error 'test-fn 'x 's/Str
                                {:parameter-type 's/Int}))))

(deftest compile-validation-error-data-test
  (testing "exception data fields"
    (try
      (compile-validation-error 'test-fn 42 's/Str {:structure "map"})
      (catch ExceptionInfo e
        (let [data (ex-data e)]
          (is (= 'test-fn (:function data)))
          (is (= 42 (:return-value data)))
          (is (= 's/Str (:expected-type data)))
          (is (= "map" (:expected-structure data))))))))

(deftest compile-validation-error-edge-test
  (testing "handles various return values"
    (doseq [v [nil
               []
               {}
               {:nested {:value 1}}
               (vec (range 10))
               (fn [x] x)]]
      (throws-msg?
       #"expects"
       #(compile-validation-error 'edge-fn v 'SomeType {}))))

  (testing "allowed values edge case"
    (throws-msg?
     #"one of"
     #(compile-validation-error 'enum-test :invalid 'Enum
                                {:allowed-values [nil :a "str" 42]})))

  (testing "structure takes precedence"
    (throws-msg?
     #"set"
     #(compile-validation-error 'precedence 'val 'Type
                                {:structure "set"
                                 :allowed-values [:x :y]
                                 :parameter-type 'OtherType}))))

(deftest compile-validation-error-symbols-test
  (testing "different function symbols"
    (doseq [f ['my-fn
               'my.ns/fn
               'my-test+fn
               '*global*]]
      (throws-msg?
       #"function"
       #(compile-validation-error f 42 'Type {})))))
