(ns schemallic.integration.schemallic.core.core-defn-valid-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schema.core]
   [schemallic.fixtures.functions.core :refer [functions-sample]]
   [schemallic.integration.schemallic.aux.core :refer [label->sym]]
   [schemallic.integration.schemallic.aux.sandbox :refer [with-temp-ns]]))

(deftest core-defn-valid-compilation-test
  (testing "valid and invalid functions against defn macros"
    (doseq [[sym valid invalid] @functions-sample]

      (testing (str "Should compile: " sym)
        (with-temp-ns
          (is (fn? (eval valid))
              (str sym " should define a function"))))

      (testing (str "Should fail: " sym)
        (with-temp-ns
          (is (thrown? Exception (eval invalid))))))))

(deftest core-defn-valid-metadata-attachment-test
  (testing "s/defn attaches :schema, :malli/schema, :raw-arglists to var"
    (doseq [[sym _valid _invalid] @functions-sample]

      (testing (str "var metadata: " sym)
        (let [fn-sym (label->sym sym)
              v (ns-resolve 'schemallic.fixtures.functions.valid fn-sym)
              md (meta v)]

          (is (var? v)
              (str sym " var should exist"))

          (is (or (instance? schema.core.FnSchema (:schema md))
                  (vector? (:schema md)))
              (str sym " should have a schema value on var"))

          (is (vector? (:malli/schema md))
              (str sym " should have :malli/schema on var"))

          (is (vector? (:raw-arglists md))
              (str sym " :raw-arglists should be a vector")))))))
