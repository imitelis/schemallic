(ns schemallic.performance.ops-bench-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.fixtures.models.core :refer [models-sample]]
   [schemallic.ops :as o]
   [schemallic.performance.aux.perf :refer [bench fmt]]))

(deftest ops-perf-test
  (testing "schema operations across all model schemas"
    (doseq [[label schema _malli _type] @models-sample
            [op-name op-fn] [["equal"     #(o/equal % %)]
                             ["equiv"     #(o/equiv % %)]
                             ["extend"    #(o/extend % %)]
                             ["merge"     #(o/merge % %)]
                             ["intersect" #(o/intersect % %)]
                             ["patch"     #(o/patch % %)]
                             ["info"      #(o/info %)]]]

      (testing (str label " / " op-name)
        (let [stats (bench #(op-fn schema) 50 5)]
          (is (< (:mean stats) 100)
              (str label " " op-name " mean " (fmt (:mean stats)) "ms >= 100ms")))))))
