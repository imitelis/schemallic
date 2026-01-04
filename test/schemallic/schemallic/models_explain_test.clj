(ns schemallic.schemallic.models-explain-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.converter.core :refer [schema->malli]]
   [schemallic.core :as s]
   [schemallic.fixtures.models-data.core :refer [models-data-sample]]))

(deftest models-data-explain-test
  (testing "Valid and invalid data against converted models using explain"
    (doseq [[label schema valid-data invalid-data] @models-data-sample]
      (let [malli (schema->malli schema)]
        (testing (str "Valid data: " label)
          (is (nil? (s/explain malli valid-data))))
        (testing (str "Invalid data: " label)
          (is (some? (s/explain malli invalid-data))))))))
