(ns schemallic.integration.schemallic.gen.gen-constraint-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [malli.core :as m]
   [schemallic.converter.core :refer [schema->malli]]
   [schemallic.fixtures.models-constrained.core :refer [models-constrained-sample]]
   [schemallic.gen :as g]
   [schemallic.types.registry :as registry]))

(deftest gen-constraint-conformance-test
  (testing "constraint props: valid data conforms, invalid fails, gen-data conforms"
    (doseq [[label schema valid-data invalid-data] @models-constrained-sample]

      (testing label
        (let [malli-schema (schema->malli schema)]

          (testing "valid sample conforms"
            (is (m/validate malli-schema valid-data {:registry registry/default-malli-registry})
                (str "Valid data doesn't conform to schema for " label
                     "\nSchema:     " (pr-str malli-schema)
                     "\nValid data: " (pr-str valid-data))))

          (testing "invalid sample is rejected"
            (is (not (m/validate malli-schema invalid-data {:registry registry/default-malli-registry}))
                (str "Invalid data unexpectedly conforms to schema for " label
                     "\nSchema:       " (pr-str malli-schema)
                     "\nInvalid data: " (pr-str invalid-data))))

          (testing "gen-data produces conforming data"
            (dotimes [i 5]
              (let [generated (g/gen-data schema nil i)]
                (is (m/validate malli-schema generated {:registry registry/default-malli-registry})
                    (str "Generated data doesn't conform to schema for " label
                         "\nSchema:     " (pr-str malli-schema)
                         "\nSeed:       " i
                         "\nGenerated:  " (pr-str generated)))))))))))
