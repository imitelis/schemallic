(ns schemallic.fixtures.models.core
  (:require
   [schemallic.fixtures.models.malli :as m]
   [schemallic.fixtures.models.schema :as s]))

(def models-sample
  [;; Primitive types
   ["PrimStr" s/PrimStr m/PrimStr]
   ["PrimInt" s/PrimInt m/PrimInt]
   ["PrimNum" s/PrimNum m/PrimNum]
   ["PrimBool" s/PrimBool m/PrimBool]
   ["PrimSymbol" s/PrimSymbol m/PrimSymbol]
   ["PrimKeyword" s/PrimKeyword m/PrimKeyword]
   ["PrimUuid" s/PrimUuid m/PrimUuid]
   ["PrimAny" s/PrimAny m/PrimAny]

   ;; Basic predicates
   ["PredPositiveInt" s/PredPositiveInt m/PredPositiveInt]
   ["PredNonEmptyString" s/PredNonEmptyString m/PredNonEmptyString]
   ["PredLongString" s/PredLongString m/PredLongString]
   ["PredEvenNumber" s/PredEvenNumber m/PredEvenNumber]
   ["PredValidEmail" s/PredValidEmail m/PredValidEmail]

   ;; Nested predicates
   ["PredUser" s/PredUser m/PredUser]
   ["PredUserScores" s/PredUserScores m/PredUserScores]
   ["PredCoordinate" s/PredCoordinate m/PredCoordinate]
   ["PredVectorOfBoundedInts" s/PredVectorOfBoundedInts m/PredVectorOfBoundedInts]
   ["PredProduct" s/PredProduct m/PredProduct]

   ;; Complex predicates
   ["PredUserProfile" s/PredUserProfile m/PredUserProfile]
   ["PredGameCharacter" s/PredGameCharacter m/PredGameCharacter]
   ["PredApiEndpoint" s/PredApiEndpoint m/PredApiEndpoint]
   ["PredOrderItem" s/PredOrderItem m/PredOrderItem]
   ["PredComplexOrder" s/PredComplexOrder m/PredComplexOrder]

   ;; Basic cond-pre
   ["CondPreIntOrC" s/CondPreIntOrC m/CondPreIntOrC]
   ["CondPreAMapOrCMap" s/CondPreAMapOrCMap m/CondPreAMapOrCMap]

   ;; Nested cond-pre
   ["CondPreIdl" s/CondPreIdk m/CondPreIdk]
   ["CondPreUsername" s/CondPreUsername m/CondPreUsername]
   ["CondPrePet" s/CondPrePet m/CondPrePet]
   ["CondPreMixed" s/CondPreMixed m/CondPreMixed]
   ["CondPreProfile" s/CondPreProfile m/CondPreProfile]

   ;; Complex cond-pre
   ["CondPreUserSettings" s/CondPreUserSettings m/CondPreUserSettings]
   ["CondPreGameStats" s/CondPreGameStats m/CondPreGameStats]
   ["CondPreApiRoute" s/CondPreApiRoute m/CondPreApiRoute]
   ["CondPreOrderEntry" s/CondPreOrderEntry m/CondPreOrderEntry]
   ["CondPreTransactionRecord" s/CondPreTransactionRecord m/CondPreTransactionRecord]

   ;; Literal schemas
   ["LitString" s/LitString m/LitString]
   ["LitNumber" s/LitNumber m/LitNumber]
   ["LitBoolean" s/LitBoolean m/LitBoolean]
   ["LitKeyword" s/LitKeyword m/LitKeyword]
   ["LitSymbol" s/LitSymbol m/LitSymbol]
   ["LitUuid" s/LitUuid m/LitUuid]
   ["LitInst" s/LitInst m/LitInst]
   ["LitInstDate" s/LitInstDate m/LitInstDate]
   ["LitInstDateTime" s/LitInstDateTime m/LitInstDateTime]
   ["LitNil" s/LitNil m/LitNil]
   ["LitVector" s/LitVector m/LitVector]
   ["LitSet" s/LitSet m/LitSet]
   ["LitMap" s/LitMap m/LitMap]
   ["LitEmptyVector" s/LitEmptyVector m/LitEmptyVector]
   ["LitEmptySet" s/LitEmptySet m/LitEmptySet]
   ["LitEmptyMap" s/LitEmptyMap m/LitEmptyMap]
   ["LitEmptyMap" s/LitEmptyMap m/LitEmptyMap]

   ;; Mixed literals
   ["LitMixedMap" s/LitMixedMap m/LitMixedMap]
   ["LitMixedVector" s/LitMixedVector m/LitMixedVector]
   ["LitMixedSet" s/LitMixedSet m/LitMixedSet]
   ["LitMixedTuple" s/LitMixedTuple m/LitMixedTuple]

   ;; Nested literals
   ["LitConfig" s/LitConfig m/LitConfig]
   ["LitDbConnection" s/LitDbConnection m/LitDbConnection]
   ["LitJsonLike" s/LitJsonLike m/LitJsonLike]

   ;; Definite basic
   ["DefUserRole" s/DefUserRole m/DefUserRole]
   ["DefApiConfig" s/DefApiConfig m/DefApiConfig]
   ["DefDatabaseConnection" s/DefDatabaseConnection m/DefDatabaseConnection]
   ["DefGameSettings" s/DefGameSettings m/DefGameSettings]
   ["DefPaymentMethod" s/DefPaymentMethod m/DefPaymentMethod]

   ;; Definite nested
   ["DefDockerConfig" s/DefDockerConfig m/DefDockerConfig]
   ["DefCloudFunction" s/DefCloudFunction m/DefCloudFunction]
   ["DefKubernetesDeployment" s/DefKubernetesDeployment m/DefKubernetesDeployment]

   ;; Function predicates
   ["FnCustom" s/FnCustom m/FnCustom]
   ["FnNumber" s/FnNumber m/FnNumber]
   ["FnCollection" s/FnCollection m/FnCollection]

   ;; Basic constrained
   ["ConstPositiveInt" s/ConstPositiveInt m/ConstPositiveInt]
   ["ConstNonEmptyString" s/ConstNonEmptyString m/ConstNonEmptyString]
   ["ConstLongString" s/ConstLongString m/ConstLongString]
   ["ConstMaybeString" s/ConstMaybeString m/ConstMaybeString]

   ;; Nested constrained
   ["ConstVectorOfPosInts" s/ConstVectorOfPosInts m/ConstVectorOfPosInts]
   ["ConstStrictIncreasingVector" s/ConstStrictIncreasingVector m/ConstStrictIncreasingVector]
   ["ConstCoordinate" s/ConstCoordinate m/ConstCoordinate]
   ["ConstUserWithMinAge" s/ConstUserWithMinAge m/ConstUserWithMinAge]
   ["ConstCoordinateContainer" s/ConstCoordinateContainer m/ConstCoordinateContainer]
   ["ConstUserScores" s/ConstUserScores m/ConstUserScores]
   ["ConstUserNickname" s/ConstUserNickname m/ConstUserNickname]
   ["ConstVectorOfBoundedInts" s/ConstVectorOfBoundedInts m/ConstVectorOfBoundedInts]
   ["ConstOptionalProfile" s/ConstOptionalProfile m/ConstOptionalProfile]
   ["ConstProfileWithTuples" s/ConstProfileWithTuples m/ConstProfileWithTuples]

   ;; Basic schemas
   ["PredVal" s/PredVal m/PredVal]
   ["CondPreVal" s/CondPreVal m/CondPreVal]
   ["ConstrainedVal" s/ConstrainedVal m/ConstrainedVal]
   ["EqVal" s/EqVal m/EqVal]
   ["EnumVal" s/EnumVal m/EnumVal]
   ["MaybeVal" s/MaybeVal m/MaybeVal]
   ["ConditionalVal" s/ConditionalVal m/ConditionalVal]
   ["SetVal" s/SetVal m/SetVal]
   ["NestedSetVal" s/NestedSetVal m/NestedSetVal]
   ["VectorVal" s/VectorVal m/VectorVal]
   ["NestedVectorVal" s/NestedVectorVal m/NestedVectorVal]
   ["TupleVal" s/TupleVal m/TupleVal]
   ["NestedTupleVal" s/NestedTupleVal m/NestedTupleVal]
   ["MapOfVal" s/MapOfVal m/MapOfVal]
   ["NestedMapOfVal" s/NestedMapOfVal m/NestedMapOfVal]
   ["MapVal" s/MapVal m/MapVal]
   ["NestedMapVal" s/NestedMapVal m/NestedMapVal]
   ["FnVal" s/FnVal m/FnVal]
   ["RegexVal" s/RegexVal m/RegexVal]

   ;; Nested schemas
   ["PersonAge" s/PersonAge m/PersonAge]
   ["Animal" s/Animal m/Animal]
   ["Employee" s/Employee m/Employee]
   ["OrderItem" s/OrderItem m/OrderItem]
   ["Order" s/Order m/Order]
   ["Project" s/Project m/Project]
   ["Grade" s/Grade m/Grade]
   ["Course" s/Course m/Course]
   ["Student" s/Student m/Student]

   ;; Function complex
   ["ConfigValidator" s/ConfigValidator m/ConfigValidator]
   ["UserProfile" s/UserProfile m/UserProfile]
   ["APIEndpoint" s/APIEndpoint m/APIEndpoint]
   ["GameEntity" s/GameEntity m/GameEntity]
   ["WorkflowStep" s/WorkflowStep m/WorkflowStep]

   ;; Medium complex
   ["Product" s/Product m/Product]
   ["APIConfig" s/APIConfig m/APIConfig]
   ["Post" s/Post m/Post]
   ["Leaderboard" s/Leaderboard m/Leaderboard]
   ["IoTDevice" s/IoTDevice m/IoTDevice]

   ;; Ultra complex
   ["GameCharacter" s/GameCharacter m/GameCharacter]
   ["Company" s/Company m/Company]
   ["Experiment" s/Experiment m/Experiment]])
