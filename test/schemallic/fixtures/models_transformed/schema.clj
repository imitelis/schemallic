(ns schemallic.fixtures.models-transformed.schema
  (:require
   [schemallic.core :as s]))

;; Primitive types
(s/def PrimStr s/Str)
(s/def PrimInt s/Int)
(s/def PrimNum s/Num)
(s/def PrimBool s/Bool)
(s/def PrimKeyword s/Keyword)
(s/def PrimUuid s/Uuid)
(s/def PrimInst s/Inst)

;; Constrained types
(s/def ConstPositiveInt (s/constrained s/Int pos?))
(s/def ConstNonEmptyString (s/constrained s/Str #(> (count %) 0)))
(s/def ConstEmail (s/constrained s/Str #(re-matches #".*@.*\..*" %)))

;; Map schemas
(s/def OptUser
  {:id s/Int
   (s/optional-key :name) s/Str})

(s/def WithDefault
  {:id s/Int
   :age ^{:default 7} s/Int})

(s/def Address
  {:street s/Str :city s/Str :zip s/Str})

(s/def Person
  {:name s/Str
   :address Address})

(s/def StringToIntMap {s/Str s/Int})

(s/def UserProfile
  {:username s/Str
   :email s/Str
   (s/optional-key :age) s/Int})

(s/def MapOfMaps {s/Keyword {s/Str s/Int}})

;; Collection schemas
(s/def Tagged
  {:id s/Uuid
   :tags [s/Str]})

(s/def BoundedVector
  [(s/constrained s/Int #(<= 1 % 10))])

(s/def Coordinate
  [(s/constrained s/Num #(>= % 0))])

(s/def SetKeywords #{s/Keyword})
(s/def SetInts #{s/Int})

(s/def TupleMixed [s/Int s/Str s/Keyword])
(s/def NestedTuple [[s/Int s/Str]])

(s/def VecMaps [{:id s/Int :sku s/Str}])

;; Schema combinators
(s/def StatusEnum (s/enum :active :inactive :pending))

(s/def LitKeyword :active)
(s/def LitInt 42)

(s/def MaybeNum (s/maybe s/Num))

(s/def CondPreStrOrInt (s/cond-pre string? s/Str int? s/Int))

(declare RecursiveList)
(s/def RecursiveList
  {:value s/Int
   :next (s/maybe (s/recursive #'RecursiveList))})
