(ns schemallic.integration.schemallic.core.fn-schema-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [malli.core :as m]
   [schemallic.converter.core :as conv]
   [schemallic.fixtures.functions-data.core :refer [functions-data-sample]]))

(defn- apply-input
  [f input]
  (if (vector? input)
    (apply f input)
    (f input)))

(defn- rejects-input?
  [f invalid-input]
  (try
    (apply-input f invalid-input)
    false
    (catch clojure.lang.ExceptionInfo _ true)
    (catch clojure.lang.ArityException _ true)
    (catch ClassCastException _ true)))

(deftest =>-validates-fixture-functions-test
  (testing "s/=> schemas from s/defn validate fixture functions and their data"
    (doseq [[label valid-fn valid-input expected-output invalid-input] @functions-data-sample]
      (let [schema-core (:schema (meta valid-fn))
            malli-schema (when schema-core (conv/schema->malli schema-core))]
        (when malli-schema
          (testing (str label " function passes its s/=> schema")
            (is (true? (m/validate malli-schema valid-fn))
                (str label " should pass validation against its s/=> schema")))))
      (testing (str label " valid input produces expected output")
        (is (= expected-output (apply-input valid-fn valid-input))
            (str label " output mismatch")))
      (testing (str label " invalid input is rejected")
        (is (rejects-input? valid-fn invalid-input)
            (str label " should reject invalid input"))))))
