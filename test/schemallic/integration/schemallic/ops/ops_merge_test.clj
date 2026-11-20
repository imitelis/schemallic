(ns schemallic.integration.schemallic.ops.ops-merge-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [malli.core :as m]
   [schemallic.converter.core :refer [schema->malli]]
   [schemallic.fixtures.models-operated.merge :refer [merge-sample]]
   [schemallic.integration.schemallic.aux.ops :refer [entry-key]]
   [schemallic.ops :as o]))

(deftest ops-merge-key-combination-test
  (testing "merge"
    (doseq [[label s1 s2 overrides new-keys preserved-keys] @merge-sample]

      (testing label
        (let [result     (o/merge s1 s2)
              form       (m/form result)
              entries    (if (keyword? form) [] (rest form))
              s2-form    (m/form (schema->malli s2))
              s2-entries (if (keyword? s2-form) [] (rest s2-form))]
          (doseq [k new-keys]
            (is (some #(= (entry-key %) k) entries)
                (str "Expected new key " k " in result")))
          (doseq [k preserved-keys]
            (is (some #(= (entry-key %) k) entries)
                (str "Expected preserved key " k " in result")))
          (doseq [k overrides]
            (let [expected (some #(when (= k (entry-key %)) %) s2-entries)
                  actual   (some #(when (= k (entry-key %)) %) entries)]
              (is (= expected actual)
                  (str "Override " k " should use the second schema")))))))))
