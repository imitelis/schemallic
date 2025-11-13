(ns schemallic.core-test
  (:require
   [schema.core :as s]
   [schemallic.core :refer [schema->malli]]
   [schemallic.helpers :refer [malli=]]))

;; Primitive type tests
(def sStr s/Str)
(def mStr [:string])
(schema->malli sStr)
(= mStr (schema->malli sStr))

(def sInt s/Int)
(def mInt [:int])
(schema->malli sInt)
(= mInt (schema->malli sInt))

(def sNum s/Num)
(def mNum [:float])
(schema->malli sNum)
(= mNum (schema->malli sNum))

(def sBool s/Bool)
(def mBool [:boolean])
(schema->malli sBool)
(= mBool (schema->malli sBool))

(def sKeyword s/Keyword)
(def mKeyword [:keyword])
(schema->malli sKeyword)
(= mKeyword (schema->malli sKeyword))

(def sUuid s/Uuid)
(def mUuid [:uuid])
(schema->malli sUuid)
(= mUuid (schema->malli sUuid))

(def sAny s/Any)
(def mAny [:any])
(schema->malli sAny)
(= mAny (schema->malli sAny))

;; Enum test
(def sEnum (s/enum :a :b :c))
(def mEnum [:enum :c :b :a])
(schema->malli sEnum)
(= mEnum (schema->malli sEnum))

;; Eq test
(def sEqVal (s/eq "hello"))
(def mEqVal [:eq "hello"])
(schema->malli sEqVal)
(= mEqVal (schema->malli sEqVal))

;; Maybe test
(def sMaybe (s/maybe s/Str))
(def mMaybe [:maybe :string])
(schema->malli sMaybe)
(= mMaybe (schema->malli sMaybe))

;; Conditional test
(def sConditional (s/conditional string? s/Str number? s/Int))
(def mConditional [:or :string :int])
(schema->malli sConditional)
(= mConditional (schema->malli sConditional))

;; Set test
(def sSet #{s/Str})
(def mSet [:set :string])
(schema->malli sSet)
(= mSet (schema->malli sSet))

;; Vector test - single element
(def sVector [s/Str])
(def mVector [:vector :string])
(schema->malli sVector)
(= mVector (schema->malli sVector))

;; Vector test - tuple
(def sTuple [s/Str s/Int s/Bool])
(def mTuple [:tuple :string :int :boolean])
(schema->malli sTuple)
(= mTuple (schema->malli sTuple))

;; Map test - simple
(def sMap {:name s/Str :age s/Int})
(def mMap [:map [:name :string] [:age :int]])
(schema->malli sMap)
(= mMap (schema->malli sMap))

;; Map test - nested
(def sNestedMap {:user {:name s/Str :age s/Int} :active s/Bool})
(def mNestedMap [:map [:user [:map [:name :string] [:age :int]]] [:active :boolean]])
(schema->malli sNestedMap)
(= mNestedMap (schema->malli sNestedMap))

;; Function predicate test
(def sFn string?)
(def mFn [:fn string?])
(schema->malli sFn)
(= mFn (schema->malli sFn))

;; Regex test
(def sRegex #"[a-z]+")
(def mRegex [:re #"[a-z]+"])
(malli= [:re #"[a-z]+"] [:re #"[a-z]+"])
(schema->malli sRegex)
(malli= mRegex (schema->malli sRegex))

