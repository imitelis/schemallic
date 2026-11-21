(ns schemallic.integration.schemallic.core.core-defn-syntax-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schema.core]
   [schemallic.integration.schemallic.aux.sandbox :refer [with-temp-ns]])
  (:import
   (clojure.lang ExceptionInfo)
   (java.io StringWriter)))

(deftest core-defn-syntax-zero-arg-test
  (testing "s/defn with zero arguments compiles and runs"
    (with-temp-ns
      (eval (list 'schemallic.core/defn 'get-version ':- 'schema.core/Str
                  [] "1.0.0"))
      (is (= "1.0.0" ((resolve 'get-version)))))))

(deftest core-defn-syntax-no-return-type-test
  (testing "s/defn without :- return type compiles"
    (with-temp-ns
      (eval (list 'schemallic.core/defn 'log-message
                  '[msg :- schema.core/Str]
                  '(println msg)))
      (is (var? (resolve 'log-message))
          "var should exist")

      (testing "no schema metadata when return type is absent"
        (let [md (meta (resolve 'log-message))]
          (is (not (contains? md :malli/schema))
              "no :malli/schema on var")
          (is (not (contains? md :schema))
              "no :schema on var")
          (is (not (contains? md :raw-arglists))
              "no :raw-arglists on var")))

      (testing "no schema metadata on fn object"
        (let [fn-md (meta @(resolve 'log-message))]
          (is (not (contains? fn-md :schema))
              "no :schema on fn object")))

      (testing "arg validation still fires"
        (is (thrown? ExceptionInfo
                     ((resolve 'log-message) 42))
            "wrong arg type throws")
        (let [out (StringWriter.)]
          (binding [*out* out]
            (is (= nil ((resolve 'log-message) "hello"))
                "correct arg type succeeds"))
          (is (= "hello" (.trim (str out)))
              "correct arg type prints message"))))))

(deftest core-defn-syntax-no-return-no-args-test
  (testing "s/defn without return type and without args compiles"
    (with-temp-ns
      (eval (list 'schemallic.core/defn 'now
                  []
                  '(System/currentTimeMillis)))
      (is (var? (resolve 'now))
          "var should exist")

      (testing "no schema metadata when return type is absent"
        (let [md (meta (resolve 'now))]
          (is (not (contains? md :malli/schema))
              "no :malli/schema on var")
          (is (not (contains? md :schema))
              "no :schema on var")
          (is (not (contains? md :raw-arglists))
              "no :raw-arglists on var")))

      (testing "function returns body value"
        (let [result ((resolve 'now))]
          (is (integer? result)
              "should return a timestamp integer"))))))

(deftest core-defn-syntax-single-arity-schema-format-test
  (testing "s/defn single-arity :schema is a single FnSchema (not a vector)"
    (with-temp-ns
      (eval (list 'schemallic.core/defn 'add ':- 'schema.core/Int
                  '[x :- schema.core/Int y :- schema.core/Int]
                  '(+ x y)))
      (let [md (meta (resolve 'add))
            schema-val (:schema md)]
        (is (not (vector? schema-val))
            ":schema should not be a vector for single-arity")
        (is (= "schema.core.FnSchema" (.getName (class schema-val)))
            ":schema should be a FnSchema")))))

(deftest core-defn-syntax-multi-arity-schema-format-test
  (testing "s/defn multi-arity :schema is a vector of FnSchemas"
    (with-temp-ns
      (eval (list 'schemallic.core/defn 'greet ':- 'schema.core/Str
                  '([name :- schema.core/Str]
                    (str "Hello, " name))
                  '([title :- schema.core/Str name :- schema.core/Str]
                    (str "Hello, " title " " name))))
      (let [md (meta (resolve 'greet))
            schema-val (:schema md)]
        (is (vector? schema-val)
            ":schema should be a vector for multi-arity")
        (is (= 2 (count schema-val))
            ":schema vector should have one entry per arity")
        (is (every? #(= "schema.core.FnSchema" (.getName (class %))) schema-val)
            "every entry should be a FnSchema")))))

(deftest core-defn-syntax-multi-arity-runtime-validation-test
  (testing "s/defn multi-arity validates args at runtime"
    (with-temp-ns
      (eval (list 'schemallic.core/defn 'greet2 ':- 'schema.core/Str
                  '([name :- schema.core/Str]
                    (str "Hello, " name))
                  '([title :- schema.core/Str name :- schema.core/Str]
                    (str "Hello, " title " " name))))

      (testing "correct arg types succeed"
        (is (= "Hello, Alice" ((resolve 'greet2) "Alice")))
        (is (= "Hello, Dr. Smith" ((resolve 'greet2) "Dr." "Smith"))))

      (testing "wrong arg types throw"
        (is (thrown? ExceptionInfo
                     ((resolve 'greet2) 42)))
        (is (thrown? ExceptionInfo
                     ((resolve 'greet2) 42 "Smith")))))))

(deftest core-defn-syntax-single-arity-schema-content-test
  (testing "s/defn single-arity :schema contains correct return and arg types"
    (with-temp-ns
      (eval (list 'schemallic.core/defn 'add ':- 'schema.core/Int
                  '[x :- schema.core/Int y :- schema.core/Int]
                  '(+ x y)))
      (let [md (meta (resolve 'add))
            schema-val (:schema md)]
        (is (instance? schema.core.FnSchema schema-val)
            ":schema should be a FnSchema")
        (is (= 1 (count (:input-schemas schema-val)))
            "should have 1 arity group")
        (is (= 2 (count (first (:input-schemas schema-val))))
            "arity should have 2 args")))))

(deftest core-defn-syntax-multi-arity-schema-content-test
  (testing "s/defn multi-arity :schema entries contain correct types per arity"
    (with-temp-ns
      (eval (list 'schemallic.core/defn 'greet3 ':- 'schema.core/Str
                  '([name :- schema.core/Str]
                    (str "Hello, " name))
                  '([title :- schema.core/Str name :- schema.core/Str]
                    (str "Hello, " title " " name))))
      (let [md (meta (resolve 'greet3))
            schema-val (:schema md)]
        (is (vector? schema-val))
        (let [arity1 (first schema-val)
              arity2 (second schema-val)]
          (is (instance? schema.core.FnSchema arity1))
          (is (instance? schema.core.FnSchema arity2))
          (is (= 1 (count (first (:input-schemas arity1))))
              "first arity has 1 arg")
          (is (= 2 (count (first (:input-schemas arity2))))
              "second arity has 2 args"))))))

(deftest core-defn-syntax-schema-on-fn-object-test
  (testing ":schema is present on both var and fn object"
    (with-temp-ns
      (eval (list 'schemallic.core/defn 'multiply ':- 'schema.core/Int
                  '[a :- schema.core/Int b :- schema.core/Int]
                  '(* a b)))
      (let [var-md (meta (resolve 'multiply))
            fn-md (meta @(resolve 'multiply))]
        (is (instance? schema.core.FnSchema (:schema var-md))
            ":schema should be on var")
        (is (instance? schema.core.FnSchema (:schema fn-md))
            ":schema should be on fn object")
        (is (= (:schema var-md) (:schema fn-md))
            "var and fn object :schema should be equal")))))
