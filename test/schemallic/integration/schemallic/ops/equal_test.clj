(ns schemallic.integration.schemallic.ops.equal-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.fixtures.models-operated.equal :refer [equal-sample]]
   [schemallic.ops :as o]))

(deftest equal-test
  (testing "equal"
    (doseq [[label s1 s2 expected?] @equal-sample]

      (testing label
        (let [result (atom nil)]
          (with-out-str (reset! result (o/equal s1 s2)))
          (is (= expected? @result)))))))
