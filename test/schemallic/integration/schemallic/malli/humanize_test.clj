(ns schemallic.integration.schemallic.malli.humanize-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.converter.core :refer [schema->malli]]
   [schemallic.fixtures.models-data.core :refer [models-data-sample]]
   [schemallic.malli :as m]))

(defn- contains-strings?
  "Recursively checks that the structure contains at least one string
   (at any nesting depth in maps, vectors, sets, or seqs)."
  [x]
  (cond
    (string? x) true
    (map? x)    (some contains-strings? (vals x))
    (coll? x)   (some contains-strings? x)
    :else       false))

(deftest models-data-humanize-test
  (testing "Valid and invalid data against converted models using humanize"
    (doseq [[label schema valid-data invalid-data] @models-data-sample]
      (let [malli (schema->malli schema)]

        (testing (str "Valid data returns nil: " label)
          (is (nil? (m/humanize malli valid-data))))

        (testing (str "Invalid data returns non-nil with messages: " label)
          (let [result (m/humanize malli invalid-data)]
            (is (some? result))
            (is (contains-strings? result)
                "result should contain human-readable error strings")))))))
