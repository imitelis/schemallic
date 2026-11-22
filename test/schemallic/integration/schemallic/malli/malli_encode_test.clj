(ns schemallic.integration.schemallic.malli.malli-encode-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.fixtures.models-transformed.core :refer [models-transformed-sample]]
   [schemallic.malli :as m]))

(deftest malli-encode-roundtrip-test
  (testing "m/encode one-shot encodes data correctly"
    (doseq [[label schema {:keys [output]}] @models-transformed-sample]

      (testing (str "Encode: " label)
        (let [encoded (m/encode schema output)
              decoded (m/decode schema encoded)]
          (is (= output decoded)))))))
