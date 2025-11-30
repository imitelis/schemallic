(ns schemallic.models-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.core :refer [schema->malli]]
   [schemallic.fixtures.models.core :refer [models-sample]]
   [schemallic.utils.core :refer [malli=]]))

(deftest schema-successful-conversion-test
  (testing "schema->malli conversion"
    (doseq [[label spec-schema malli-schema] models-sample]
      (testing (str "Checking: " label)
        (is (malli= malli-schema (schema->malli spec-schema)))))))