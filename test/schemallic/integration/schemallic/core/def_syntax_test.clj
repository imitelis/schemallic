(ns schemallic.integration.schemallic.core.def-syntax-test
  "Tests all 8 s/def syntax variants plus medium complex cases.

   Schema definitions (1-4):
   1. (def name schema)
   2. (def name \"doc\" schema)
   3. (def ^{...} name schema)
   4. (def ^{...} name \"doc\" schema)

   Validated variables (5-8):
   5. (def name :- schema value)
   6. (def name \"doc\" :- schema value)
   7. (def ^{...} name :- schema value)
   8. (def ^{...} name \"doc\" :- schema value)"
  (:require
   [clojure.test :refer [deftest is testing]]
   [schemallic.malli :as m]
   [schemallic.fixtures.models.schema :as s]
   [schemallic.fixtures.models.malli :as malli]))

;; ---------------------------------------------------------------------------
;; Tests: Schema definitions (cases 1-4)
;; ---------------------------------------------------------------------------

(deftest schema-def-basic-test
  (testing "Case 1: (def name schema)"
    (is (some? #'s/DefSyntaxBasic))
    (is (= (m/form @#'s/DefSyntaxBasic) malli/DefSyntaxBasic))
    (is (nil? (:doc (meta #'s/DefSyntaxBasic))))
    (is (nil? (:author (meta #'s/DefSyntaxBasic))))))

(deftest schema-def-docstring-test
  (testing "Case 2: (def name \"doc\" schema)"
    (is (some? #'s/DefSyntaxDoc))
    (testing "docstring on var metadata"
      (is (= "A documented schema" (:doc (meta #'s/DefSyntaxDoc)))))
    (testing "docstring NOT in Malli form"
      (is (= (m/form @#'s/DefSyntaxDoc) malli/DefSyntaxDoc)))))

(deftest schema-def-metadata-test
  (testing "Case 3: (def ^{...} name schema)"
    (is (some? #'s/DefSyntaxMeta))
    (testing "reader metadata on var"
      (is (= "team-a" (:author (meta #'s/DefSyntaxMeta))))
      (is (= "2.0" (:version (meta #'s/DefSyntaxMeta)))))
    (testing "reader metadata NOT in Malli form"
      (is (= (m/form @#'s/DefSyntaxMeta) malli/DefSyntaxMeta)))))

(deftest schema-def-docstring-metadata-test
  (testing "Case 4: (def ^{...} name \"doc\" schema)"
    (is (some? #'s/DefSyntaxDocMeta))
    (testing "docstring on var"
      (is (= "Schema with both docstring and metadata"
             (:doc (meta #'s/DefSyntaxDocMeta)))))
    (testing "reader metadata on var"
      (is (= "team-b" (:author (meta #'s/DefSyntaxDocMeta)))))
    (testing "neither in Malli form"
      (is (= (m/form @#'s/DefSyntaxDocMeta) malli/DefSyntaxDocMeta)))))

;; ---------------------------------------------------------------------------
;; Tests: Validated variables (cases 5-8)
;; ---------------------------------------------------------------------------

(deftest validated-var-basic-test
  (testing "Case 5: (def name :- schema value)"
    (is (= "hello" @#'s/DefSyntaxBasicVar))
    (is (true? (:schemallic/validated-var (meta #'s/DefSyntaxBasicVar))))))

(deftest validated-var-docstring-test
  (testing "Case 6: (def name \"doc\" :- schema value)"
    (is (= 42 @#'s/DefSyntaxDocVar))
    (testing "docstring on var"
      (is (= "A documented var" (:doc (meta #'s/DefSyntaxDocVar)))))))

(deftest validated-var-metadata-test
  (testing "Case 7: (def ^{...} name :- schema value)"
    (is (= "world" @#'s/DefSyntaxMetaVar))
    (testing "reader metadata on var"
      (is (= "team-c" (:author (meta #'s/DefSyntaxMetaVar)))))))

(deftest validated-var-docstring-metadata-test
  (testing "Case 8: (def ^{...} name \"doc\" :- schema value)"
    (is (= 3.14 @#'s/DefSyntaxDocMetaVar))
    (testing "docstring on var"
      (is (= "Both docstring and metadata"
             (:doc (meta #'s/DefSyntaxDocMetaVar)))))
    (testing "reader metadata on var"
      (is (= "team-d" (:author (meta #'s/DefSyntaxDocMetaVar)))))))

;; ---------------------------------------------------------------------------
;; Tests: Medium complex - Schema definitions
;; ---------------------------------------------------------------------------

(deftest schema-def-nested-doc-test
  (testing "Nested map schema with docstring"
    (is (some? #'s/DefSyntaxNestedDoc))
    (testing "docstring on var metadata"
      (is (= "A user profile with nested address and contact information"
             (:doc (meta #'s/DefSyntaxNestedDoc)))))
    (testing "Malli form is correct nested map"
      (is (= (m/form @#'s/DefSyntaxNestedDoc) malli/DefSyntaxNestedDoc)))))

(deftest schema-def-opt-doc-test
  (testing "Schema with optional keys and docstring"
    (is (some? #'s/DefSyntaxOptDoc))
    (testing "docstring on var metadata"
      (is (= "User profile with optional contact fields"
             (:doc (meta #'s/DefSyntaxOptDoc)))))
    (testing "Malli form has optional keys"
      (is (= (m/form @#'s/DefSyntaxOptDoc) malli/DefSyntaxOptDoc)))))

;; ---------------------------------------------------------------------------
;; Tests: Medium complex - Validated variables
;; ---------------------------------------------------------------------------

(deftest validated-var-conditional-meta-test
  (testing "Validated var with conditional schema and reader metadata"
    (is (= {:status 200 :data {:users [{:name "Alice" :age 30}]}}
           @#'s/DefSyntaxConditionalMetaVar))
    (testing "reader metadata on var"
      (is (= "data-team" (:author (meta #'s/DefSyntaxConditionalMetaVar))))
      (is (= "1.0" (:version (meta #'s/DefSyntaxConditionalMetaVar)))))
    (testing "validated-var flag"
      (is (true? (:schemallic/validated-var (meta #'s/DefSyntaxConditionalMetaVar)))))
    (testing "schema in metadata"
      (let [schema-form (:schemallic/schema (meta #'s/DefSyntaxConditionalMetaVar))]
        (is (some? schema-form))
        (is (map? schema-form))
        (is (= #{:status :data} (set (keys schema-form))))))))

(deftest validated-var-nested-vector-doc-test
  (testing "Validated var with nested vector schema and docstring"
    (is (= {:order-id "ORD-001"
            :items [{:product "Widget" :quantity 2 :price 9.99}]
            :total 19.98}
           @#'s/DefSyntaxNestedVectorDocVar))
    (testing "docstring on var"
      (is (= "Order containing line items"
             (:doc (meta #'s/DefSyntaxNestedVectorDocVar)))))
    (testing "validated-var flag"
      (is (true? (:schemallic/validated-var (meta #'s/DefSyntaxNestedVectorDocVar)))))
    (testing "schema in metadata"
      (let [schema-form (:schemallic/schema (meta #'s/DefSyntaxNestedVectorDocVar))]
        (is (some? schema-form))
        (is (map? schema-form))
        (is (= #{:order-id :items :total} (set (keys schema-form))))))))
