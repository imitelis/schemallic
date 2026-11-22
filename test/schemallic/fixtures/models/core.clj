(ns schemallic.fixtures.models.core
  (:require
   [schemallic.fixtures.models.malli :as m]
   [schemallic.fixtures.models.schema :as s]))

(def models-sample
  (delay
    [;; Primitive types
     ["PrimStr" s/PrimStr m/PrimStr :string]
     ["PrimInt" s/PrimInt m/PrimInt :int]
     ["PrimNum" s/PrimNum m/PrimNum :number]
     ["PrimBool" s/PrimBool m/PrimBool :boolean]
     ["PrimSymbol" s/PrimSymbol m/PrimSymbol :symbol]
     ["PrimKeyword" s/PrimKeyword m/PrimKeyword :keyword]
     ["PrimUuid" s/PrimUuid m/PrimUuid :uuid]
     ["PrimInst" s/PrimInst m/PrimInst :inst]
     ["PrimAny" s/PrimAny m/PrimAny :any]

     ;; Basic predicates
     ["PredPositiveInt" s/PredPositiveInt m/PredPositiveInt :fn]
     ["PredNonEmptyString" s/PredNonEmptyString m/PredNonEmptyString :fn]
     ["PredLongString" s/PredLongString m/PredLongString :fn]
     ["PredEvenNumber" s/PredEvenNumber m/PredEvenNumber :fn]
     ["PredValidEmail" s/PredValidEmail m/PredValidEmail :fn]

     ;; Nested predicates
     ["PredUser" s/PredUser m/PredUser :map]
     ["PredUserScores" s/PredUserScores m/PredUserScores :map]
     ["PredCoordinate" s/PredCoordinate m/PredCoordinate :map]
     ["PredVectorOfBoundedInts" s/PredVectorOfBoundedInts m/PredVectorOfBoundedInts :vector]
     ["PredProduct" s/PredProduct m/PredProduct :map]

     ;; Complex predicates
     ["PredUserProfile" s/PredUserProfile m/PredUserProfile :map]
     ["PredGameCharacter" s/PredGameCharacter m/PredGameCharacter :map]
     ["PredApiEndpoint" s/PredApiEndpoint m/PredApiEndpoint :map]
     ["PredOrderItem" s/PredOrderItem m/PredOrderItem :map]
     ["PredComplexOrder" s/PredComplexOrder m/PredComplexOrder :map]

     ;; Basic cond-pre
     ["CondPreIntOrC" s/CondPreIntOrC m/CondPreIntOrC :or]
     ["CondPreAMapOrCMap" s/CondPreAMapOrCMap m/CondPreAMapOrCMap :or]

     ;; Nested cond-pre
     ["CondPreIdk" s/CondPreIdk m/CondPreIdk :or]
     ["CondPreUsername" s/CondPreUsername m/CondPreUsername :or]
     ["CondPrePet" s/CondPrePet m/CondPrePet :or]
     ["CondPreMixed" s/CondPreMixed m/CondPreMixed :or]
     ["CondPreProfile" s/CondPreProfile m/CondPreProfile :or]

     ;; Complex cond-pre
     ["CondPreUserSettings" s/CondPreUserSettings m/CondPreUserSettings :or]
     ["CondPreGameStats" s/CondPreGameStats m/CondPreGameStats :or]
     ["CondPreApiRoute" s/CondPreApiRoute m/CondPreApiRoute :or]
     ["CondPreOrderEntry" s/CondPreOrderEntry m/CondPreOrderEntry :or]
     ["CondPreTransactionRecord" s/CondPreTransactionRecord m/CondPreTransactionRecord :or]

     ;; Basic optional-key
     ["OptUser" s/OptUser m/OptUser :map]
     ["OptProduct" s/OptProduct m/OptProduct :map]

     ;; Nested optional-key
     ["OptUserProfile" s/OptUserProfile m/OptUserProfile :map]
     ["OptApiEndpoint" s/OptApiEndpoint m/OptApiEndpoint :map]
     ["OptGameCharacter" s/OptGameCharacter m/OptGameCharacter :map]
     ["OptOrderItem" s/OptOrderItem m/OptOrderItem :map]

     ;; Complex optional-key 
     ["OptUserSettings" s/OptUserSettings m/OptUserSettings :map]
     ["OptApiRoute" s/OptApiRoute m/OptApiRoute :map]
     ["OptGameCharacterSettings" s/OptGameCharacterSettings m/OptGameCharacterSettings :map]
     ["OptOrderEntry" s/OptOrderEntry m/OptOrderEntry :map]

     ;; Literal schemas
     ["LitString" s/LitString m/LitString :=]
     ["LitNumber" s/LitNumber m/LitNumber :=]
     ["LitBoolean" s/LitBoolean m/LitBoolean :=]
     ["LitKeyword" s/LitKeyword m/LitKeyword :=]
     ["LitSymbol" s/LitSymbol m/LitSymbol :=]
     ["LitUuid" s/LitUuid m/LitUuid :=]
     ["LitInst" s/LitInst m/LitInst :=]
     ["LitInstDate" s/LitInstDate m/LitInstDate :=]
     ["LitInstDateTime" s/LitInstDateTime m/LitInstDateTime :=]
     ["LitNil" s/LitNil m/LitNil :nil]
     ["LitVector" s/LitVector m/LitVector :fn]
     ["LitSet" s/LitSet m/LitSet :fn]
     ["LitMap" s/LitMap m/LitMap :fn]
     ["LitEmptyVector" s/LitEmptyVector m/LitEmptyVector :fn]
     ["LitEmptySet" s/LitEmptySet m/LitEmptySet :fn]
     ["LitEmptyMap" s/LitEmptyMap m/LitEmptyMap :fn]

     ;; Mixed literals
     ["LitMixedMap" s/LitMixedMap m/LitMixedMap :fn]
     ["LitMixedVector" s/LitMixedVector m/LitMixedVector :fn]
     ["LitMixedSet" s/LitMixedSet m/LitMixedSet :fn]
     ["LitMixedTuple" s/LitMixedTuple m/LitMixedTuple :fn]
     ["LitMixedNested" s/LitMixedNested m/LitMixedNested :fn]

     ;; Nested literals
     ["LitConfig" s/LitConfig m/LitConfig :fn]
     ["LitDbConnection" s/LitDbConnection m/LitDbConnection :fn]
     ["LitJsonLike" s/LitJsonLike m/LitJsonLike :fn]

     ;; Definite basic
     ["DefUserRole" s/DefUserRole m/DefUserRole :map]
     ["DefApiConfig" s/DefApiConfig m/DefApiConfig :map]
     ["DefDatabaseConnection" s/DefDatabaseConnection m/DefDatabaseConnection :map]
     ["DefGameSettings" s/DefGameSettings m/DefGameSettings :map]
     ["DefPaymentMethod" s/DefPaymentMethod m/DefPaymentMethod :map]

     ;; Definite nested
     ["DefDockerConfig" s/DefDockerConfig m/DefDockerConfig :map]
     ["DefCloudFunction" s/DefCloudFunction m/DefCloudFunction :map]
     ["DefKubernetesDeployment" s/DefKubernetesDeployment m/DefKubernetesDeployment :map]

     ;; Function predicates
     ["FnCustom" s/FnCustom m/FnCustom :fn]
     ["FnNumber" s/FnNumber m/FnNumber :fn]
     ["FnCollection" s/FnCollection m/FnCollection :fn]

     ;; Basic constrained
     ["ConstPositiveInt" s/ConstPositiveInt m/ConstPositiveInt :and]
     ["ConstNonEmptyString" s/ConstNonEmptyString m/ConstNonEmptyString :and]
     ["ConstLongString" s/ConstLongString m/ConstLongString :and]
     ["ConstMaybeString" s/ConstMaybeString m/ConstMaybeString :and]

     ;; Nested constrained
     ["ConstVectorOfPosInts" s/ConstVectorOfPosInts m/ConstVectorOfPosInts :vector]
     ["ConstStrictIncreasingVector" s/ConstStrictIncreasingVector m/ConstStrictIncreasingVector :and]
     ["ConstCoordinate" s/ConstCoordinate m/ConstCoordinate :and]
     ["ConstUserWithMinAge" s/ConstUserWithMinAge m/ConstUserWithMinAge :map]
     ["ConstCoordinateContainer" s/ConstCoordinateContainer m/ConstCoordinateContainer :map]
     ["ConstUserScores" s/ConstUserScores m/ConstUserScores :map]
     ["ConstUserNickname" s/ConstUserNickname m/ConstUserNickname :map]
     ["ConstVectorOfBoundedInts" s/ConstVectorOfBoundedInts m/ConstVectorOfBoundedInts :vector]
     ["ConstOptionalProfile" s/ConstOptionalProfile m/ConstOptionalProfile :map]
     ["ConstProfileWithTuples" s/ConstProfileWithTuples m/ConstProfileWithTuples :map]

     ;; Core combinators (C14)
     ["PredVal" s/PredVal m/PredVal :fn]
     ["CondPreVal" s/CondPreVal m/CondPreVal :or]
     ["ConstrainedVal" s/ConstrainedVal m/ConstrainedVal :and]
     ["EqVal" s/EqVal m/EqVal :=]
     ["EnumVal" s/EnumVal m/EnumVal :enum]
     ["MaybeVal" s/MaybeVal m/MaybeVal :maybe]
     ["EitherVal" s/EitherVal m/EitherVal :or]
     ["BothVal" s/BothVal m/BothVal :and]
     ["ConditionalVal" s/ConditionalVal m/ConditionalVal :or]
     ["FnVal" s/FnVal m/FnVal :fn]
     ["RegexVal" s/RegexVal m/RegexVal :re]

     ;; Collection & map schemas (C15)
     ["SetVal" s/SetVal m/SetVal :set]
     ["NestedSetVal" s/NestedSetVal m/NestedSetVal :set]
     ["VectorVal" s/VectorVal m/VectorVal :vector]
     ["NestedVectorVal" s/NestedVectorVal m/NestedVectorVal :vector]
     ["TupleVal" s/TupleVal m/TupleVal :tuple]
     ["NestedTupleVal" s/NestedTupleVal m/NestedTupleVal :tuple]
     ["MapOfVal" s/MapOfVal m/MapOfVal :map-of]
     ["NestedMapOfVal" s/NestedMapOfVal m/NestedMapOfVal :map-of]
     ["MapVal" s/MapVal m/MapVal :map]
     ["NestedMapVal" s/NestedMapVal m/NestedMapVal :map]

     ;; Nested schemas
     ["PersonAge" s/PersonAge m/PersonAge :or]
     ["Animal" s/Animal m/Animal :map]
     ["Employee" s/Employee m/Employee :map]
     ["OrderItem" s/OrderItem m/OrderItem :tuple]
     ["Order" s/Order m/Order :map]
     ["Project" s/Project m/Project :map]
     ["Grade" s/Grade m/Grade :or]
     ["Course" s/Course m/Course :map]
     ["Student" s/Student m/Student :map]

     ;; Function complex
     ["ConfigValidator" s/ConfigValidator m/ConfigValidator :map]
     ["UserProfile" s/UserProfile m/UserProfile :map]
     ["APIEndpoint" s/APIEndpoint m/APIEndpoint :map]
     ["GameEntity" s/GameEntity m/GameEntity :map]
     ["WorkflowStep" s/WorkflowStep m/WorkflowStep :map]

     ;; Medium complex
     ["Product" s/Product m/Product :map]
     ["APIConfig" s/APIConfig m/APIConfig :map]
     ["Post" s/Post m/Post :map]
     ["Leaderboard" s/Leaderboard m/Leaderboard :map]
     ["IoTDevice" s/IoTDevice m/IoTDevice :map]

     ;; Ultra complex
     ["GameCharacter" s/GameCharacter m/GameCharacter :map]
     ["Company" s/Company m/Company :map]
     ["Experiment" s/Experiment m/Experiment :map]

     ;; Closed schemas
     ["ClosedUser" s/ClosedUser m/ClosedUser :map]
     ["ClosedCompany" s/ClosedCompany m/ClosedCompany :map]
     ["ClosedConfig" s/ClosedConfig m/ClosedConfig :map]

     ;; Open schemas
     ["OpenUser" s/OpenUser m/OpenUser :map]
     ["OpenProject" s/OpenProject m/OpenProject :map]
     ["OpenOrder" s/OpenOrder m/OpenOrder :map]

     ;; Metadata schema schemas
     ["MetaSchemaProfile" s/MetaSchemaProfile m/MetaSchemaProfile :map]
     ["MetaSchemaProduct" s/MetaSchemaProduct m/MetaSchemaProduct :map]
     ["MetaSchemaApiResponse" s/MetaSchemaApiResponse m/MetaSchemaApiResponse :map]

     ;; Metadata var schemas
     ["MetaVarProfile" s/MetaVarProfile m/MetaVarProfile :map]
     ["MetaVarUser" s/MetaVarUser m/MetaVarUser :map]
     ["MetaVarTransaction" s/MetaVarTransaction m/MetaVarTransaction :map]

     ;; With-meta schemas
     ["WithMetaProfile" s/WithMetaProfile m/WithMetaProfile :map]
     ["WithMetaOrder" s/WithMetaOrder m/WithMetaOrder :map]
     ["WithMetaNotification" s/WithMetaNotification m/WithMetaNotification :map]

     ;; Docstring schemas
     ["DocProfile" s/DocProfile m/DocProfile :map]
     ["DocProduct" s/DocProduct m/DocProduct :map]
     ["DocEvent" s/DocEvent m/DocEvent :map]
     ["DocTask" s/DocTask m/DocTask :map]
     ["DocApiResponse" s/DocApiResponse m/DocApiResponse :map]

     ;; Docstring + metadata schemas
     ["DocMetaProfile" s/DocMetaProfile m/DocMetaProfile :map]
     ["DocMetaOrder" s/DocMetaOrder m/DocMetaOrder :map]
     ["DocMetaNotification" s/DocMetaNotification m/DocMetaNotification :map]

     ;; Docstring + with-meta schemas
     ["DocWithMetaProfile" s/DocWithMetaProfile m/DocWithMetaProfile :map]
     ["DocWithMetaOrder" s/DocWithMetaOrder m/DocWithMetaOrder :map]
     ["DocWithMetaNotification" s/DocWithMetaNotification m/DocWithMetaNotification :map]

     ;; Recursive schemas
     ["RecursiveTree" s/RecursiveTree m/RecursiveTree :map]
     ["RecursiveList" s/RecursiveList m/RecursiveList :map]
     ["RecursiveBinaryTree" s/RecursiveBinaryTree m/RecursiveBinaryTree :map]]))
