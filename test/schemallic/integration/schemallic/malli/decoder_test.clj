(ns schemallic.integration.schemallic.malli.decoder-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.fixtures.models-transform.core :refer [models-transform-sample]]
   [schemallic.malli :as m]))

(deftest models-transform-decoder-test
  (testing "m/decoder creates reusable decoder function"
    (doseq [[label schema {:keys [input output]}] @models-transform-sample]

      (testing (str "Decoder: " label)
        (let [decoder-fn (m/decoder schema)
              decoded (decoder-fn input)]
          (is (= output decoded)))))))
