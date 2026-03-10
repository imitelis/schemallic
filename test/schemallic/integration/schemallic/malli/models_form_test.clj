(ns schemallic.integration.schemallic.malli.models-form-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.fixtures.models.core :refer [models-sample]]
   [schemallic.integration.schemallic.aux.malli.models-form :refer [sanitize]]
   [schemallic.malli :as m]))

(deftest schema-models-form-test

  (testing "s/form returns the expected Malli form for each schema (soft check)"
    (doseq [[label schema malli-schema _] @models-sample]

      (testing (str "Checking form: " label)
        (let [form1 (m/form schema)
              form2 (m/form malli-schema)]
          (is (= (sanitize form1)
                 (sanitize form2))))))))
