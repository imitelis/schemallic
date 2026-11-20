(ns schemallic.integration.schemallic.ops.ops-intersect-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [malli.core :as m]
   [schemallic.fixtures.models-operated.intersect :refer [intersect-sample]]
   [schemallic.ops :as o]))

(deftest ops-intersect-shared-key-selection-test
  (testing "intersect"
    (doseq [[label s1 s2 shared-keys absent-keys] @intersect-sample]

      (testing label
        (let [result  (o/intersect s1 s2)
              form    (m/form result)
              entries (if (or (= :map form) (= [:map] form)) [] (rest form))]
          (doseq [k shared-keys]
            (is (some #(= (first %) k) entries)
                (str "Expected shared key " k " in result")))
          (doseq [k absent-keys]
            (is (not (some #(= (first %) k) entries))
                (str "Expected absent key " k " not in result"))))))))
