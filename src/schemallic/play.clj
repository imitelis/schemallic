(ns schemallic.play
  (:require
   [schemallic.core :as s]
   [schemallic.gen :as g]))

;; ============================================================
;; Schema definitions
;; ============================================================

(s/def User {:id ^{:min 0} s/Int
             :name s/Str
             :email (s/maybe s/Str)
             :roles [s/Keyword]})

(s/def PositiveInt {:value ^{:gt 0} s/Int})
(s/def BoundedInt {:value ^{:min 1 :max 100} s/Int})
(s/def Username {:name ^{:min-length 3 :max-length 20} s/Str})
(s/def Email {:email ^{:re #"^[a-z]+@[a-z]+\.[a-z]+$"} s/Str})
(s/def Prefixed {:code ^{:starts-with "AB-"} s/Str})
(s/def Suffixed {:file ^{:ends-with ".clj"} s/Str})
(s/def ContainsProp {:name ^{:contains "admin"} s/Str})
(s/def NonEmpty {:items ^{:non-empty true} [s/Int]})
(s/def SortedList {:items ^{:sorted true} [s/Int]})
(s/def ReverseSortedList {:items ^{:sorted-desc true} [s/Int]})
(s/def DistinctList {:items ^{:distinct true :min-count 3} [s/Int]})
(s/def EvenNumber {:value ^{:even true} s/Int})
(s/def OddNumber {:value ^{:odd true} s/Int})
(s/def MultipleOf {:value ^{:multiple-of 5} s/Int})
(s/def Negative {:value ^{:negative true} s/Int})
(s/def BoundedStr {:value ^{:min-length 5 :max-length 10} s/Str})
(s/def StrictUser {:id ^{:gt 0 :max 999999} s/Int
                   :name ^{:min-length 1 :max-length 50} s/Str
                   :tags ^{:min-count 1 :max-count 5 :distinct true} [s/Keyword]})
(s/def EmptyStr {:value ^{:empty true} s/Str})
(s/def EmptyVec {:items ^{:empty true} [s/Int]})
(s/def CollContains {:ids ^{:contains 42} [s/Int]})

;; ============================================================
;; Generation tests
;; ============================================================

(println "=== gen-data with metadata constraints ===")

(println "PositiveInt:" (g/gen-data PositiveInt))
(println "BoundedInt:" (g/gen-data BoundedInt))
(println "Username:" (g/gen-data Username))
(println "Email:" (g/gen-data Email))
(println "Prefixed:" (g/gen-data Prefixed))
(println "Suffixed:" (g/gen-data Suffixed))
(println "ContainsProp:" (g/gen-data ContainsProp))
(println "NonEmpty:" (g/gen-data NonEmpty))
(println "SortedList:" (g/gen-data SortedList))
(println "ReverseSortedList:" (g/gen-data ReverseSortedList))
(println "DistinctList:" (g/gen-data DistinctList))
(println "EvenNumber:" (g/gen-data EvenNumber))
(println "OddNumber:" (g/gen-data OddNumber))
(println "MultipleOf:" (g/gen-data MultipleOf))
(println "Negative:" (g/gen-data Negative))
(println "BoundedStr:" (g/gen-data BoundedStr))
(println "StrictUser:" (g/gen-data StrictUser))
(println "StrictUser with seed:" (g/gen-data StrictUser {:id 42 :name "test"}))
(println "Direct map:" (g/gen-data {:value ^{:positive true} s/Int}))
(println "EmptyStr:" (g/gen-data EmptyStr))
(println "EmptyVec:" (g/gen-data EmptyVec))
(println "CollContains:" (g/gen-data CollContains))

;; Verify constraints
(println "\n=== constraint verification ===")
(let [r (g/gen-data DistinctList)]
  (println "DistinctList distinct?" (= (count (:items r)) (count (set (:items r))))))
(let [r (g/gen-data SortedList)
      items (:items r)]
  (println "SortedList sorted?" (or (empty? items) (apply <= items))))
(let [r (g/gen-data ReverseSortedList)
      items (:items r)]
  (println "ReverseSortedList sorted-desc?" (or (empty? items) (apply >= items))))
