(ns schemallic.data-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [malli.core :as m]
   [schemallic.converter.core :refer [schema->malli]]
   [schemallic.fixtures.data.core :refer [data-sample]]))

(deftest schema-data-validation-test
  (testing "Valid and invalid data against converted schemas"
    (doseq [[label spec-schema valid-data invalid-data] data-sample]
      (let [malli-schema (schema->malli spec-schema)]
        (testing (str "Valid data: " label)
          (is (m/validate malli-schema valid-data)))
        (testing (str "Invalid data: " label)
          (is (not (m/validate malli-schema invalid-data))))))))
