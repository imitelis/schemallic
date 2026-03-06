(ns schemallic.schemallic.gen.models-data-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [malli.core :as m]
   [schemallic.aux.gen.models-data :refer [generatable?]]
   [schemallic.converter.core :refer [schema->malli]]
   [schemallic.fixtures.models-data.core :refer [models-data-sample]]
   [schemallic.gen :as g]))

(deftest models-data-generated-validation-test

  (testing "Generated data conforms to converted models when possible"
    (doseq [[label schema _ _] @models-data-sample]
      (let [malli (schema->malli schema)]

        (testing (str "Generated data for: " label)
          (when (generatable? malli)
            (let [generated (g/gen-data malli)]
              (is (m/validate malli generated)
                  (str "Generated data should conform to schema for "
                       label
                       "\nGenerated: " (pr-str generated))))))))))