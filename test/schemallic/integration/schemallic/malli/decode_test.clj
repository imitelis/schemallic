(ns schemallic.integration.schemallic.malli.decode-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.fixtures.models-transform.core :refer [models-transform-sample]]
   [schemallic.malli :as m]))

(deftest models-transform-decode-test
  (testing "m/decode transforms wire data to typed data (no validation)"
    (doseq [[label schema {:keys [input output]}] @models-transform-sample]
      (testing (str "Decode: " label)
        (is (= output (m/decode schema input)))))))

(deftest decode-does-not-validate-test
  (testing "m/decode does not throw on invalid data"
    (doseq [[label schema {:keys [invalid]}] @models-transform-sample]
      (testing (str "Decode invalid: " label)
        (is (some? (m/decode schema invalid)))))))
