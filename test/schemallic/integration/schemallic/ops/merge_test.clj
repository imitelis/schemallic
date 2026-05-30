(ns schemallic.integration.schemallic.ops.merge-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [malli.core :as m]
   [schemallic.fixtures.models-operated.merge :refer [merge-sample]]
   [schemallic.integration.schemallic.aux.ops.core :refer [entry-key]]
   [schemallic.ops :as o]))

(deftest merge-test
  (testing "merge"
    (doseq [[label s1 s2 _override new-keys preserved-keys] @merge-sample]
      (testing label
        (let [result  (o/merge s1 s2)
              form    (m/form result)
              entries (if (keyword? form) [] (rest form))]
          (doseq [k new-keys]
            (is (some #(= (entry-key %) k) entries)
                (str "Expected new key " k " in result")))
          (doseq [k preserved-keys]
            (is (some #(= (entry-key %) k) entries)
                (str "Expected preserved key " k " in result"))))))))
