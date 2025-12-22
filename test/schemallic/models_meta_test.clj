(ns schemallic.models-meta-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.fixtures.models.core :refer [models-sample]]
   [schemallic.generator.edn-generators :refer [random-edn]]))

(deftest schema-models-meta-test
  (testing "Attach random EDN as metadata to existing schemas"
    (doseq [[label schema _] models-sample]
      (testing (str "Testing " label)
        (let [md (random-edn 2)
              schema-with-meta (with-meta schema md)]
          (is (= (meta schema-with-meta) md)
              "Metadata matches generated EDN")
          (when (map? schema)
            (is (= (set (keys schema))
                   (set (keys schema-with-meta)))
                "Schema keys remain the same")))))))
