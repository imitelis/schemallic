(ns schemallic.failures-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.converter.core :refer [schema->malli]]
   [schemallic.fixtures.failures.core :refer [failures-sample]]))

(deftest schema-failures-conversion-test
  (testing "schema->malli failures conversion"
    (doseq [[label failure-schema] failures-sample]
      (testing (str "Checking: " label)
        (is (thrown? Exception (schema->malli failure-schema)))))))