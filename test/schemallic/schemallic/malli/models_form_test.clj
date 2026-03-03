(ns schemallic.schemallic.malli.models-form-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.malli :as m]
   [schemallic.fixtures.models.core :refer [models-sample]]
   [schemallic.utils.malli.models-form :refer [sanitize]]))

(deftest schema-models-form-test

  (testing "s/form returns the expected Malli form for each schema (soft check)"
    (doseq [[label schema malli-schema _] @models-sample]

      (testing (str "Checking form: " label)
        (let [form1 (m/form schema)
              form2 (m/form malli-schema)] 
          (is (= (sanitize form1)
                 (sanitize form2))))))))