(ns schemallic.integration.schemallic.core.core-fn-schema-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [malli.core :as m]
   [schemallic.fixtures.functions-data.core :refer [functions-data-sample]]
   [schemallic.integration.schemallic.aux.core :refer [apply-input
                                                       build-malli-schema
                                                       rejects-input?]]
   [schemallic.types.registry :as registry]))

(deftest core-fn-schema-fixture-function-validation-test
  (testing "s/=> schemas from s/defn validate fixture functions and their data"
    (doseq [{:keys [label function valid-input expected-output invalid-input]} @functions-data-sample]
      (let [schema-core (:schema (meta function))
            malli-schema (when schema-core (build-malli-schema schema-core))]

        (testing (str label " function passes its s/=> schema")
          (is (m/validate malli-schema function {:registry registry/default-malli-registry})
              (str label " should pass validation against its s/=> schema")))

        (testing (str label " valid input produces expected output")
          (is (= expected-output (apply-input function valid-input))
              (str label " output mismatch")))

        (testing (str label " invalid input is rejected")
          (is (rejects-input? function invalid-input)
              (str label " should reject invalid input")))))))
