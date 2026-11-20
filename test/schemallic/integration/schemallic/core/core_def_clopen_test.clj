(ns schemallic.integration.schemallic.core.core-def-clopen-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.fixtures.models.core :refer [models-sample]]
   [schemallic.integration.schemallic.aux.core :refer [closed? force-closed
                                                       force-open map-schema?]]))

(deftest core-def-clopen-open-closed-forcing-test
  (testing "s/def map schemas can be forced open or closed"
    (doseq [[label schema _malli _type] @models-sample]

      (testing label
        (when (map-schema? schema)

          (testing "can be forced ^:closed"
            (let [closed-schema (force-closed schema)]
              (is (closed? closed-schema))))

          (testing "can be forced ^:open"
            (let [open-schema (force-open schema)]
              (is (not (closed? open-schema)))))

          (testing "default closed? is stable"
            (let [first-closed? (closed? schema)
                  second-closed? (closed? schema)]
              (is (= first-closed? second-closed?)
                  (str label " closed? should be stable")))))))))
