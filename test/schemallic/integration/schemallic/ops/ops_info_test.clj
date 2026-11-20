(ns schemallic.integration.schemallic.ops.ops-info-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.fixtures.models-operated.info :refer [info-sample]]
   [schemallic.ops :as o]))

(deftest ops-info-structure-report-test
  (testing "info"
    (doseq [[label schema expected] @info-sample]

      (testing label
        (let [info (o/info schema)]
          (is (contains? info :schema))
          (is (contains? info :structure))
          (is (contains? info :keys))
          (is (contains? info :types))
          (is (contains? info :behavior))

          (when (contains? expected :required-keys)
            (is (= (:required-keys expected) (set (get-in info [:keys :required])))
                (str "Required keys mismatch for " label)))

          (when (contains? expected :optional-keys)
            (is (= (:optional-keys expected) (set (get-in info [:keys :optional])))
                (str "Optional keys mismatch for " label)))

          (when (contains? expected :has-fn?)
            (is (= (:has-fn? expected) (get-in info [:behavior :has-fn?]))
                (str "has-fn? mismatch for " label)))

          (when (:nested-maps-pos? expected)
            (is (pos? (get-in info [:structure :nested-maps]))
                (str "Expected nested maps > 0 for " label))))))))
