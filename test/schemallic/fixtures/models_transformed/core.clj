(ns schemallic.fixtures.models-transformed.core
  (:require
   [schemallic.fixtures.models-transformed.data :as d]
   [schemallic.fixtures.models-transformed.schema :as s]))

(def models-transformed-sample
  (delay
    [;; Primitive types
     ["PrimStr" s/PrimStr d/prim-str]
     ["PrimInt" s/PrimInt d/prim-int]
     ["PrimNum" s/PrimNum d/prim-num]
     ["PrimBool" s/PrimBool d/prim-bool]
     ["PrimKeyword" s/PrimKeyword d/prim-keyword]
     ["PrimUuid" s/PrimUuid d/prim-uuid]
     ["PrimInst" s/PrimInst d/prim-inst]
     ;; N/A [runtime]: PrimAny

     ;; Constrained schemas (C13)
     ["ConstPositiveInt" s/ConstPositiveInt d/const-positive-int]
     ["ConstNonEmptyString" s/ConstNonEmptyString d/const-non-empty-string]
     ["ConstEmail" s/ConstEmail d/const-email]

     ;; Map schemas
     ["OptUser" s/OptUser d/opt-user]
     ["WithDefault" s/WithDefault d/with-default]
     ["Address" s/Address d/address]
     ["Person" s/Person d/person]
     ["StringToIntMap" s/StringToIntMap d/string-to-int-map]
     ["UserProfile" s/UserProfile d/user-profile]
     ["MapOfMaps" s/MapOfMaps d/map-of-maps]

     ;; Collection schemas
     ["Tagged" s/Tagged d/tagged]
     ["BoundedVector" s/BoundedVector d/bounded-vector]
     ["Coordinate" s/Coordinate d/coordinate]
     ["SetKeywords" s/SetKeywords d/set-keywords]
     ["SetInts" s/SetInts d/set-ints]
     ["TupleMixed" s/TupleMixed d/tuple-mixed]
     ["NestedTuple" s/NestedTuple d/nested-tuple]
     ["VecMaps" s/VecMaps d/vec-maps]

     ;; cond-pre (C05)
     ["CondPreStrOrInt" s/CondPreStrOrInt d/cond-pre-str-or-int]

     ;; Literal schemas (C07)
     ["LitKeyword" s/LitKeyword d/lit-keyword]
     ["LitInt" s/LitInt d/lit-int]

     ;; Core combinators (C14)
     ["StatusEnum" s/StatusEnum d/status-enum]
     ["MaybeNum" s/MaybeNum d/maybe-num]

     ;; Recursive schemas (C22)
     ["RecursiveList" s/RecursiveList d/recursive-list]]))
