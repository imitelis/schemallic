(ns schemallic.integration.schemallic.core.def-clopen-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.fixtures.models.core :refer [models-sample]]
   [schemallic.integration.schemallic.aux.core.models-clopen :refer [closed? force-closed force-open
                                                                     map-schema?]]))

(deftest def-clopen-test
  (testing "s/def map schemas can be forced open or closed"
    (doseq [[label schema _malli _type] @models-sample]

      (testing label
        (when (map-schema? schema)

          (testing "can be forced ^:closed"
            (let [closed-schema (force-closed schema)]
              (is (true? (closed? closed-schema)))))

          (testing "can be forced ^:open"
            (let [open-schema (force-open schema)]
              (is (false? (closed? open-schema)))))

          (testing "default closed? is stable"
            (is (= (closed? schema)
                   (closed? schema)))))))))
