(ns schemallic.integration.schemallic.core.models-clopen-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.fixtures.models.core :refer [models-sample]]
   [schemallic.integration.schemallic.aux.core.models-clopen :refer [closed? force-closed force-open
                                                                     map-schema?]]))

(deftest schema-models-clopen-test

  (testing "schema->malli clopen flag in def macro"
    (doseq [[label schema _] @models-sample]

      (testing label
        (when (map-schema? schema)

          (testing "Can be forced ^:closed"
            (let [closed-schema (force-closed schema)]
              (is (true? (closed? closed-schema)))))

          (testing "Can be forced ^:open"
            (let [open-schema (force-open schema)]
              (is (false? (closed? open-schema)))))

          (testing "Default behavior is preserved"
            (is (= (closed? schema)
                   (closed? schema)))))))))
