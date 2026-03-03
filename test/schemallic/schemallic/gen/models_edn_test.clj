(ns schemallic.schemallic.gen.models-edn-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.fixtures.models.core :refer [models-sample]]
   [schemallic.gen :as g]))

#_(deftest schema-models-meta-test

    (testing "Attach random EDN as metadata to existing schemas"
      (doseq [[label schema _] @models-sample]

        (testing (str "Testing " label)
          (let [metadata (g/gen-edn 2)
                schema-with-meta (with-meta schema metadata)]
            (is (= (meta schema-with-meta) metadata)
                "Metadata matches generated EDN")
            (when (map? schema)
              (is (= (set (keys schema))
                     (set (keys schema-with-meta)))
                  "Schema keys remain the same")))))))