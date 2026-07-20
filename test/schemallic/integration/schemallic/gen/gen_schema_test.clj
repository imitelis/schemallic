(ns schemallic.integration.schemallic.gen.gen-schema-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.converter.core :refer [schema->malli]]
   [schemallic.gen :as g]))

(deftest gen-schema-test
  (testing "Generated schemas can be converted to Malli"

    (testing "with 0 params (defaults)"
      (let [rand-schema (g/gen-schema)
            malli-schema (schema->malli rand-schema)]
        (is (some? malli-schema)
            (str "Conversion failed.\n"
                 "Random schema:\n" (pr-str rand-schema) "\n\n"
                 "Malli schema:\n" (pr-str malli-schema)))))

    (testing "with 1 param (num-keys only)"
      (doseq [num-keys (range 0 11)]

        (testing (str "num-keys=" num-keys)
          (let [rand-schema (g/gen-schema num-keys)
                malli-schema (schema->malli rand-schema)]
            (is (some? malli-schema)
                (str "Conversion failed.\n"
                     "Random schema:\n" (pr-str rand-schema) "\n\n"
                     "Malli schema:\n" (pr-str malli-schema)))))))

    (testing "with 2 params (num-keys + depth)"
      (doseq [num-keys (range 0 11)
              depth (range 0 4)]

        (testing (str "num-keys=" num-keys ", depth=" depth)
          (let [rand-schema (g/gen-schema num-keys depth)
                malli-schema (schema->malli rand-schema)]
            (is (some? malli-schema)
                (str "Conversion failed.\n"
                     "Random schema:\n" (pr-str rand-schema) "\n\n"
                     "Malli schema:\n" (pr-str malli-schema)))))))))
