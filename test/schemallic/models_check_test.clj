(ns schemallic.models-check-test
  (:require
    [clojure.test :refer [deftest is testing]]
    [schemallic.core :as s]
    [schemallic.converter.core :refer [schema->malli]]
    [schemallic.fixtures.models-data.core :refer [models-data-sample]]))
  
  (deftest models-data-check-test
    (testing "Valid and invalid data against converted models using explain"
      (doseq [[label spec-schema valid-data invalid-data] models-data-sample]
        (let [malli-schema (schema->malli spec-schema)]
          (testing (str "Valid data: " label)
            (is (nil? (s/explain malli-schema valid-data))))
          (testing (str "Invalid data: " label)
            (is (some? (s/explain malli-schema invalid-data))))))))
