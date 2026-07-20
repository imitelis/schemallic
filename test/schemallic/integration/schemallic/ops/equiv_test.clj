(ns schemallic.integration.schemallic.ops.equiv-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.fixtures.models-operated.equiv :refer [equiv-sample]]
   [schemallic.ops :as o]))

(deftest equiv-test
  (testing "equiv"
    (doseq [[label source target expected?] @equiv-sample]

      (testing label
        (let [result (atom nil)]
          (with-out-str (reset! result (o/equiv source target)))
          (is (= expected? @result)))))))
