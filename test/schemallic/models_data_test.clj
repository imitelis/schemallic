(ns schemallic.models-data-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.core :as s]
   [schemallic.converter.core :refer [schema->malli]]
   [schemallic.fixtures.models-data.core :refer [models-data-sample]]))

(deftest models-data-validation-test
  (testing "Valid and invalid data against converted models"
    (doseq [[label spec-schema valid-data invalid-data] models-data-sample]
      (let [malli-schema (schema->malli spec-schema)]
        (testing (str "Valid data: " label)
          (is (s/validate malli-schema valid-data)))
        (testing (str "Invalid data: " label)
          (is (not (s/validate malli-schema invalid-data))))))))
