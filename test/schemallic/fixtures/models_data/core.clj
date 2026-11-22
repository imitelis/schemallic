(ns schemallic.fixtures.models-data.core
  (:require
   [schemallic.fixtures.models-data.invalid :as i]
   [schemallic.fixtures.models-data.valid :as v]
   [schemallic.fixtures.models.schema :as s]))

(def models-data-sample
  (delay
    [;; Primitive types
     ["PrimStr" s/PrimStr v/prim-str i/prim-str]
     ["PrimInt" s/PrimInt v/prim-int i/prim-int]
     ["PrimNum" s/PrimNum v/prim-num i/prim-num]
     ["PrimBool" s/PrimBool v/prim-bool i/prim-bool]
     ["PrimSymbol" s/PrimSymbol v/prim-symbol i/prim-symbol]
     ["PrimKeyword" s/PrimKeyword v/prim-keyword i/prim-keyword]
     ["PrimUuid" s/PrimUuid v/prim-uuid i/prim-uuid]
     ["PrimInst" s/PrimInst v/prim-inst i/prim-inst]
     ;; ["PrimAny" s/PrimAny v/prim-any i/prim-any] ;; <- cannot invalidate any!

     ;; Basic predicates
     ["PredPositiveInt" s/PredPositiveInt v/pred-positive-int i/pred-positive-int]
     ["PredNonEmptyString" s/PredNonEmptyString v/pred-non-empty-string i/pred-non-empty-string]
     ["PredLongString" s/PredLongString v/pred-long-string i/pred-long-string]
     ["PredEvenNumber" s/PredEvenNumber v/pred-even-number i/pred-even-number]
     ["PredValidEmail" s/PredValidEmail v/pred-valid-email i/pred-valid-email]

     ;; Nested predicates
     ["PredUser" s/PredUser v/pred-user i/pred-user]
     ["PredUserScores" s/PredUserScores v/pred-user-scores i/pred-user-scores]
     ["PredCoordinate" s/PredCoordinate v/pred-coordinate i/pred-coordinate]
     ["PredVectorOfBoundedInts" s/PredVectorOfBoundedInts v/pred-vector-of-bounded-ints i/pred-vector-of-bounded-ints]
     ["PredProduct" s/PredProduct v/pred-product i/pred-product]

     ;; Complex predicates
     ["PredUserProfile" s/PredUserProfile v/pred-user-profile i/pred-user-profile]
     ["PredGameCharacter" s/PredGameCharacter v/pred-game-character i/pred-game-character]
     ["PredApiEndpoint" s/PredApiEndpoint v/pred-api-endpoint i/pred-api-endpoint]
     ["PredOrderItem" s/PredOrderItem v/pred-order-item i/pred-order-item]
     ["PredComplexOrder" s/PredComplexOrder v/pred-complex-order i/pred-complex-order]

     ;; Basic cond-pre 
     ["CondPreIntOrC" s/CondPreIntOrC v/cond-pre-int-or-c i/cond-pre-int-or-c]
     ["CondPreAMapOrCMap" s/CondPreAMapOrCMap v/cond-pre-a-map-or-c-map i/cond-pre-a-map-or-c-map]

     ;; Nested cond-pre
     ["CondPreIdk" s/CondPreIdk v/cond-pre-idk i/cond-pre-idk]
     ["CondPreUsername" s/CondPreUsername v/cond-pre-username i/cond-pre-username]
     ["CondPrePet" s/CondPrePet v/cond-pre-pet i/cond-pre-pet]
     ["CondPreMixed" s/CondPreMixed v/cond-pre-mixed i/cond-pre-mixed]
     ["CondPreProfile" s/CondPreProfile v/cond-pre-profile i/cond-pre-profile]

     ;; Complex cond-pre
     ["CondPreUserSettings" s/CondPreUserSettings v/cond-pre-user-settings i/cond-pre-user-settings]
     ["CondPreGameStats" s/CondPreGameStats v/cond-pre-game-stats i/cond-pre-game-stats]
     ["CondPreApiRoute" s/CondPreApiRoute v/cond-pre-api-route i/cond-pre-api-route]
     ["CondPreOrderEntry" s/CondPreOrderEntry v/cond-pre-order-entry i/cond-pre-order-entry]
     ["CondPreTransactionRecord" s/CondPreTransactionRecord v/cond-pre-transaction-record i/cond-pre-transaction-record]

      ;; Basic optional-key
     ["OptUser" s/OptUser v/opt-user i/opt-user]
     ["OptProduct" s/OptProduct v/opt-product i/opt-product]

      ;; Nested optional-key
     ["OptUserProfile" s/OptUserProfile v/opt-user-profile i/opt-user-profile]
     ["OptApiEndpoint" s/OptApiEndpoint v/opt-api-endpoint i/opt-api-endpoint]
     ["OptGameCharacter" s/OptGameCharacter v/opt-game-character i/opt-game-character]
     ["OptOrderItem" s/OptOrderItem v/opt-order-item i/opt-order-item]

      ;; Complex optional-key
     ["OptUserSettings" s/OptUserSettings v/opt-user-settings i/opt-user-settings]
     ["OptApiRoute" s/OptApiRoute v/opt-api-route i/opt-api-route]
     ["OptGameCharacterSettings" s/OptGameCharacterSettings v/opt-game-character-settings i/opt-game-character-settings]
     ["OptOrderEntry" s/OptOrderEntry v/opt-order-entry i/opt-order-entry]

      ;; Literal schemas
     ["LitString" s/LitString v/lit-string i/lit-string]
     ["LitNumber" s/LitNumber v/lit-number i/lit-number]
     ["LitBoolean" s/LitBoolean v/lit-boolean i/lit-boolean]
     ["LitKeyword" s/LitKeyword v/lit-keyword i/lit-keyword]
     ["LitSymbol" s/LitSymbol v/lit-symbol i/lit-symbol]
     ["LitUuid" s/LitUuid v/lit-uuid i/lit-uuid]
     ["LitInst" s/LitInst v/lit-inst i/lit-inst]
     ["LitInstDate" s/LitInstDate v/lit-inst-date i/lit-inst-date]
     ["LitInstDateTime" s/LitInstDateTime v/lit-inst-date-time i/lit-inst-date-time]
     ["LitNil" s/LitNil v/lit-nil i/lit-nil]
     ["LitVector" s/LitVector v/lit-vector i/lit-vector]
     ["LitSet" s/LitSet v/lit-set i/lit-set]
     ["LitMap" s/LitMap v/lit-map i/lit-map]
     ["LitEmptyVector" s/LitEmptyVector v/lit-empty-vector i/lit-empty-vector]
     ["LitEmptySet" s/LitEmptySet v/lit-empty-set i/lit-empty-set]
     ["LitEmptyMap" s/LitEmptyMap v/lit-empty-map i/lit-empty-map]

     ;; Mixed literals
     ["LitMixedMap" s/LitMixedMap v/lit-mixed-map i/lit-mixed-map]
     ["LitMixedVector" s/LitMixedVector v/lit-mixed-vector i/lit-mixed-vector]
     ["LitMixedSet" s/LitMixedSet v/lit-mixed-set i/lit-mixed-set]
     ["LitMixedTuple" s/LitMixedTuple v/lit-mixed-tuple i/lit-mixed-tuple]
     ["LitMixedNested" s/LitMixedNested v/lit-mixed-nested i/lit-mixed-nested]

     ;; Nested literals 
     ["LitConfig" s/LitConfig v/lit-config i/lit-config]
     ["LitDbConnection" s/LitDbConnection v/lit-db-connection i/lit-db-connection]
     ["LitJsonLike" s/LitJsonLike v/lit-json-like i/lit-json-like]

     ;; Definite basic
     ["DefUserRole" s/DefUserRole v/def-user-role i/def-user-role]
     ["DefApiConfig" s/DefApiConfig v/def-api-config i/def-api-config]
     ["DefDatabaseConnection" s/DefDatabaseConnection v/def-database-connection i/def-database-connection]
     ["DefGameSettings" s/DefGameSettings v/def-game-settings i/def-game-settings]
     ["DefPaymentMethod" s/DefPaymentMethod v/def-payment-method i/def-payment-method]

     ;; Definite nested
     ["DefDockerConfig" s/DefDockerConfig v/def-docker-config i/def-docker-config]
     ["DefCloudFunction" s/DefCloudFunction v/def-cloud-function i/def-cloud-function]
     ["DefKubernetesDeployment" s/DefKubernetesDeployment v/def-kubernetes-deployment i/def-kubernetes-deployment]

     ;; Function predicates
     ["FnCustom" s/FnCustom v/fn-custom i/fn-custom]
     ["FnNumber" s/FnNumber v/fn-number i/fn-number]
     ["FnCollection" s/FnCollection v/fn-collection i/fn-collection]

     ;; Basic constrained
     ["ConstPositiveInt" s/ConstPositiveInt v/const-positive-int i/const-positive-int]
     ["ConstNonEmptyString" s/ConstNonEmptyString v/const-non-empty-string i/const-non-empty-string]
     ["ConstLongString" s/ConstLongString v/const-long-string i/const-long-string]
     ["ConstMaybeString" s/ConstMaybeString v/const-maybe-string i/const-maybe-string]

     ;; Nested constrained
     ["ConstVectorOfPosInts" s/ConstVectorOfPosInts v/const-vector-of-pos-ints i/const-vector-of-pos-ints]
     ["ConstStrictIncreasingVector" s/ConstStrictIncreasingVector v/const-strict-increasing-vector i/const-strict-increasing-vector]
     ["ConstCoordinate" s/ConstCoordinate v/const-coordinate i/const-coordinate]
     ["ConstUserWithMinAge" s/ConstUserWithMinAge v/const-user-with-min-age i/const-user-with-min-age]
     ["ConstCoordinateContainer" s/ConstCoordinateContainer v/const-coordinate-container i/const-coordinate-container]
     ["ConstUserScores" s/ConstUserScores v/const-user-scores i/const-user-scores]
     ["ConstUserNickname" s/ConstUserNickname v/const-user-nickname i/const-user-nickname]
     ["ConstVectorOfBoundedInts" s/ConstVectorOfBoundedInts v/const-vector-of-bounded-ints i/const-vector-of-bounded-ints]
     ["ConstOptionalProfile" s/ConstOptionalProfile v/const-optional-profile i/const-optional-profile]
     ["ConstProfileWithTuples" s/ConstProfileWithTuples v/const-profile-with-tuples i/const-profile-with-tuples]

     ;; Core combinators (C14)
     ["PredVal" s/PredVal v/pred-val i/pred-val]
     ["CondPreVal" s/CondPreVal v/cond-pre-val i/cond-pre-val]
     ["ConstrainedVal" s/ConstrainedVal v/constrained-val i/constrained-val]
     ["EqVal" s/EqVal v/eq-val i/eq-val]
     ["EnumVal" s/EnumVal v/enum-val i/enum-val]
     ["MaybeVal" s/MaybeVal v/maybe-val i/maybe-val]
     ["EitherVal" s/EitherVal v/either-val i/either-val]
     ["BothVal" s/BothVal v/both-val i/both-val]
     ["ConditionalVal" s/ConditionalVal v/conditional-val i/conditional-val]
     ["FnVal" s/FnVal v/fn-val i/fn-val]
     ["RegexVal" s/RegexVal v/regex-val i/regex-val]

     ;; Collection & map schemas (C15)
     ["SetVal" s/SetVal v/set-val i/set-val]
     ["NestedSetVal" s/NestedSetVal v/nested-set-val i/nested-set-val]
     ["VectorVal" s/VectorVal v/vector-val i/vector-val]
     ["NestedVectorVal" s/NestedVectorVal v/nested-vector-val i/nested-vector-val]
     ["TupleVal" s/TupleVal v/tuple-val i/tuple-val]
     ["NestedTupleVal" s/NestedTupleVal v/nested-tuple-val i/nested-tuple-val]
     ["MapOfVal" s/MapOfVal v/map-of-val i/map-of-val]
     ["NestedMapOfVal" s/NestedMapOfVal v/nested-map-of-val i/nested-map-of-val]
     ["MapVal" s/MapVal v/map-val i/map-val]
     ["NestedMapVal" s/NestedMapVal v/nested-map-val i/nested-map-val]

     ;; Nested schemas
     ["PersonAge" s/PersonAge v/person-age i/person-age]
     ["Animal" s/Animal v/animal i/animal]
     ["Employee" s/Employee v/employee i/employee]
     ["OrderItem" s/OrderItem v/order-item i/order-item]
     ["Order" s/Order v/order i/order]
     ["Project" s/Project v/project i/project]
     ["Grade" s/Grade v/grade i/grade]
     ["Course" s/Course v/course i/course]
     ["Student" s/Student v/student i/student]

     ;; Function complex
     ["ConfigValidator" s/ConfigValidator v/config-validator i/config-validator]
     ["UserProfile" s/UserProfile v/user-profile i/user-profile]
     ["APIEndpoint" s/APIEndpoint v/api-endpoint i/api-endpoint]
     ["GameEntity" s/GameEntity v/game-entity i/game-entity]
     ["WorkflowStep" s/WorkflowStep v/workflow-step i/workflow-step]

     ;; Medium complex 
     ["Product" s/Product v/product i/product]
     ["APIConfig" s/APIConfig v/api-config i/api-config]
     ["Post" s/Post v/post i/post]
     ["Leaderboard" s/Leaderboard v/leaderboard i/leaderboard]
     ["IoTDevice" s/IoTDevice v/iot-device i/iot-device]

     ;; Ultra complex
     ["GameCharacter" s/GameCharacter v/game-character i/game-character]
     ["Company" s/Company v/company i/company]
     ["Experiment" s/Experiment v/experiment i/experiment]

     ;; N/A [form]: Closed/Open, MetaSchema*, MetaVar*, WithMeta*, Doc*, DocMeta*, DocWithMeta* — form-level only (see models and models-valued)

     ;; Recursive schemas
     ["RecursiveTree" s/RecursiveTree v/recursive-tree i/recursive-tree]
     ["RecursiveList" s/RecursiveList v/recursive-list i/recursive-list]
     ["RecursiveBinaryTree" s/RecursiveBinaryTree v/recursive-binary-tree i/recursive-binary-tree]]))
