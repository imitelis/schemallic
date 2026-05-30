(ns schemallic.integration.schemallic.gen.gen-data-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [malli.core :as m]
   [schemallic.fixtures.models-data.core :refer [models-data-sample]]
   [schemallic.gen :as g]
   [schemallic.integration.schemallic.aux.gen.models-data :refer [generatable?
                                                                  seed-preserved?]]))

(deftest gen-data-test
  (testing "Generated data conforms to converted schemas"
    (doseq [[label schema valid _invalid] @models-data-sample]
      (testing (str "Testing " label)

        (testing "without seed"
          (when (generatable? schema)
            (let [generated (g/gen-data schema)]
              (is (m/validate schema generated)
                  (str "Generated data should conform to schema for "
                       label
                       "\nGenerated: " (pr-str generated))))))

        (testing "with seed"
          (when (and (generatable? schema) (map? valid))
            (let [generated (g/gen-data schema valid)]
              (is (m/validate schema generated)
                  (str "Seeded data should conform to schema for "
                       label
                       "\nGenerated: " (pr-str generated)))
              (is (seed-preserved? valid generated)
                  (str "Seed values should be preserved in generated data for " label
                       "\nSeed:      " (pr-str valid)
                       "\nGenerated: " (pr-str generated))))))))))
