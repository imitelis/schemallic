(ns schemallic.integration.schemallic.gen.gen-data-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [malli.core :as m]
   [schemallic.converter.core :refer [schema->malli]]
   [schemallic.fixtures.models-data.core :refer [models-data-sample]]
   [schemallic.gen :as g]
   [schemallic.integration.schemallic.aux.gen :refer [generatable?
                                                      seed-preserved?]]
   [schemallic.types.registry :as registry]))

(deftest gen-data-conformance-and-seeding-test
  (testing "generated data conforms to converted schemas"
    (doseq [[label schema valid _invalid] @models-data-sample]

      (testing (str "Testing " label)
        (let [malli-schema (try (schema->malli schema)
                                (catch Exception _exc nil))]

          (testing "without seed"
            (when (and malli-schema (generatable? malli-schema))
              (let [generated (try (g/gen-data schema)
                                   (catch Exception e
                                     (is false (str "gen-data threw for " label ": " (ex-message e)))
                                     ::error))]
                (is (not= generated ::error)
                    (str "gen-data returned an error for " label))
                (when (not= generated ::error)
                  (is (m/validate malli-schema generated {:registry registry/default-malli-registry})
                      (str "Generated data doesn't conform to schema for " label
                           "\nSchema:     " (pr-str malli-schema)
                           "\nGenerated:  " (pr-str generated)))))))

          (testing "with seed"
            (when (and malli-schema (generatable? malli-schema) (map? valid))
              (let [generated (try (g/gen-data schema valid)
                                   (catch Exception e
                                     (is false (str "gen-data with seed threw for " label ": " (ex-message e)))
                                     ::error))]
                (when (not= generated ::error)
                  (is (seed-preserved? valid generated)
                      (str "Seed values should be preserved in generated data for " label
                           "\nSeed:      " (pr-str valid)
                           "\nGenerated: " (pr-str generated)))
                  (is (m/validate malli-schema generated {:registry registry/default-malli-registry})
                      (str "Seeded generated data doesn't conform to schema for " label
                           "\nSchema:     " (pr-str malli-schema)
                           "\nSeed:       " (pr-str valid)
                           "\nGenerated:  " (pr-str generated))))))))))))
