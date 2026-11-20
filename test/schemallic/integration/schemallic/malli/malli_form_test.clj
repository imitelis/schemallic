(ns schemallic.integration.schemallic.malli.malli-form-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.fixtures.models.core :refer [models-sample]]
   [schemallic.integration.schemallic.aux.malli :refer [sanitize]]
   [schemallic.malli :as m]))

(deftest malli-form-schema-form-equivalence-test
  (testing "s/form returns the expected Malli form for each schema (soft check)"
    (doseq [[label schema malli-schema _unused] @models-sample]

      (testing (str "Checking form: " label)
        (let [form1 (m/form schema)
              form2 (m/form malli-schema)]
          (is (= (sanitize form1)
                 (sanitize form2))))))))
