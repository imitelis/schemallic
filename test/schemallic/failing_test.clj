(ns schemallic.failing-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.core :refer [schema->malli]]
   [schemallic.fixtures.failing.core :refer [sample-failing]]))

(deftest schema-failing-conversion-test
  (testing "schema->malli failing conversions"
    (doseq [[label failing-schema] sample-failing]
      (testing (str "Checking: " label)
        (is (thrown? Exception (schema->malli failing-schema)))))))