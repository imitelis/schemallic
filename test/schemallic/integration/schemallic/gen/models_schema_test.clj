(ns schemallic.integration.schemallic.gen.models-schema-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.converter.core :refer [schema->malli]]
   [schemallic.gen :as g]))

#_(deftest models-generator-conversion-test

    (testing "Randomly generated schemas can be converted to Malli"
      (doseq [num-keys (range 1 101)
              depth (range 1 11)]

        (testing (str "Schema with keys=" num-keys ", depth=" depth)
          (let [rand-schema (g/gen-schema num-keys depth)
                malli-schema (schema->malli rand-schema)]
            (is (some? malli-schema)
                (str "Conversion failed.\n"
                     "Random schema:\n" (pr-str rand-schema) "\n\n"
                     "Malli schema:\n" (pr-str malli-schema))))))))
