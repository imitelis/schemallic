(ns schemallic.integration.schemallic.gen.models-data-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [malli.core :as m]
   [schemallic.fixtures.models-data.core :refer [models-data-sample]]
   [schemallic.gen :as g]
   [schemallic.integration.schemallic.aux.gen.models-data :refer [generatable?]]))

(deftest models-data-generated-validation-test
  (testing "Generated data conforms to converted models when possible"
    (doseq [[label schema _valid _invalid] @models-data-sample]
      (testing (str "Generated data for: " label)
        (when (generatable? schema)
          (let [generated (g/gen-data schema)]
            (is (m/validate schema generated)
                (str "Generated data should conform to schema for "
                     label
                     "\nGenerated: " (pr-str generated)))))))))

#_(deftest models-data-with-seed-validation-test
  (testing "Generated data conforms to schema and respects seed values"
    (doseq [[label schema valid _invalid] @models-data-sample]

      (testing (str "Generated data with seed for: " label)
        (when (generatable? schema)
          (let [generated (g/gen-data schema valid)]
            (prn generated)
            #_(is (m/validate schema generated))))))))
