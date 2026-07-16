(ns schemallic.fixtures.models.def-syntax
  "Defines schemas using all 8 s/def syntax variants for testing."
  (:require
   [schemallic.core :as s]))

;; ---------------------------------------------------------------------------
;; Schema definitions (cases 1-4)
;; ---------------------------------------------------------------------------

;; Case 1: (def name schema)
(s/def SyntaxCase1Basic {:name s/Str :age s/Int})

;; Case 2: (def name "doc" schema)
(s/def SyntaxCase2Doc "A documented schema" {:name s/Str :age s/Int})

;; Case 3: (def ^{...} name schema)
(s/def ^{:author "team-a" :version "2.0"} SyntaxCase3Meta
  {:name s/Str :age s/Int})

;; Case 4: (def ^{...} name "doc" schema)
(s/def ^{:author "team-b"} SyntaxCase4DocMeta
  "Schema with both docstring and metadata"
  {:name s/Str :age s/Int})

;; ---------------------------------------------------------------------------
;; Validated variables (cases 5-8)
;; ---------------------------------------------------------------------------

;; Case 5: (def name :- schema value)
(s/def SyntaxCase5BasicVar :- s/Str "hello")

;; Case 6: (def name "doc" :- schema value)
(s/def SyntaxCase6DocVar "A documented var" :- s/Int 42)

;; Case 7: (def ^{...} name :- schema value)
(s/def ^{:author "team-c"} SyntaxCase7MetaVar :- s/Str "world")

;; Case 8: (def ^{...} name "doc" :- schema value)
(s/def ^{:author "team-d"} SyntaxCase8DocMetaVar
  "Both docstring and metadata"
  :- s/Num 3.14)
