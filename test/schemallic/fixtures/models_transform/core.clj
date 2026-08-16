(ns schemallic.fixtures.models-transform.core
  (:require
   [schemallic.fixtures.models-transform.data :as d]
   [schemallic.fixtures.models-transform.schema :as s]))

(def models-transform-sample
  (delay
    [;; Primitive types
     ["PrimStr" s/PrimStr d/prim-str]
     ["PrimInt" s/PrimInt d/prim-int]
     ["PrimNum" s/PrimNum d/prim-num]
     ["PrimBool" s/PrimBool d/prim-bool]
     ["PrimKeyword" s/PrimKeyword d/prim-keyword]
     ["PrimUuid" s/PrimUuid d/prim-uuid]
     ["PrimInst" s/PrimInst d/prim-inst]

     ;; Constrained types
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

     ;; Schema combinators
     ["StatusEnum" s/StatusEnum d/status-enum]
     ["LitKeyword" s/LitKeyword d/lit-keyword]
     ["LitInt" s/LitInt d/lit-int]
     ["MaybeNum" s/MaybeNum d/maybe-num]
     ["CondPreStrOrInt" s/CondPreStrOrInt d/cond-pre-str-or-int]
     ["RecursiveList" s/RecursiveList d/recursive-list]]))
