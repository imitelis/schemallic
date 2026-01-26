(ns schemallic.schemallic.compat.models-validate-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.compat :as c]
   [schemallic.converter.core :refer [schema->malli]]
   [schemallic.fixtures.models-data.core :refer [models-data-sample]]))

(deftest models-data-validation-test

  (testing "Valid and invalid data against converted models"
    (doseq [[label schema valid-data invalid-data] @models-data-sample]
      (let [malli (schema->malli schema)]

        (testing (str "Valid data: " label)
          (is (c/validate malli valid-data)))

        (testing (str "Invalid data: " label)
          (is (not (c/validate malli invalid-data))))))))
