(ns schemallic.integration.schemallic.core.defn-valid-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.fixtures.functions.core :refer [functions-sample]]
   [schemallic.integration.schemallic.aux.core :refer [label->sym]]
   [schemallic.integration.schemallic.aux.sandbox :refer [with-temp-ns]]))

(deftest defn-valid-test
  (testing "Valid and invalid functions against defn macros"
    (doseq [[sym valid invalid] @functions-sample]

      (testing (str "Should compile: " sym)
        (with-temp-ns
          (is (try
                (eval valid)
                true
                (catch Exception e
                  (println "Valid function failed:" (.getMessage e))
                  false)))))

      (testing (str "Should fail: " sym)
        (with-temp-ns
          (is (thrown? Exception (eval invalid))))))))

(deftest defn-metadata-test
  (testing "s/defn attaches :schema, :malli/schema, :raw-arglists to var"
    (doseq [[sym _valid _invalid] @functions-sample]

      (testing (str "var metadata: " sym)
        (let [fn-sym (label->sym sym)
              v (ns-resolve 'schemallic.fixtures.functions.valid fn-sym)
              md (meta v)]

          (is (some? v)
              (str sym " var should exist"))

          (is (some? (:schema md))
              (str sym " should have :schema on var"))

          (is (some? (:malli/schema md))
              (str sym " should have :malli/schema on var"))

          (is (some? (:raw-arglists md))
              (str sym " should have :raw-arglists on var"))

          (is (vector? (:raw-arglists md))
              (str sym " :raw-arglists should be a vector")))))))
