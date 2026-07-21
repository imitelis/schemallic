(ns schemallic.integration.schemallic.core.defn-syntax-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.integration.schemallic.aux.sandbox :refer [with-temp-ns]])
  (:import
   (java.io StringWriter)
   (clojure.lang ExceptionInfo)))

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
      (is (some? (resolve 'log-message))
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
        (binding [*out* (StringWriter.)]
          (is (nil? ((resolve 'log-message) "hello"))
              "correct arg type succeeds"))))))

(deftest defn-no-return-no-args-test
  (testing "s/defn without return type and without args compiles"
    (with-temp-ns
      (eval (list 'schemallic.core/defn 'now
                  []
                  '(System/currentTimeMillis)))
      (is (some? (resolve 'now))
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

(deftest defn-single-arity-schema-format-test
  (testing "s/defn single-arity :schema is a single FnSchema (not a vector)"
    (with-temp-ns
      (eval (list 'schemallic.core/defn 'add ':- 'schema.core/Int
                  '[x :- schema.core/Int y :- schema.core/Int]
                  '(+ x y)))
      (let [md (meta (resolve 'add))
            schema-val (:schema md)]
        (is (some? schema-val)
            ":schema should be present")
        (is (not (vector? schema-val))
            ":schema should not be a vector for single-arity")
        (is (= "schema.core.FnSchema" (.getName (class schema-val)))
            ":schema should be a FnSchema")))))

(deftest defn-multi-arity-schema-format-test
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

(deftest defn-multi-arity-runtime-validation-test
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
