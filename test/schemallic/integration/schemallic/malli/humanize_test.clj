(ns schemallic.integration.schemallic.malli.humanize-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.converter.core :refer [schema->malli]]
   [schemallic.fixtures.models-data.core :refer [models-data-sample]]
   [schemallic.integration.schemallic.aux.malli :refer [contains-strings?]]
   [schemallic.malli :as m]))

(deftest models-data-humanize-test
  (testing "valid and invalid data against converted models using humanize"
    (doseq [[label schema valid-data invalid-data] @models-data-sample]
      (let [malli (schema->malli schema)]

        (testing (str "Valid data returns nil: " label)
          (is (nil? (m/humanize malli valid-data))))

        (testing (str "Invalid data returns non-nil with messages: " label)
          (let [result (m/humanize malli invalid-data)]
            (is (some? result))
            (is (contains-strings? result)
                "result should contain human-readable error strings")))))))
