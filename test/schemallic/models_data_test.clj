(ns schemallic.models-data-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [malli.core :as m]
   [schemallic.converter.core :refer [schema->malli]]
   [schemallic.fixtures.models-data.core :refer [models-data-sample]]))

(deftest models-data-validation-test
  (testing "Valid and invalid data against converted models"
    (doseq [[label spec-schema valid-data invalid-data] models-data-sample]
      (let [malli-schema (schema->malli spec-schema)]
        (testing (str "Valid data: " label)
          (is (m/validate malli-schema valid-data)))
        (testing (str "Invalid data: " label)
          (is (not (m/validate malli-schema invalid-data))))))))
