(ns schemallic.schemallic.models-data-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.converter.core :refer [schema->malli]]
   [schemallic.core :as s]
   [schemallic.fixtures.models-data.core :refer [models-data-sample]]))

(deftest models-data-validation-test
  (testing "Valid and invalid data against converted models"
    (doseq [[label schema valid-data invalid-data] @models-data-sample]
      (let [malli (schema->malli schema)]
        (testing (str "Valid data: " label)
          (is (s/validate malli valid-data)))
        (testing (str "Invalid data: " label)
          (is (not (s/validate malli invalid-data))))))))
