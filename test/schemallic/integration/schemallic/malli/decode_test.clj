(ns schemallic.integration.schemallic.malli.decode-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.fixtures.models-transform.core :refer [models-transform-sample]]
   [schemallic.malli :as m]))

(deftest models-transform-decode-test
  (testing "m/decode transforms wire data to typed data and does not throw on invalid data"

    (testing "transforms wire data to typed data"
      (doseq [[label schema {:keys [input output]}] @models-transform-sample]
        (testing (str "Decode: " label)
          (is (= output (m/decode schema input))))))

    (testing "does not throw on invalid data"
      (doseq [[label schema {:keys [invalid]}] @models-transform-sample]
        (testing (str "Decode invalid: " label)
          (is (some? (m/decode schema invalid))))))))
