(ns schemallic.integration.schemallic.core.core-def-failed-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.converter.core :refer [schema->malli]]
   [schemallic.fixtures.models-failed.core :refer [failed-sample]]))

(deftest core-def-failed-unsupported-conversion-throws-test
  (testing "s/def with unsupported schema throws on conversion"
    (doseq [[label schema] @failed-sample]

      (testing (str label " is not convertible to malli")
        (is (thrown? Exception (schema->malli schema))
            (str label " should throw but did not"))))))
