(ns schemallic.integration.schemallic.core.def-performed-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.fixtures.models-performed.core :refer [performed-sample]]
   [schemallic.integration.schemallic.aux.core.models-performance :refer [timed-schema->malli]]))

(deftest def-performed-test
  (testing "s/def conversion stays within performance threshold"
    (doseq [[label schema max-ms] @performed-sample]

      (testing (str label " completes within " max-ms "ms")
        (let [elapsed (timed-schema->malli schema)]
          (is (< elapsed max-ms)
              (str "Exceeded threshold: "
                   (format "%.2f" elapsed) "ms > " max-ms "ms")))))))
