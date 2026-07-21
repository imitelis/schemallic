(ns schemallic.integration.schemallic.core.def-macro-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.fixtures.models.core :refer [models-sample]]
   [schemallic.integration.schemallic.aux.malli :refer [sanitize]]
   [schemallic.malli :as m]))

(deftest def-macro-test
  (testing "s/def produces a malli schema equal to the expected form"
    (doseq [[label schema malli _type] @models-sample]

      (testing label
        (is (= (sanitize (m/form schema))
               (sanitize (m/form malli))))))))

(deftest def-metadata-test
  (testing "s/def attaches :schemallic/schema and :schemallic/malli to var metadata"
    (doseq [[label _schema _malli _type] @models-sample]

      (testing label
        (let [v (ns-resolve 'schemallic.fixtures.models.schema (symbol label))
              md (meta v)]

          (is (some? v)
              (str label " var should exist"))

          (is (contains? md :schemallic/schema)
              (str label " should have :schemallic/schema"))

          (is (contains? md :schemallic/malli)
              (str label " should have :schemallic/malli"))

          (is (some? (:schemallic/malli md))
              (str label " :schemallic/malli should not be nil")))))))
