(ns schemallic.integration.schemallic.core.fn-syntax-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [malli.core :as m]
   [schemallic.integration.schemallic.aux.sandbox :refer [with-temp-ns]]))

(deftest =>-single-arity-schema-form-test
  (testing "s/defn single-arity produces :malli/schema on var"
    (with-temp-ns
      (eval (list 'schemallic.core/defn 'add ':- 'schema.core/Int
                  '[x :- schema.core/Int y :- schema.core/Int]
                  '(+ x y)))
      (let [md (meta (resolve 'add))
            malli-schema (:malli/schema md)]
        (is (some? malli-schema) ":malli/schema should be on var")
        (is (vector? malli-schema) "should be a vector")
        (is (= :-> (first malli-schema)) "should start with :->")
        (is (some? (m/schema malli-schema))
            "should be a valid Malli schema")))))

(deftest =>-multi-arity-schema-form-test
  (testing "s/defn multi-arity produces :function schema on var"
    (with-temp-ns
      (eval (list 'schemallic.core/defn 'greet ':- 'schema.core/Str
                  '([name :- schema.core/Str]
                    (str "Hello, " name))
                  '([title :- schema.core/Str name :- schema.core/Str]
                    (str "Hello, " title " " name))))
      (let [md (meta (resolve 'greet))
            malli-schema (:malli/schema md)]
        (is (some? malli-schema) ":malli/schema should be on var")
        (is (vector? malli-schema) "should be a vector")
        (is (= :function (first malli-schema)) "should start with :function")
        (is (some? (m/schema malli-schema))
            "should be a valid Malli schema")))))

(deftest =>-single-arity-validates-function-test
  (testing "s/defn single-arity function validates against its :malli/schema"
    (with-temp-ns
      (eval (list 'schemallic.core/defn 'multiply ':- 'schema.core/Int
                  '[a :- schema.core/Int b :- schema.core/Int]
                  '(* a b)))
      (let [malli-schema (:malli/schema (meta (resolve 'multiply)))]
        (is (some? malli-schema) "should have :malli/schema")
        (is (true? (m/validate malli-schema @(resolve 'multiply)))
            "function should pass validation")))))

(deftest =>-multi-arity-validates-function-test
  (testing "s/defn multi-arity function validates against its :malli/schema"
    (with-temp-ns
      (eval (list 'schemallic.core/defn 'format-name ':- 'schema.core/Str
                  '([first-name :- schema.core/Str]
                    first-name)
                  '([first-name :- schema.core/Str last-name :- schema.core/Str]
                    (str first-name " " last-name))))
      (let [malli-schema (:malli/schema (meta (resolve 'format-name)))]
        (is (some? malli-schema) "should have :malli/schema")
        (is (true? (m/validate malli-schema @(resolve 'format-name)))
            "function should pass validation")))))

(deftest =>-single-arity-schema-content-test
  (testing "s/defn single-arity :schema is a single FnSchema"
    (with-temp-ns
      (eval (list 'schemallic.core/defn 'add2 ':- 'schema.core/Int
                  '[x :- schema.core/Int y :- schema.core/Int]
                  '(+ x y)))
      (let [md (meta (resolve 'add2))
            schema-val (:schema md)]
        (is (some? schema-val) ":schema should be present")
        (is (not (vector? schema-val)) ":schema should not be a vector for single-arity")
        (is (= "schema.core.FnSchema" (.getName (class schema-val)))
            ":schema should be a FnSchema")))))

(deftest =>-multi-arity-schema-content-test
  (testing "s/defn multi-arity :schema is a vector of FnSchemas"
    (with-temp-ns
      (eval (list 'schemallic.core/defn 'greet2 ':- 'schema.core/Str
                  '([name :- schema.core/Str]
                    (str "Hello, " name))
                  '([title :- schema.core/Str name :- schema.core/Str]
                    (str "Hello, " title " " name))))
      (let [md (meta (resolve 'greet2))
            schema-val (:schema md)]
        (is (vector? schema-val) ":schema should be a vector for multi-arity")
        (is (= 2 (count schema-val)) ":schema vector should have one entry per arity")
        (is (every? #(= "schema.core.FnSchema" (.getName (class %))) schema-val)
            "every entry should be a FnSchema")))))

(deftest =>-schema-on-both-var-and-fn-test
  (testing ":schema is present on both var and fn object"
    (with-temp-ns
      (eval (list 'schemallic.core/defn 'multiply2 ':- 'schema.core/Int
                  '[a :- schema.core/Int b :- schema.core/Int]
                  '(* a b)))
      (let [var-md (meta (resolve 'multiply2))
            fn-md (meta @(resolve 'multiply2))]
        (is (some? (:schema var-md)) ":schema should be on var")
        (is (some? (:schema fn-md)) ":schema should be on fn object")
        (is (= (:schema var-md) (:schema fn-md))
            "var and fn object :schema should be equal")))))
