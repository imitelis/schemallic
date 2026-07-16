(ns schemallic.integration.schemallic.core.def-syntax-test
  "Tests all 8 s/def syntax variants.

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
   [schemallic.fixtures.models.def-syntax :as ds]))

;; ---------------------------------------------------------------------------
;; Tests: Schema definitions (cases 1-4)
;; ---------------------------------------------------------------------------

(deftest schema-def-basic-test
  (testing "Case 1: (def name schema)"
    (is (some? #'ds/SyntaxCase1Basic))
    (is (= [:map {:closed true} [:name :string] [:age :int]]
             (m/form @#'ds/SyntaxCase1Basic)))
    (is (nil? (:doc (meta #'ds/SyntaxCase1Basic))))
    (is (nil? (:author (meta #'ds/SyntaxCase1Basic))))))

(deftest schema-def-docstring-test
  (testing "Case 2: (def name \"doc\" schema)"
    (is (some? #'ds/SyntaxCase2Doc))
    (testing "docstring on var metadata"
      (is (= "A documented schema" (:doc (meta #'ds/SyntaxCase2Doc)))))
    (testing "docstring NOT in Malli form"
      (is (= [:map {:closed true} [:name :string] [:age :int]]
             (m/form @#'ds/SyntaxCase2Doc))))))

(deftest schema-def-metadata-test
  (testing "Case 3: (def ^{...} name schema)"
    (is (some? #'ds/SyntaxCase3Meta))
    (testing "reader metadata on var"
      (is (= "team-a" (:author (meta #'ds/SyntaxCase3Meta))))
      (is (= "2.0" (:version (meta #'ds/SyntaxCase3Meta)))))
    (testing "reader metadata NOT in Malli form"
      (is (= [:map {:closed true} [:name :string] [:age :int]]
             (m/form @#'ds/SyntaxCase3Meta))))))

(deftest schema-def-docstring-metadata-test
  (testing "Case 4: (def ^{...} name \"doc\" schema)"
    (is (some? #'ds/SyntaxCase4DocMeta))
    (testing "docstring on var"
      (is (= "Schema with both docstring and metadata"
             (:doc (meta #'ds/SyntaxCase4DocMeta)))))
    (testing "reader metadata on var"
      (is (= "team-b" (:author (meta #'ds/SyntaxCase4DocMeta)))))
    (testing "neither in Malli form"
      (is (= [:map {:closed true} [:name :string] [:age :int]]
             (m/form @#'ds/SyntaxCase4DocMeta))))))

;; ---------------------------------------------------------------------------
;; Tests: Validated variables (cases 5-8)
;; ---------------------------------------------------------------------------

(deftest validated-var-basic-test
  (testing "Case 5: (def name :- schema value)"
    (is (= "hello" @#'ds/SyntaxCase5BasicVar))
    (is (true? (:schemallic/validated-var (meta #'ds/SyntaxCase5BasicVar))))))

(deftest validated-var-docstring-test
  (testing "Case 6: (def name \"doc\" :- schema value)"
    (is (= 42 @#'ds/SyntaxCase6DocVar))
    (testing "docstring on var"
      (is (= "A documented var" (:doc (meta #'ds/SyntaxCase6DocVar)))))))

(deftest validated-var-metadata-test
  (testing "Case 7: (def ^{...} name :- schema value)"
    (is (= "world" @#'ds/SyntaxCase7MetaVar))
    (testing "reader metadata on var"
      (is (= "team-c" (:author (meta #'ds/SyntaxCase7MetaVar)))))))

(deftest validated-var-docstring-metadata-test
  (testing "Case 8: (def ^{...} name \"doc\" :- schema value)"
    (is (= 3.14 @#'ds/SyntaxCase8DocMetaVar))
    (testing "docstring on var"
      (is (= "Both docstring and metadata"
             (:doc (meta #'ds/SyntaxCase8DocMetaVar)))))
    (testing "reader metadata on var"
      (is (= "team-d" (:author (meta #'ds/SyntaxCase8DocMetaVar)))))))
