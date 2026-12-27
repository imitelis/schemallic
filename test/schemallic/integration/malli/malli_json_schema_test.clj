(ns schemallic.integration.malli.malli-json-schema-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.core :as s]
   [schemallic.fixtures.models-transformed.core :refer [models-transformed-sample]]
   [schemallic.integration.aux.malli :refer [closed-object-schema?]]
   [schemallic.malli :as m]))

(s/def JsonSchemaConstraints
  {:name     ^{:min-length 1 :max-length 50} s/Str
   :age      ^{:min 18 :max 150} s/Int
   :tags     ^{:min-count 1 :max-count 10 :distinct true} [s/Str]
   :price    ^{:gt 0} s/Num
   :discount ^{:min 0 :max 1} s/Num
   :created  s/Inst})

(deftest json-schema-constraint-keywords-test
  (let [{:keys [properties]} (m/json-schema JsonSchemaConstraints)
        name-s (get properties :name)
        age-s (get properties :age)
        tags-s (get properties :tags)
        price-s (get properties :price)
        discount-s (get properties :discount)
        created-s (get properties :created)]
    (testing "string and numeric constraints appear as JSON Schema keywords"
      (is (= 1 (get-in name-s [:allOf 0 :minLength])))
      (is (= 50 (get-in name-s [:allOf 0 :maxLength])))
      (is (= 18 (:minimum age-s)))
      (is (= 150 (:maximum age-s)))
      (is (= 0 (get-in price-s [:allOf 0 :exclusiveMinimum])))
      (is (= "number" (get-in price-s [:allOf 0 :type])))
      (is (= "number" (:type discount-s)))
      (is (= 0 (:minimum discount-s)))
      (is (= 1 (:maximum discount-s))))
    (testing "collection constraints appear as JSON Schema keywords"
      (let [t (get-in tags-s [:allOf 0])]
        (is (= 1 (:minItems t)))
        (is (= 10 (:maxItems t)))
        (is (true? (:uniqueItems t)))))
    (testing "custom types describe their JSON Schema type and format"
      (is (= "string" (:type created-s)))
      (is (= "date-time" (:format created-s))))))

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
