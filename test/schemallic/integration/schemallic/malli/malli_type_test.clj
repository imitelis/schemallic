(ns schemallic.integration.schemallic.malli.malli-type-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.fixtures.models.core :refer [models-sample]]
   [schemallic.malli :as m]))

(deftest malli-type-schema-type-test
  (testing "checking malli.core/type for converted schemas"
    (doseq [[label _schema malli expected-type] @models-sample]

      (testing (str "Checking type for: " label)
        (is (= expected-type (m/type malli)))))))
