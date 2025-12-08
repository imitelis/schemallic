(ns schemallic.models-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.fixtures.models.core :refer [models-sample]]
   [schemallic.utils.core :refer [malli=]]))

(deftest schema-models-conversion-test
  (testing "schema->malli conversion in def macro"
    (doseq [[label schemallic-schema malli-schema] models-sample]
      (testing (str "Checking: " label)
        (is (malli= malli-schema schemallic-schema))))))