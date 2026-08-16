(ns schemallic.integration.schemallic.malli.coerce-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.fixtures.models-transform.core :refer [models-transform-sample]]
   [schemallic.malli :as m]))

(deftest models-transform-coerce-test
  (testing "m/coerce decodes and validates wire data"
    (doseq [[label schema {:keys [input output invalid]}] @models-transform-sample]
      (testing (str "Coerce valid: " label)
        (is (= output (m/coerce schema input))))
      (testing (str "Coerce invalid throws: " label)
        (is (thrown? clojure.lang.ExceptionInfo (m/coerce schema invalid)))))))
