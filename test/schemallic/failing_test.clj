(ns schemallic.failing-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.converter.core :refer [schema->malli]]
   [schemallic.fixtures.failing.core :refer [failing-sample]]))

(deftest schema-failing-conversion-test
  (testing "schema->malli failing conversions"
    (doseq [[label failing-schema] failing-sample]
      (testing (str "Checking: " label)
        (is (thrown? Exception (schema->malli failing-schema)))))))