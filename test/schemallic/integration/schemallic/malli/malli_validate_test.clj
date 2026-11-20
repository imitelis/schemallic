(ns schemallic.integration.schemallic.malli.malli-validate-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.converter.core :refer [schema->malli]]
   [schemallic.fixtures.models-data.core :refer [models-data-sample]]
   [schemallic.malli :as m]))

(deftest malli-validate-valid-invalid-test
  (testing "valid and invalid data against converted models"
    (doseq [[label schema valid-data invalid-data] @models-data-sample]
      (let [malli (schema->malli schema)]

        (testing (str "Valid data: " label)
          (is (m/validate malli valid-data)))

        (testing (str "Invalid data: " label)
          (is (not (m/validate malli invalid-data))))))))
