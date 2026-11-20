(ns schemallic.integration.schemallic.ops.ops-extend-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [malli.core :as m]
   [schemallic.fixtures.models-operated.extend :refer [extend-sample]]
   [schemallic.integration.schemallic.aux.ops :refer [entry-key]]
   [schemallic.ops :as o]))

(deftest ops-extend-key-addition-and-preservation-test
  (testing "extend"
    (doseq [[label base ext new-keys preserved-keys] @extend-sample]

      (testing label
        (let [result (o/extend base ext)
              form   (m/form result)
              entries (if (keyword? form) [] (rest form))]
          (doseq [k new-keys]
            (is (some #(= (entry-key %) k) entries)
                (str "Expected new key " k " in result")))
          (doseq [k preserved-keys]
            (is (some #(= (entry-key %) k) entries)
                (str "Expected preserved key " k " in result"))))))))
