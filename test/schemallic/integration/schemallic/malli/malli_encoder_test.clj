(ns schemallic.integration.schemallic.malli.malli-encoder-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.fixtures.models-transform.core :refer [models-transform-sample]]
   [schemallic.integration.schemallic.aux.malli :refer [map-schema?]]
   [schemallic.malli :as m]))

(deftest malli-encoder-reusable-encode-test
  (testing "m/encoder creates reusable encoder function"
    (doseq [[label schema {:keys [output]}] @models-transform-sample]

      (testing (str "Encoder: " label)
        (let [encoder-fn (m/encoder schema)
              encoded (encoder-fn output)]
          (when (map-schema? schema)
            (is (map? encoded)))
          (let [decoded (m/decode schema encoded)]
            (is (= output decoded))))))))
