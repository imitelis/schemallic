(ns schemallic.schemallic.compat.models-form-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.fixtures.models.core :refer [models-sample]]
   [schemallic.compat :as c]
   [schemallic.utils.malli.models-form :refer [sanitize]]))

(deftest schema-models-form-test

  (testing "s/form returns the expected Malli form for each schema (soft check)"
    (doseq [[label schema malli-schema _] @models-sample]

      (testing (str "Checking form: " label)
        (let [form1 (c/form schema)
              form2 (c/form malli-schema)]
          (is (= (sanitize form1)
                 (sanitize form2))))))))