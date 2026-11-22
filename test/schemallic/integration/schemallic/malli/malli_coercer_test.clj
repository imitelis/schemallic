(ns schemallic.integration.schemallic.malli.malli-coercer-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.fixtures.models-transformed.core :refer [models-transformed-sample]]
   [schemallic.malli :as m]))

(deftest malli-coercer-reusable-coercion-test
  (testing "m/coercer creates reusable coercer function (decode + validate)"
    (doseq [[label schema {:keys [input output invalid]}] @models-transformed-sample]

      (testing (str "Coercer valid: " label)
        (let [coercer-fn (m/coercer schema)
              coerced (coercer-fn input)]
          (is (= output coerced))))

      (testing (str "Coercer invalid throws: " label)
        (let [coercer-fn (m/coercer schema)]
          (is (thrown? Exception (coercer-fn invalid))))))))
