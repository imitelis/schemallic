(ns schemallic.fixtures.functions-data.invalid)

;; Primitive types
(def boolToStringInput "not-bool")
(def boolToNumberInput "not-bool")
(def stringToNumberInput 123)
(def stringToBoolInput 456)
(def intToStringInput "not-int")
(def intToBoolInput "not-int")
(def numberToStringInput true)
(def keywordToStringInput 123)
(def symbolToStringInput :not-symbol)
(def uuidToStringInput "not-uuid")

;; Basic predicates
(def numberToPositiveInput "not-number")
(def stringToNonEmptyInput 123)
(def intToEvenInput "not-int")
(def stringToEmailFormatInput 456)
(def ageToAdultInput "not-int")

;; Nested predicates
(def generatePredUserInputs ["not-int" 123 "not-int"])
(def generatePredUserScoresInputs ["not-int" "not-vector"])
(def generatePredCoordinateInputs ["not-num" "not-num"])
(def generatePredVectorBoundedIntsInput "not-vector")
(def generatePredProductInputs [123 456])

;; Complex predicates
(def passwordToStrongInput 123)

;; Function predicates
(def createCustomFunctionPredicateInput 123)
(def createFunctionNumberInput "not-int")
(def createFunctionCollectionInput "not-vector")

;; Literal schemas
(def createLiteralStringInput 123)
(def createLiteralNumberInput "not-number")
(def createLiteralBooleanInput "not-bool")
(def createLiteralKeywordInput "not-keyword")
(def createLiteralVectorInput 123)
(def createLiteralMapInput 123)

;; Mixed literals
(def createLiteralMixedMapInputs [123 "not-number" "not-bool"])
(def createLiteralMixedVectorInput 123)
(def createLiteralMixedSetInputs ["not-keyword" "not-int" 789])
(def createLiteralMixedTupleInputs [123 "not-int"])

;; Nested literals
(def createLiteralConfigInputs [123 "not-bool"])
(def createLiteralDbConnectionInputs [123 456])
(def createLiteralJsonLikeInputs [123 "not-vector"])

;; Definite basic
(def createUserRoleInputs ["not-keyword" "not-int"])
(def createApiConfigInputs [123 "not-int"])

;; Definite nested
(def createDockerConfigInputs [123 456 789])
(def createCloudFunctionInputs [123 456 789])
(def createKubernetesDeploymentInputs [123 456 789])

;; Basic constrained
(def createConstrainedUserInputs ["not-int" 123 456])
(def createConstrainedProductPositivePriceInputs [123 "not-num"])

;; Nested constrained
(def createConstrainedVectorPositiveIntsInput "not-vector")
(def createConstrainedStrictIncreasingInput "not-vector")
(def createConstrainedCoordinateInputs ["not-num" "not-num"])
(def createConstrainedUserMinAgeInputs [123 "not-int"])
(def createConstrainedCoordinateContainerInput "not-vector")
(def createConstrainedUserScoresInputs ["not-int" "not-vector"])
(def createConstrainedUserNicknameInputs [123 456])
(def createConstrainedVectorBoundedIntsInput "not-vector")
(def createConstrainedOptionalProfileInputs [123 456])
(def createConstrainedProfileTuplesInputs [123 "not-vector"])

;; Basic schemas
(def createRegexPatternMatchInput 123)
(def createVersionExactValueInput 123)
(def createApiVersionNumberInput 123)
(def createFeatureFlagBooleanInput 123)
(def createStatusEnumInput "not-keyword")
(def createPriorityEnumInput "not-keyword")
(def createColorEnumInput "not-keyword")
(def createMaybeStringInput 123)
(def createMaybeUserMapInputs ["not-int" 456])

;; Conditional schemas
(def createConditionalUserTypeInputs1 ["not-keyword" 123 "not-vector"])
(def createConditionalShapeInputs1 ["not-keyword" "not-num" "not-num"])

;; Collection schemas
(def createSetOfKeywordsInput "not-vector")
(def createVectorOfIntsInput "not-vector")
(def createStringToIntMapInputs ["not-vector" "not-vector"])

;; Basic cond-pre
(def createCondPreIntOrCInput1 "not-keyword")
(def createCondPreIntOrCInput2 123)
(def createCondPreAMapOrCMapInput1 "not-keyword")

;; Nested cond-pre
(def createCondPreIdkInputs ["not-int" "not-keyword"])
(def createCondPreUsernameInputs [123 "not-keyword"])
(def createCondPrePetInputs ["not-keyword" "not-int"])
(def createCondPreMixedInputs ["not-keyword" "not-int"])
(def createCondPreProfileInputs ["not-keyword" "not-int"])

;; Complex cond-pre
(def createCondPreUserSettingsInputs ["not-keyword" "not-keyword"])
(def createCondPreGameStatsInputs ["not-int" "not-int"])
(def createCondPreApiRouteInputs ["not-keyword" "not-map"])
(def createCondPreOrderEntryInputs ["not-keyword" 123])
(def createCondPreTransactionRecordInputs ["not-keyword" "not-num" "invalid"])

;; Custom primitives
(def createPrimitiveStringInput 123)
(def createPrimitiveIntInput "not-int")
(def createPrimitiveBoolInput "not-bool")

;; Nested schemas
(def createProductInputs ["not-int" 123 "not-num"])
(def createEmployeeInputs ["not-int" 123 456])
(def createOrderInputs ["not-int" "not-vector" "not-num"])
(def createAnimalInputs ["not-int" 123 456])
(def createStudentInputs ["not-int" 123 456 789])
(def createCourseInputs ["not-int" 123 "not-int"])

;; Function complex
(def createConfigValidatorInputs ["not-vector" "not-bool"])
(def createUserProfileInputs ["not-int" 123 456 "not-map"])
(def createApiEndpointInputs [123 456 "not-bool"])
(def createGameEntityInputs ["not-int" "not-vector" "not-int"])
(def createWorkflowStepInputs [123 456 789])

;; Medium complex
(def createCompanyInputs [123 "not-int" "not-int"])
(def createPostInputs [123 456 789])
(def createLeaderboardInputs ["not-vector" 123])

;; Ultra complex
(def createGameCharacterInputs [123 "not-int" "not-vector"])
(def createExperimentInputs [123 456 "not-vector"])
(def createIotDeviceInputs [123 "not-num" "not-int"])

;; Parameter types
(def intParamToStringInput "not-int")
(def stringParamToBoolInput 123)
(def boolParamToIntInput "not-bool")

;; Multi-parameter functions
(def multiParamCreateProductInputUser "not-employee")
(def multiParamCreateProductInputOrder "not-order")
(def complexParamCreateGameEntityInputCharacter "not-character")
(def complexParamCreateGameEntityInputDevice "not-device")

;; Collection types
(def createMapValueInput "not-vector")
(def createVectorValueInput "not-int")
(def createSetValueInput "not-map")