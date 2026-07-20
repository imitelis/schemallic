(ns schemallic.integration.schemallic.ops.patch-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [malli.core :as m]
   [schemallic.fixtures.models-operated.patch :refer [patch-sample]]
   [schemallic.ops :as o]))

(deftest patch-test
  (testing "patch"
    (doseq [[label base patch expected-keys overrides] @patch-sample]

      (testing label
        (let [result (o/patch base patch)
              form   (m/form result)]
          (doseq [k expected-keys]
            (is (some #(= (first %) k) (rest form))
                (str "Expected key " k " in patched result")))
          (doseq [[k _val] overrides]
            (is (some #(= (first %) k) (rest form))
                (str "Expected overridden key " k " still present"))))))))
