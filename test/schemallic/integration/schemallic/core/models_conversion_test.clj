(ns schemallic.integration.schemallic.core.models-conversion-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.fixtures.models.core :refer [models-sample]]
   [schemallic.ops :as o]))

(deftest schema-models-conversion-test

  (testing "schema->malli conversion in def macro"
    (doseq [[label schema malli-schema _] @models-sample]

      (testing (str "Checking: " label)
        (is (o/equal malli-schema schema))))))
