(ns schemallic.integration.schemallic.core.models-failures-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.converter.core :refer [schema->malli]]
   [schemallic.fixtures.failures.core :refer [failures-sample]]))

(deftest models-failures-conversion-test

  (testing "schema->malli failures conversion"
    (doseq [[label schema] @failures-sample]

      (testing (str "Checking: " label)
        (is (thrown? Exception (schema->malli schema)))))))
