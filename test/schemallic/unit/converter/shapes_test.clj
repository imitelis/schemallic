(ns schemallic.unit.converter.shapes-test
  (:require
   [clojure.test :refer [deftest is testing]]
   [schema.core :as s]
   [schemallic.converter.shapes :refer [malli-schema? map-of-schema?]]))

(deftest malli-schema?-test
  (testing "True for vectors starting with keywords"
    (is (malli-schema? [:string]))
    (is (malli-schema? [:int]))
    (is (malli-schema? [:boolean]))
    (is (malli-schema? [:map [:name :string]]))
    (is (malli-schema? [:vector :int]))
    (is (malli-schema? [:or :string :int])))

  (testing "False for empty vectors"
    (is (not (malli-schema? []))))

  (testing "False for vectors starting with non-keywords"
    (is (not (malli-schema? ["string"])))
    (is (not (malli-schema? [42])))
    (is (not (malli-schema? [nil])))
    (is (not (malli-schema? [true]))))

  (testing "False for non-vectors"
    (is (not (malli-schema? {})))
    (is (not (malli-schema? #{})))
    (is (not (malli-schema? "string")))
    (is (not (malli-schema? 42)))
    (is (not (malli-schema? :keyword))))

  (testing "Handles complex Malli schemas"
    (is (malli-schema? [:map [:id :int] [:name :string]]))
    (is (malli-schema? [:maybe [:vector :string]]))))

(deftest map-of-schema?-test
  (testing "True for single-entry map with non-keyword key"
    (is (map-of-schema? {s/Str s/Int}))
    (is (map-of-schema? {s/Int s/Bool}))
    (is (map-of-schema? {"string-key" :value}))
    (is (map-of-schema? {42 :number-key})))

  (testing "False for maps with keyword keys (regular Schema maps)"
    (is (not (map-of-schema? {:name s/Str})))
    (is (not (map-of-schema? {:id s/Int :name s/Str}))))

  (testing "False for empty maps"
    (is (not (map-of-schema? {}))))

  (testing "False for maps with multiple entries"
    (is (not (map-of-schema? {s/Str s/Int s/Int s/Bool}))))

  (testing "False for non-maps"
    (is (not (map-of-schema? [])))
    (is (not (map-of-schema? #{})))
    (is (not (map-of-schema? "string")))
    (is (not (map-of-schema? 42))))

  (testing "Handles complex schema keys"
    (is (map-of-schema? {[s/Int] s/Str}))
    (is (map-of-schema? {#{s/Bool} s/Any})))

  (testing "False for optional-key maps (regular Schema maps)"
    (is (not (map-of-schema? {(s/optional-key :actions) []})))
    (is (not (map-of-schema? {(s/optional-key :name) s/Str})))))

