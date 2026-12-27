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
   :created  s/Inst
   :email    ^{:format :email :min-length 5 :non-empty true} s/Str
   :count    ^{:positive true :even true :multiple-of 2} s/Int
   :temp     ^{:negative true :lt 0} s/Int
   :aliases  ^{:unique-items true :non-empty true :max-count 5} [s/Str]
   :blank-v  ^{:empty true} [s/Str]
   :blank-s  ^{:empty true} s/Str
   :pattern  ^{:starts-with "abc" :ends-with "xyz" :contains "b"} s/Str
   :custom   ^{:pred some?} s/Str})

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
      (is (= "date-time" (:format created-s))))
    (testing "pydantic-like props emit standard JSON Schema keywords"
      (let [first-all-of (fn [s] (first (:allOf s)))]
        (is (= "email" (:format (first-all-of (get properties :email)))))
        (is (= 5 (:minLength (first-all-of (get properties :email)))))
        (is (= 2 (:multipleOf (first-all-of (get properties :count)))))
        (is (= 0 (:exclusiveMinimum (first-all-of (get properties :count)))))
        (is (= 0 (:exclusiveMaximum (first-all-of (get properties :temp)))))
        (let [aliases (first-all-of (get properties :aliases))]
          (is (= 1 (:minItems aliases)))
          (is (= 5 (:maxItems aliases)))
          (is (true? (:uniqueItems aliases))))
        (is (= 0 (:maxItems (first-all-of (get properties :blank-v)))))
        (is (= 0 (:maxLength (first-all-of (get properties :blank-s)))))
        (is (some? (:pattern (first-all-of (get properties :pattern)))))
        (is (= "string" (:type (first-all-of (get properties :custom)))))))))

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
