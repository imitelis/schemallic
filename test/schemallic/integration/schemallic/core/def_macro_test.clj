(ns schemallic.integration.schemallic.core.def-macro-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.fixtures.models.core :refer [models-sample]]
   [schemallic.ops :as o]))

(deftest def-macro-test
  (testing "s/def produces a malli schema equal to the expected form"
    (doseq [[label schema malli _type] @models-sample]

      (testing label
        (is (o/equal malli schema))))))
