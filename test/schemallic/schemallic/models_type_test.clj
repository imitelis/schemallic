(ns schemallic.schemallic.models-type-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.core :as s]
   [schemallic.fixtures.models.core :refer [models-sample]]))

(deftest schema-models-type-test
  (testing "Checking malli.core/type for converted schemas"
    (doseq [[label _ malli expected-type] @models-sample]
      (testing (str "Checking type for: " label)
        (is (= expected-type (s/type malli)))))))