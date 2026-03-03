(ns schemallic.schemallic.core.models-conversion-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.equalizer.core :refer [malli-equal?]]
   [schemallic.fixtures.models.core :refer [models-sample]]))

(deftest schema-models-conversion-test

  (testing "schema->malli conversion in def macro"
    (doseq [[label schema malli-schema _] @models-sample]

      (testing (str "Checking: " label)
        (is (malli-equal? malli-schema schema))))))