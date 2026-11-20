(ns schemallic.integration.schemallic.ops.ops-patch-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [malli.core :as m]
   [schemallic.converter.core :refer [schema->malli]]
   [schemallic.fixtures.models-operated.patch :refer [patch-sample]]
   [schemallic.ops :as o]))

(deftest ops-patch-key-override-test
  (testing "patch"
    (doseq [[label base patch expected-keys overrides] @patch-sample]

      (testing label
        (let [result        (o/patch base patch)
              form          (m/form result)
              entries       (rest form)
              patch-form    (m/form (schema->malli patch))
              patch-entries (rest patch-form)]
          (doseq [k expected-keys]
            (is (some #(= (first %) k) entries)
                (str "Expected key " k " in patched result")))
          (doseq [[k _val] overrides]
            (let [expected (some #(when (= k (first %)) %) patch-entries)
                  actual   (some #(when (= k (first %)) %) entries)]
              (is (= expected actual)
                  (str "Override " k " should use the patch schema")))))))))
