(ns schemallic.schemallic.core.models-conversion-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.fixtures.models.core :refer [models-sample]]
   [schemallic.utils.converter :refer [malli=]]))

(deftest schema-models-conversion-test

  (testing "schema->malli conversion in def macro"
    (doseq [[label schema malli-schema _] @models-sample]

      (testing (str "Checking: " label)
        (is (malli= malli-schema schema))))))