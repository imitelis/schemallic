(ns schemallic.generative-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.converter.core :refer [schema->malli]]
   [schemallic.utils.generative :refer [random-schema]]))

(deftest random-schema-conversion-test
  (testing "Randomly generated schemas can be converted to Malli"
    (doseq [num-keys (range 1 101)
            depth (range 1 6)]
      (testing (str "Schema with keys=" num-keys ", depth=" depth)
        (let [rand-schema (random-schema num-keys depth)
              malli-schema (schema->malli rand-schema)]
          (is (some? malli-schema)
              (str "Conversion failed.\n"
                   "Random schema:\n" (pr-str rand-schema) "\n\n"
                   "Malli schema:\n" (pr-str malli-schema))))))))
