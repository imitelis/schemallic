(ns schemallic.core-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.core :refer [schema->malli]]
   [schemallic.fixtures.models.core :refer [test-models]]
   [schemallic.utils.core :refer [malli=]]))

(deftest schema-conversion-test
  (testing "schema->malli conversion"
    (doseq [[label spec-schema malli-schema] test-models]
      (testing (str "Checking: " label)
        (is (malli= malli-schema (schema->malli spec-schema)))))))