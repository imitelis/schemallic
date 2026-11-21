(ns schemallic.integration.schemallic.malli.malli-explain-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.converter.core :refer [schema->malli]]
   [schemallic.fixtures.models-data.core :refer [models-data-sample]]
   [schemallic.malli :as m]))

(deftest malli-explain-valid-invalid-test
  (testing "valid and invalid data against converted models using explain"
    (doseq [[label schema valid-data invalid-data] @models-data-sample]
      (let [malli (schema->malli schema)]

        (testing (str "Valid data: " label)
          (is (= nil (m/explain malli valid-data))))

        (testing (str "Invalid data: " label)
          (let [explanation (m/explain malli invalid-data)]
            (is (seq (:errors explanation))
                (str label " invalid data should produce explain errors"))))))))
