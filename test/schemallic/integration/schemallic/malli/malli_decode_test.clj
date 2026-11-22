(ns schemallic.integration.schemallic.malli.malli-decode-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.fixtures.models-transformed.core :refer [models-transformed-sample]]
   [schemallic.malli :as m]))

(deftest malli-decode-wire-transform-test
  (testing "m/decode transforms wire data to typed data and does not throw on invalid data"

    (testing "transforms wire data to typed data"
      (doseq [[label schema {:keys [input output]}] @models-transformed-sample]
        (testing (str "Decode: " label)
          (is (= output (m/decode schema input))))))

    (testing "does not validate constraints on invalid data"
      (doseq [[label schema {:keys [invalid]}] @models-transformed-sample]
        (testing (str "Decode invalid: " label)
          (let [decoded (m/decode schema invalid)]
            (is (= false (m/validate schema decoded))
                (str "Decode invalid should stay invalid: " label))))))))
