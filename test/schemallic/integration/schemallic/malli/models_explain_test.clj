(ns schemallic.integration.schemallic.malli.models-explain-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.converter.core :refer [schema->malli]]
   [schemallic.fixtures.models-data.core :refer [models-data-sample]]
   [schemallic.malli :as m]))

(deftest models-data-explain-test

  (testing "Valid and invalid data against converted models using explain"
    (doseq [[label schema valid-data invalid-data] @models-data-sample]
      (let [malli (schema->malli schema)]

        (testing (str "Valid data: " label)
          (is (nil? (m/explain malli valid-data))))

        (testing (str "Invalid data: " label)
          (is (some? (m/explain malli invalid-data))))))))
