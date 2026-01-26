(ns schemallic.schemallic.compat.models-type-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.compat :as c]
   [schemallic.fixtures.models.core :refer [models-sample]]))

(deftest schema-models-type-test

  (testing "Checking malli.core/type for converted schemas"
    (doseq [[label _ malli expected-type] @models-sample]

      (testing (str "Checking type for: " label)
        (is (= expected-type (c/type malli)))))))