(ns schemallic.integration.schemallic.malli.malli-decoder-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.fixtures.models-transformed.core :refer [models-transformed-sample]]
   [schemallic.malli :as m]))

(deftest malli-decoder-reusable-decode-test
  (testing "m/decoder creates reusable decoder function"
    (doseq [[label schema {:keys [input output]}] @models-transformed-sample]

      (testing (str "Decoder: " label)
        (let [decoder-fn (m/decoder schema)
              decoded (decoder-fn input)]
          (is (= output decoded)))))))
