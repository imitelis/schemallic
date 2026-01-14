(ns schemallic.schemallic.models-form-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.core :as s]
   [schemallic.fixtures.models.core :refer [models-sample]]
   [schemallic.utils.models-form :refer [sanitize]]))

(deftest schema-models-form-test
  (testing "s/form returns the expected Malli form for each schema (soft check)"
    (doseq [[label schema malli-schema _] @models-sample]
      (testing (str "Checking form: " label)
        (let [form1 (s/form schema)
              form2 (s/form malli-schema)]
          (is (= (sanitize form1)
                 (sanitize form2))))))))