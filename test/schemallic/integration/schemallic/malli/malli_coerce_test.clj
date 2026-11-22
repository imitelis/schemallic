(ns schemallic.integration.schemallic.malli.malli-coerce-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.fixtures.models-transformed.core :refer [models-transformed-sample]]
   [schemallic.malli :as m])
  (:import
   [clojure.lang ExceptionInfo]))

(deftest malli-coerce-decode-and-validate-test
  (testing "m/coerce decodes and validates wire data"
    (doseq [[label schema {:keys [input output invalid]}] @models-transformed-sample]

      (testing (str "Coerce valid: " label)
        (is (= output (m/coerce schema input))))

      (testing (str "Coerce invalid throws: " label)
        (is (thrown? ExceptionInfo (m/coerce schema invalid)))))))
