(ns schemallic.schemallic.compat.models-explain-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.compat :as c]
   [schemallic.converter.core :refer [schema->malli]]
   [schemallic.fixtures.models-data.core :refer [models-data-sample]]))

(deftest models-data-explain-test

  (testing "Valid and invalid data against converted models using explain"
    (doseq [[label schema valid-data invalid-data] @models-data-sample]
      (let [malli (schema->malli schema)]

        (testing (str "Valid data: " label)
          (is (nil? (c/explain malli valid-data))))

        (testing (str "Invalid data: " label)
          (is (some? (c/explain malli invalid-data))))))))
