(ns schemallic.schemallic.models-data-gen-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.converter.core :refer [schema->malli]]
   [schemallic.core :as s]
   [schemallic.fixtures.models-data.core :refer [models-data-sample]]
   [schemallic.generator.core :refer [generatable?]]))

(deftest models-data-generated-validation-test
  (testing "Generated data conforms to converted models when possible"
    (doseq [[label schema _ _] @models-data-sample]
      (let [malli (schema->malli schema)]
        (testing (str "Generated data for: " label)
          (when (generatable? malli)
            (let [generated (s/gen-data malli)]
              (is (s/validate malli generated)
                  (str "Generated data should conform to schema for "
                       label
                       "\nGenerated: " (pr-str generated))))))))))