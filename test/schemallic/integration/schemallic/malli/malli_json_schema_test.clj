(ns schemallic.integration.schemallic.malli.malli-json-schema-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.fixtures.models-transformed.core :refer [models-transformed-sample]]
   [schemallic.integration.schemallic.aux.malli :refer [closed-object-schema?]]
   [schemallic.malli :as m]))

(deftest malli-json-schema-generation-test
  (testing "m/json-schema generates valid JSON Schema for all transform models"
    (doseq [[label schema] @models-transformed-sample]

      (testing (str "JSON Schema: " label)
        (let [js (m/json-schema schema)]
          (is (map? js))
          (when (closed-object-schema? js)
            (is (map? (:properties js)))
            (is (vector? (:required js)))
            (doseq [req-key (:required js)]
              (is (contains? (:properties js) req-key)
                  (str "Required key " req-key
                       " not in properties for " label)))))))))
