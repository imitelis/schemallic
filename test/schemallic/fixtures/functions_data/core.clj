(ns schemallic.fixtures.functions-data.core
  (:require [schemallic.fixtures.functions-data.invalid :as i]
            [schemallic.fixtures.functions-data.valid :as v]
            [schemallic.fixtures.functions.valid :as f]))

(defn ->fixture-row
  [[label function valid-input expected-output invalid-input & extras]]
  {:label           label
   :function        function
   :valid-input     valid-input
   :expected-output expected-output
   :invalid-input   invalid-input
   :extras          (vec extras)})

(def functions-data-sample
  (delay
    (mapv ->fixture-row
          [;; Primitive types
           ["boolToString" f/bool-to-string v/boolToStringInput v/boolToStringOutput i/boolToStringInput]
           ["boolToNumber" f/bool-to-number v/boolToNumberInput v/boolToNumberOutput i/boolToNumberInput]
           ["stringToInteger" f/string-to-integer v/stringToIntegerInput v/stringToIntegerOutput i/stringToIntegerInput]
           ["stringToBool" f/string-to-bool v/stringToBoolInput v/stringToBoolOutput i/stringToBoolInput]
           ["intToString" f/int-to-string v/intToStringInput v/intToStringOutput i/intToStringInput]
           ["intToBool" f/int-to-bool v/intToBoolInput v/intToBoolOutput i/intToBoolInput]
           ["numberToString" f/number-to-string v/numberToStringInput v/numberToStringOutput i/numberToStringInput]
           ["keywordToString" f/keyword-to-string v/keywordToStringInput v/keywordToStringOutput i/keywordToStringInput]
           ["symbolToString" f/symbol-to-string v/symbolToStringInput v/symbolToStringOutput i/symbolToStringInput]
           ["uuidToString" f/uuid-to-string v/uuidToStringInput v/uuidToStringOutput i/uuidToStringInput]
           ["instToString" f/inst-to-string v/instToStringInput v/instToStringOutput i/instToStringInput]

     ;; Basic predicates
           ["numberToPositive" f/number-to-positive v/numberToPositiveInput v/numberToPositiveOutput i/numberToPositiveInput]
           ["stringToNonEmpty" f/string-to-non-empty v/stringToNonEmptyInput v/stringToNonEmptyOutput i/stringToNonEmptyInput]
           ["intToEven" f/int-to-even v/intToEvenInput v/intToEvenOutput i/intToEvenInput]
           ["stringToEmailFormat" f/string-to-email-format v/stringToEmailFormatInput v/stringToEmailFormatOutput i/stringToEmailFormatInput]
           ["ageToAdult" f/age-to-adult v/ageToAdultInput v/ageToAdultOutput i/ageToAdultInput]

     ;; Nested predicates
           ["generatePredUser" f/generate-pred-user v/generatePredUserInputs v/generatePredUserOutput i/generatePredUserInputs]
           ["generatePredUserScores" f/generate-pred-user-scores v/generatePredUserScoresInputs v/generatePredUserScoresOutput i/generatePredUserScoresInputs]
           ["generatePredCoordinate" f/generate-pred-coordinate v/generatePredCoordinateInputs v/generatePredCoordinateOutput i/generatePredCoordinateInputs]
           ["generatePredVectorBoundedInts" f/generate-pred-vector-bounded-ints v/generatePredVectorBoundedIntsInput v/generatePredVectorBoundedIntsOutput i/generatePredVectorBoundedIntsInput]
           ["generatePredProduct" f/generate-pred-product v/generatePredProductInputs v/generatePredProductOutput i/generatePredProductInputs]

      ;; Complex predicates
           ["passwordToStrong" f/password-to-strong v/passwordToStrongInput v/passwordToStrongOutput i/passwordToStrongInput]
           ["predUserProfile" f/create-pred-user-profile v/predUserProfileInput v/predUserProfileOutput i/predUserProfileInput]
           ["predGameCharacter" f/create-pred-game-character v/predGameCharacterInput v/predGameCharacterOutput i/predGameCharacterInput]
           ["predApiEndpoint" f/create-pred-api-endpoint v/predApiEndpointInput v/predApiEndpointOutput i/predApiEndpointInput]
           ["predOrderItem" f/create-pred-order-item v/predOrderItemInput v/predOrderItemOutput i/predOrderItemInput]
           ["predComplexOrder" f/create-pred-complex-order v/predComplexOrderInput v/predComplexOrderOutput i/predComplexOrderInput]

      ;; Basic cond-pre
           ["createCondPreIntOrC" f/create-cond-pre-int-or-c v/createCondPreIntOrCInput v/createCondPreIntOrCOutput i/createCondPreIntOrCInput]
           ["createCondPreAMapOrCMap" f/create-cond-pre-a-map-or-c-map v/createCondPreAMapOrCMapInput v/createCondPreAMapOrCMapOutput i/createCondPreAMapOrCMapInput]

      ;; Nested cond-pre
           ["createCondPreIdk" f/create-cond-pre-idk v/createCondPreIdkInputs v/createCondPreIdkOutput i/createCondPreIdkInputs]
           ["createCondPreUsername" f/create-cond-pre-username v/createCondPreUsernameInputs v/createCondPreUsernameOutput i/createCondPreUsernameInputs]
           ["createCondPrePet" f/create-cond-pre-pet v/createCondPrePetInputs v/createCondPrePetOutput i/createCondPrePetInputs]
           ["createCondPreMixed" f/create-cond-pre-mixed v/createCondPreMixedInputs v/createCondPreMixedOutput i/createCondPreMixedInputs]
           ["createCondPreProfile" f/create-cond-pre-profile v/createCondPreProfileInputs v/createCondPreProfileOutput i/createCondPreProfileInputs]

      ;; Complex cond-pre
           ["createCondPreUserSettings" f/create-cond-pre-user-settings v/createCondPreUserSettingsInputs v/createCondPreUserSettingsOutput i/createCondPreUserSettingsInputs]
           ["createCondPreGameStats" f/create-cond-pre-game-stats v/createCondPreGameStatsInputs v/createCondPreGameStatsOutput i/createCondPreGameStatsInputs]
           ["createCondPreApiRoute" f/create-cond-pre-api-route v/createCondPreApiRouteInputs v/createCondPreApiRouteOutput i/createCondPreApiRouteInputs]
           ["createCondPreOrderEntry" f/create-cond-pre-order-entry v/createCondPreOrderEntryInputs v/createCondPreOrderEntryOutput i/createCondPreOrderEntryInputs]
           ["createCondPreTransactionRecord" f/create-cond-pre-transaction-record v/createCondPreTransactionRecordInputs v/createCondPreTransactionRecordOutput i/createCondPreTransactionRecordInputs]

      ;; Optional-key schemas
           ["optUser" f/create-opt-user v/optUserInput v/optUserOutput i/optUserInput]
           ["optProduct" f/create-opt-product v/optProductInput v/optProductOutput i/optProductInput]
           ["optUserProfile" f/create-opt-user-profile v/optUserProfileInput v/optUserProfileOutput i/optUserProfileInput]
           ["optApiEndpoint" f/create-opt-api-endpoint v/optApiEndpointInput v/optApiEndpointOutput i/optApiEndpointInput]
           ["optGameCharacter" f/create-opt-game-character v/optGameCharacterInput v/optGameCharacterOutput i/optGameCharacterInput]
           ["optOrderItem" f/create-opt-order-item v/optOrderItemInput v/optOrderItemOutput i/optOrderItemInput]
           ["optUserSettings" f/create-opt-user-settings v/optUserSettingsInput v/optUserSettingsOutput i/optUserSettingsInput]
           ["optApiRoute" f/create-opt-api-route v/optApiRouteInput v/optApiRouteOutput i/optApiRouteInput]
           ["optGameCharacterSettings" f/create-opt-game-character-settings v/optGameCharacterSettingsInput v/optGameCharacterSettingsOutput i/optGameCharacterSettingsInput]
           ["optOrderEntry" f/create-opt-order-entry v/optOrderEntryInput v/optOrderEntryOutput i/optOrderEntryInput]

      ;; Literal schemas
           ["createLiteralString" f/create-literal-string v/createLiteralStringInput v/createLiteralStringOutput i/createLiteralStringInput]
           ["createLiteralNumber" f/create-literal-number v/createLiteralNumberInput v/createLiteralNumberOutput i/createLiteralNumberInput]
           ["createLiteralBoolean" f/create-literal-boolean v/createLiteralBooleanInput v/createLiteralBooleanOutput i/createLiteralBooleanInput]
           ["createLiteralKeyword" f/create-literal-keyword v/createLiteralKeywordInput v/createLiteralKeywordOutput i/createLiteralKeywordInput]
           ["createLiteralVector" f/create-literal-vector v/createLiteralVectorInput v/createLiteralVectorOutput i/createLiteralVectorInput]
           ["createLiteralMap" f/create-literal-map v/createLiteralMapInput v/createLiteralMapOutput i/createLiteralMapInput]
           ["literalSymbol" f/create-literal-symbol v/literalSymbolInput v/literalSymbolOutput i/literalSymbolInput]
           ["literalUuid" f/create-literal-uuid v/literalUuidInput v/literalUuidOutput i/literalUuidInput]
           ["literalInstant" f/create-literal-instant v/literalInstantInput v/literalInstantOutput i/literalInstantInput]
           ["literalDate" f/create-literal-date v/literalDateInput v/literalDateOutput i/literalDateInput]
           ["literalDateTime" f/create-literal-date-time v/literalDateTimeInput v/literalDateTimeOutput i/literalDateTimeInput]
           ["literalNil" f/create-literal-nil v/literalNilInput v/literalNilOutput i/literalNilInput]
           ["literalSet" f/create-literal-set v/literalSetInput v/literalSetOutput i/literalSetInput]
           ["literalEmptyVector" f/create-literal-empty-vector v/literalEmptyVectorInput v/literalEmptyVectorOutput i/literalEmptyVectorInput]
           ["literalEmptySet" f/create-literal-empty-set v/literalEmptySetInput v/literalEmptySetOutput i/literalEmptySetInput]
           ["literalEmptyMap" f/create-literal-empty-map v/literalEmptyMapInput v/literalEmptyMapOutput i/literalEmptyMapInput]

      ;; Mixed literals
           ["createLiteralMixedMap" f/create-literal-mixed-map v/createLiteralMixedMapInputs v/createLiteralMixedMapOutput i/createLiteralMixedMapInputs]
           ["createLiteralMixedVector" f/create-literal-mixed-vector v/createLiteralMixedVectorInput v/createLiteralMixedVectorOutput i/createLiteralMixedVectorInput]
           ["createLiteralMixedSet" f/create-literal-mixed-set v/createLiteralMixedSetInputs v/createLiteralMixedSetOutput i/createLiteralMixedSetInputs]
           ["createLiteralMixedTuple" f/create-literal-mixed-tuple v/createLiteralMixedTupleInputs v/createLiteralMixedTupleOutput i/createLiteralMixedTupleInputs]
           ["literalMixedNested" f/create-literal-mixed-nested v/literalMixedNestedInput v/literalMixedNestedOutput i/literalMixedNestedInput]

      ;; Nested literals
           ["createLiteralConfig" f/create-literal-config v/createLiteralConfigInputs v/createLiteralConfigOutput i/createLiteralConfigInputs]
           ["createLiteralDbConnection" f/create-literal-db-connection v/createLiteralDbConnectionInputs v/createLiteralDbConnectionOutput i/createLiteralDbConnectionInputs]
           ["createLiteralJsonLike" f/create-literal-json-like v/createLiteralJsonLikeInputs v/createLiteralJsonLikeOutput i/createLiteralJsonLikeInputs]

     ;; Definite basic
           ["createUserRole" f/create-user-role v/createUserRoleInputs v/createUserRoleOutput i/createUserRoleInputs]
           ["createApiConfig" f/create-api-config v/createApiConfigInputs v/createApiConfigOutput i/createApiConfigInputs]
           ["databaseConnection" f/create-database-connection v/databaseConnectionInput v/databaseConnectionOutput i/databaseConnectionInput]
           ["gameSettings" f/create-game-settings v/gameSettingsInput v/gameSettingsOutput i/gameSettingsInput]
           ["paymentMethod" f/create-payment-method v/paymentMethodInput v/paymentMethodOutput i/paymentMethodInput]

      ;; Definite nested
           ["createDockerConfig" f/create-docker-config v/createDockerConfigInputs v/createDockerConfigOutput i/createDockerConfigInputs]
           ["createCloudFunction" f/create-cloud-function v/createCloudFunctionInputs v/createCloudFunctionOutput i/createCloudFunctionInputs]
           ["createKubernetesDeployment" f/create-kubernetes-deployment v/createKubernetesDeploymentInputs v/createKubernetesDeploymentOutput i/createKubernetesDeploymentInputs]

      ;; Function predicates
           ["createCustomFunctionPredicate" f/create-custom-function-predicate v/createCustomFunctionPredicateInput v/createCustomFunctionPredicateOutput i/createCustomFunctionPredicateInput]
           ["createFunctionNumber" f/create-function-number v/createFunctionNumberInput v/createFunctionNumberOutput i/createFunctionNumberInput]
           ["createFunctionCollection" f/create-function-collection v/createFunctionCollectionInput v/createFunctionCollectionOutput i/createFunctionCollectionInput]

      ;; Basic constrained
           ["createConstrainedUser" f/create-constrained-user v/createConstrainedUserInputs v/createConstrainedUserOutput i/createConstrainedUserInputs]
           ["createConstrainedProductPositivePrice" f/create-constrained-product-positive-price v/createConstrainedProductPositivePriceInputs v/createConstrainedProductPositivePriceOutput i/createConstrainedProductPositivePriceInputs]
           ["longString" f/create-long-string v/longStringInput v/longStringOutput i/longStringInput]
           ["constrainedMaybeString" f/create-constrained-maybe-string v/constrainedMaybeStringInput v/constrainedMaybeStringOutput i/constrainedMaybeStringInput]

      ;; Nested constrained
           ["createConstrainedVectorPositiveInts" f/create-constrained-vector-positive-ints v/createConstrainedVectorPositiveIntsInput v/createConstrainedVectorPositiveIntsOutput i/createConstrainedVectorPositiveIntsInput]
           ["createConstrainedStrictIncreasing" f/create-constrained-strict-increasing v/createConstrainedStrictIncreasingInput v/createConstrainedStrictIncreasingOutput i/createConstrainedStrictIncreasingInput]
           ["createConstrainedCoordinate" f/create-constrained-coordinate v/createConstrainedCoordinateInputs v/createConstrainedCoordinateOutput i/createConstrainedCoordinateInputs]
           ["createConstrainedUserMinAge" f/create-constrained-user-min-age v/createConstrainedUserMinAgeInputs v/createConstrainedUserMinAgeOutput i/createConstrainedUserMinAgeInputs]
           ["createConstrainedCoordinateContainer" f/create-constrained-coordinate-container v/createConstrainedCoordinateContainerInput v/createConstrainedCoordinateContainerOutput i/createConstrainedCoordinateContainerInput]
           ["createConstrainedUserScores" f/create-constrained-user-scores v/createConstrainedUserScoresInputs v/createConstrainedUserScoresOutput i/createConstrainedUserScoresInputs]
           ["createConstrainedUserNickname" f/create-constrained-user-nickname v/createConstrainedUserNicknameInputs v/createConstrainedUserNicknameOutput i/createConstrainedUserNicknameInputs]
           ["createConstrainedVectorBoundedInts" f/create-constrained-vector-bounded-ints v/createConstrainedVectorBoundedIntsInput v/createConstrainedVectorBoundedIntsOutput i/createConstrainedVectorBoundedIntsInput]
           ["createConstrainedOptionalProfile" f/create-constrained-optional-profile v/createConstrainedOptionalProfileInputs v/createConstrainedOptionalProfileOutput i/createConstrainedOptionalProfileInputs]
           ["createConstrainedProfileTuples" f/create-constrained-profile-tuples v/createConstrainedProfileTuplesInputs v/createConstrainedProfileTuplesOutput i/createConstrainedProfileTuplesInputs]

     ;; Basic schemas
           ["createRegexPatternMatch" f/create-regex-pattern-match v/createRegexPatternMatchInput v/createRegexPatternMatchOutput i/createRegexPatternMatchInput]
           ["createVersionExactValue" f/create-version-exact-value v/createVersionExactValueInput v/createVersionExactValueOutput i/createVersionExactValueInput]
           ["createApiVersionNumber" f/create-api-version-number v/createApiVersionNumberInput v/createApiVersionNumberOutput i/createApiVersionNumberInput]
           ["createFeatureFlagBoolean" f/create-feature-flag-boolean v/createFeatureFlagBooleanInput v/createFeatureFlagBooleanOutput i/createFeatureFlagBooleanInput]
           ["createStatusEnum" f/create-status-enum v/createStatusEnumInput v/createStatusEnumOutput i/createStatusEnumInput]
           ["createPriorityEnum" f/create-priority-enum v/createPriorityEnumInput v/createPriorityEnumOutput i/createPriorityEnumInput]
           ["createColorEnum" f/create-color-enum v/createColorEnumInput v/createColorEnumOutput i/createColorEnumInput]
           ["createMaybeString" f/create-maybe-string v/createMaybeStringInput v/createMaybeStringOutput i/createMaybeStringInput]
           ["createMaybeUserMap" f/create-maybe-user-map v/createMaybeUserMapInputs v/createMaybeUserMapOutput i/createMaybeUserMapInputs]

     ;; Conditional schemas
           ["createConditionalUserType" f/create-conditional-user-type v/createConditionalUserTypeInputs v/createConditionalUserTypeOutput i/createConditionalUserTypeInputs]
           ["createConditionalShape" f/create-conditional-shape v/createConditionalShapeInputs v/createConditionalShapeOutput i/createConditionalShapeInputs]

     ;; Collection schemas
           ["createSetOfKeywords" f/create-set-of-keywords v/createSetOfKeywordsInput v/createSetOfKeywordsOutput i/createSetOfKeywordsInput]
           ["createVectorOfInts" f/create-vector-of-ints v/createVectorOfIntsInput v/createVectorOfIntsOutput i/createVectorOfIntsInput]
           ["createStringToIntMap" f/create-string-to-int-map v/createStringToIntMapInputs v/createStringToIntMapOutput i/createStringToIntMapInputs]

            ;; Named nested schemas
           ["createEmployee" f/create-employee v/createEmployeeInputs v/createEmployeeOutput i/createEmployeeInputs]
           ["createOrder" f/create-order v/createOrderInputs v/createOrderOutput i/createOrderInputs]
           ["createAnimal" f/create-animal v/createAnimalInputs v/createAnimalOutput i/createAnimalInputs]
           ["createStudent" f/create-student v/createStudentInputs v/createStudentOutput i/createStudentInputs]
           ["createCourse" f/create-course v/createCourseInputs v/createCourseOutput i/createCourseInputs]
           ["personAge" f/create-person-age v/personAgeInput v/personAgeOutput i/personAgeInput]
           ["orderItem" f/create-order-item v/orderItemInput v/orderItemOutput i/orderItemInput]
           ["project" f/create-project v/projectInput v/projectOutput i/projectInput]
           ["grade" f/create-grade v/gradeInput v/gradeOutput i/gradeInput]

      ;; Function complex
           ["createConfigValidator" f/create-config-validator v/createConfigValidatorInputs v/createConfigValidatorOutput i/createConfigValidatorInputs]
           ["createUserProfile" f/create-user-profile v/createUserProfileInputs v/createUserProfileOutput i/createUserProfileInputs]
           ["createApiEndpoint" f/create-api-endpoint v/createApiEndpointInputs v/createApiEndpointOutput i/createApiEndpointInputs]
           ["createGameEntity" f/create-game-entity v/createGameEntityInputs v/createGameEntityOutput i/createGameEntityInputs]
           ["createWorkflowStep" f/create-workflow-step v/createWorkflowStepInputs v/createWorkflowStepOutput i/createWorkflowStepInputs]

      ;; Medium complex
           ["createProduct" f/create-product v/createProductInputs v/createProductOutput i/createProductInputs]
           ["createPost" f/create-post v/createPostInputs v/createPostOutput i/createPostInputs]
           ["createLeaderboard" f/create-leaderboard v/createLeaderboardInputs v/createLeaderboardOutput i/createLeaderboardInputs]
           ["createIotDevice" f/create-iot-device v/createIotDeviceInputs v/createIotDeviceOutput i/createIotDeviceInputs]
           ["apiConfigComplex" f/create-api-config-complex v/apiConfigComplexInput v/apiConfigComplexOutput i/apiConfigComplexInput]

      ;; Ultra complex
           ["createGameCharacter" f/create-game-character v/createGameCharacterInputs v/createGameCharacterOutput i/createGameCharacterInputs]
           ["createExperiment" f/create-experiment v/createExperimentInputs v/createExperimentOutput i/createExperimentInputs]
           ["createCompany" f/create-company v/createCompanyInputs v/createCompanyOutput i/createCompanyInputs]

     ;; Parameter types
           ["intParamToString" f/int-param-to-string v/intParamToStringInput v/intParamToStringOutput i/intParamToStringInput]
           ["stringParamToBool" f/string-param-to-bool v/stringParamToBoolInput v/stringParamToBoolOutput i/stringParamToBoolInput]
           ["boolParamToInt" f/bool-param-to-int v/boolParamToIntInput v/boolParamToIntOutput i/boolParamToIntInput]

     ;; Multi-parameter functions
           ["multiParamCreateProduct" f/multi-param-create-product v/multiParamCreateProductInput v/multiParamCreateProductOutput i/multiParamCreateProductInput i/multiParamCreateProductOutput]
           ["complexParamCreateGameEntity" f/complex-param-create-game-entity v/complexParamCreateGameEntityInput v/complexParamCreateGameEntityOutput i/complexParamCreateGameEntityInput i/complexParamCreateGameEntityOutput]

     ;; Collection types 
           ["createMapValue" f/create-map-value v/createMapValueInput v/createMapValueOutput i/createMapValueInput]
           ["createVectorValue" f/create-vector-value v/createVectorValueInput v/createVectorValueOutput i/createVectorValueInput]
           ["createSetValue" f/create-set-value v/createSetValueInput v/createSetValueOutput i/createSetValueInput]

      ;; Custom primitives
           ["createPrimitiveString" f/create-primitive-string v/createPrimitiveStringInput v/createPrimitiveStringOutput i/createPrimitiveStringInput]
           ["createPrimitiveInt" f/create-primitive-int v/createPrimitiveIntInput v/createPrimitiveIntOutput i/createPrimitiveIntInput]
           ["createPrimitiveBool" f/create-primitive-bool v/createPrimitiveBoolInput v/createPrimitiveBoolOutput i/createPrimitiveBoolInput]

      ;; Multi-arity simple
           ["multiPrintGreet1" f/multi-print-greet v/multiPrintGreetInput1 v/multiPrintGreetOutput1 i/multiPrintGreetInput1 i/multiPrintGreetInput2]
           ["multiPrintGreet2" f/multi-print-greet v/multiPrintGreetInput2 v/multiPrintGreetOutput2 i/multiPrintGreetInput1 i/multiPrintGreetInput2]
           ["multiPrintBool1" f/multi-print-bool v/multiPrintBoolInput1 v/multiPrintBoolOutput1 i/multiPrintBoolInput1]
           ["multiPrintBool2" f/multi-print-bool v/multiPrintBoolInput2 v/multiPrintBoolOutput2 i/multiPrintBoolInput2]
           ["multiPrintBool3" f/multi-print-bool v/multiPrintBoolInput3 v/multiPrintBoolOutput3 i/multiPrintBoolInput3]
           ["multiPrintBool4" f/multi-print-bool v/multiPrintBoolInput4 v/multiPrintBoolOutput4 i/multiPrintBoolInput4]
           ["multiInBetween1" f/multi-in-between v/multiInBetweenInput1 v/multiInBetweenOutput1 i/multiInBetweenInput1]
           ["multiInBetween2" f/multi-in-between v/multiInBetweenInput2 v/multiInBetweenOutput2 i/multiInBetweenInput2]
           ["multiInBetween3" f/multi-in-between v/multiInBetweenInput3 v/multiInBetweenOutput3 i/multiInBetweenInput3]
           ["multiInBetween4" f/multi-in-between v/multiInBetweenInput4 v/multiInBetweenOutput4 i/multiInBetweenInput4]
           ["multiLogMessage1" f/multi-log-message v/multiLogMessageInput1 v/multiLogMessageOutput1 i/multiLogMessageInput1 i/multiLogMessageInput2]
           ["multiLogMessage2" f/multi-log-message v/multiLogMessageInput2 v/multiLogMessageOutput2 i/multiLogMessageInput1 i/multiLogMessageInput2]
           ["multiLogMessage3" f/multi-log-message v/multiLogMessageInput3 v/multiLogMessageOutput3 i/multiLogMessageInput3]
           ["multiLogMessage4" f/multi-log-message v/multiLogMessageInput4 v/multiLogMessageOutput4 i/multiLogMessageInput4]
           ["multiDurationInSeconds1" f/multi-duration-in-seconds v/multiDurationInSecondsInput1 v/multiDurationInSecondsOutput1 i/multiDurationInSecondsInput1]
           ["multiDurationInSeconds2" f/multi-duration-in-seconds v/multiDurationInSecondsInput2 v/multiDurationInSecondsOutput2 i/multiDurationInSecondsInput2]
           ["multiDurationInSeconds3" f/multi-duration-in-seconds v/multiDurationInSecondsInput3 v/multiDurationInSecondsOutput3 i/multiDurationInSecondsInput3]
           ["multiDurationInSeconds4" f/multi-duration-in-seconds v/multiDurationInSecondsInput4 v/multiDurationInSecondsOutput4 i/multiDurationInSecondsInput4]

     ;; Multi-arity nested
           ["multiValidateConforms1" f/multi-validate-conforms v/multiValidateConformsInput1 v/multiValidateConformsOutput1 i/multiValidateConformsInput1]
           ["multiValidateConforms2" f/multi-validate-conforms v/multiValidateConformsInput2 v/multiValidateConformsOutput2 i/multiValidateConformsInput2]
           ["multiPrepareCourse1" f/multi-prepare-course v/multiPrepareCourseInput1 v/multiPrepareCourseOutput1 i/multiPrepareCourseInput1]
           ["multiPrepareCourse2" f/multi-prepare-course v/multiPrepareCourseInput2 v/multiPrepareCourseOutput2 i/multiPrepareCourseInput2]
           ["multiPrepareCourse3" f/multi-prepare-course v/multiPrepareCourseInput3 v/multiPrepareCourseOutput3 i/multiPrepareCourseInput3]
           ["multiPrepareCourse4" f/multi-prepare-course v/multiPrepareCourseInput4 v/multiPrepareCourseOutput4 i/multiPrepareCourseInput4]
           ["multiHandleAnimal1" f/multi-handle-animal v/multiHandleAnimalInput1 v/multiHandleAnimalOutput1 i/multiHandleAnimalInput1]
           ["multiHandleAnimal2" f/multi-handle-animal v/multiHandleAnimalInput2 v/multiHandleAnimalOutput2 i/multiHandleAnimalInput2]
           ["multiHandleAnimal3" f/multi-handle-animal v/multiHandleAnimalInput3 v/multiHandleAnimalOutput3 i/multiHandleAnimalInput3]
           ["multiHandleAnimal4" f/multi-handle-animal v/multiHandleAnimalInput4 v/multiHandleAnimalOutput4 i/multiHandleAnimalInput4]

     ;; Docstring simple
           ["docAdd1" f/doc-add v/docAddInput1 v/docAddOutput1 i/docAddInput1]
           ["docAdd2" f/doc-add v/docAddInput2 v/docAddOutput2 i/docAddInput2]
           ["docGreet1" f/doc-greet v/docGreetInput1 v/docGreetOutput1 i/docGreetInput1]
           ["docGreet2" f/doc-greet v/docGreetInput2 v/docGreetOutput2 i/docGreetInput2]
           ["docFormatName1" f/doc-format-name v/docFormatNameInput1 v/docFormatNameOutput1 i/docFormatNameInput1]
           ["docFormatName2" f/doc-format-name v/docFormatNameInput2 v/docFormatNameOutput2 i/docFormatNameInput2]
           ["docCalculateTotal1" f/doc-calculate-total v/docCalculateTotalInput1 v/docCalculateTotalOutput1 i/docCalculateTotalInput1]
           ["docCalculateTotal2" f/doc-calculate-total v/docCalculateTotalInput2 v/docCalculateTotalOutput2 i/docCalculateTotalInput2]

     ;; Docstring nested
           ["docCreateAnimal1" f/doc-create-animal v/docCreateAnimalInput1 v/docCreateAnimalOutput1 i/docCreateAnimalInput1]
           ["docCreateAnimal2" f/doc-create-animal v/docCreateAnimalInput2 v/docCreateAnimalOutput2 i/docCreateAnimalInput2]
           ["docCreatePredUserProfile1" f/doc-create-pred-user-profile v/docCreatePredUserProfileInput1 v/docCreatePredUserProfileOutput1 i/docCreatePredUserProfileInput1]
           ["docCreatePredUserProfile2" f/doc-create-pred-user-profile v/docCreatePredUserProfileInput2 v/docCreatePredUserProfileOutput2 i/docCreatePredUserProfileInput2]

     ;; Metadata simple
           ["metaAdd1" f/meta-add v/metaAddInput1 v/metaAddOutput1 i/metaAddInput1]
           ["metaAdd2" f/meta-add v/metaAddInput2 v/metaAddOutput2 i/metaAddInput2]
           ["metaGreet1" f/meta-greet v/metaGreetInput1 v/metaGreetOutput1 i/metaGreetInput1]
           ["metaGreet2" f/meta-greet v/metaGreetInput2 v/metaGreetOutput2 i/metaGreetInput2]
           ["metaFormatName1" f/meta-format-name v/metaFormatNameInput1 v/metaFormatNameOutput1 i/metaFormatNameInput1]
           ["metaFormatName2" f/meta-format-name v/metaFormatNameInput2 v/metaFormatNameOutput2 i/metaFormatNameInput2]
           ["metaCalculateTotal1" f/meta-calculate-total v/metaCalculateTotalInput1 v/metaCalculateTotalOutput1 i/metaCalculateTotalInput1]
           ["metaCalculateTotal2" f/meta-calculate-total v/metaCalculateTotalInput2 v/metaCalculateTotalOutput2 i/metaCalculateTotalInput2]

     ;; Metadata nested
           ["metaCreateAnimal1" f/meta-create-animal v/metaCreateAnimalInput1 v/metaCreateAnimalOutput1 i/metaCreateAnimalInput1]
           ["metaCreateAnimal2" f/meta-create-animal v/metaCreateAnimalInput2 v/metaCreateAnimalOutput2 i/metaCreateAnimalInput2]
           ["metaCreatePredUserProfile1" f/meta-create-pred-user-profile v/metaCreatePredUserProfileInput1 v/metaCreatePredUserProfileOutput1 i/metaCreatePredUserProfileInput1]
           ["metaCreatePredUserProfile2" f/meta-create-pred-user-profile v/metaCreatePredUserProfileInput2 v/metaCreatePredUserProfileOutput2 i/metaCreatePredUserProfileInput2]

     ;; Doc+meta simple
           ["docMetaAdd1" f/doc-meta-add v/docMetaAddInput1 v/docMetaAddOutput1 i/docMetaAddInput1]
           ["docMetaAdd2" f/doc-meta-add v/docMetaAddInput2 v/docMetaAddOutput2 i/docMetaAddInput2]
           ["docMetaGreet1" f/doc-meta-greet v/docMetaGreetInput1 v/docMetaGreetOutput1 i/docMetaGreetInput1]
           ["docMetaGreet2" f/doc-meta-greet v/docMetaGreetInput2 v/docMetaGreetOutput2 i/docMetaGreetInput2]
           ["docMetaFormatName1" f/doc-meta-format-name v/docMetaFormatNameInput1 v/docMetaFormatNameOutput1 i/docMetaFormatNameInput1]
           ["docMetaFormatName2" f/doc-meta-format-name v/docMetaFormatNameInput2 v/docMetaFormatNameOutput2 i/docMetaFormatNameInput2]
           ["docMetaCalculateTotal1" f/doc-meta-calculate-total v/docMetaCalculateTotalInput1 v/docMetaCalculateTotalOutput1 i/docMetaCalculateTotalInput1]
           ["docMetaCalculateTotal2" f/doc-meta-calculate-total v/docMetaCalculateTotalInput2 v/docMetaCalculateTotalOutput2 i/docMetaCalculateTotalInput2]

     ;; Doc+meta nested
           ["docMetaCreateAnimal1" f/doc-meta-create-animal v/docMetaCreateAnimalInput1 v/docMetaCreateAnimalOutput1 i/docMetaCreateAnimalInput1]
           ["docMetaCreateAnimal2" f/doc-meta-create-animal v/docMetaCreateAnimalInput2 v/docMetaCreateAnimalOutput2 i/docMetaCreateAnimalInput2]
           ["docMetaCreatePredUserProfile1" f/doc-meta-create-pred-user-profile v/docMetaCreatePredUserProfileInput1 v/docMetaCreatePredUserProfileOutput1 i/docMetaCreatePredUserProfileInput1]
           ["docMetaCreatePredUserProfile2" f/doc-meta-create-pred-user-profile v/docMetaCreatePredUserProfileInput2 v/docMetaCreatePredUserProfileOutput2 i/docMetaCreatePredUserProfileInput2]

                 ;; Destruct: map
           ["destructMapKeys" f/destruct-map-keys v/destructMapKeysInput v/destructMapKeysOutput i/destructMapKeysInput]
           ["destructMapMixedWithSimple" f/destruct-map-mixed-with-simple v/destructMapMixedWithSimpleInput v/destructMapMixedWithSimpleOutput i/destructMapMixedWithSimpleInput]
           ["destructMapJustAs" f/destruct-map-just-as v/destructMapJustAsInput v/destructMapJustAsOutput i/destructMapJustAsInput]

                 ;; Destruct: vector
           ["destructVectorSum" f/destruct-vector-sum v/destructVectorSumInput v/destructVectorSumOutput i/destructVectorSumInput]
           ["destructVectorMixedWithSimple" f/destruct-vector-mixed-with-simple v/destructVectorMixedWithSimpleInput v/destructVectorMixedWithSimpleOutput i/destructVectorMixedWithSimpleInput]
           ["destructVectorWithMap" f/destruct-vector-with-map v/destructVectorWithMapInput v/destructVectorWithMapOutput i/destructVectorWithMapInput]

                 ;; Destruct: multi-arity
           ["destructMultiArity1" f/destruct-multi-arity v/destructMultiArityInput1 v/destructMultiArityOutput1 i/destructMultiArityInput1]
           ["destructMultiArity2" f/destruct-multi-arity v/destructMultiArityInput2 v/destructMultiArityOutput2 i/destructMultiArityInput2]
           ["destructMultiArityThree1" f/destruct-multi-arity-three v/destructMultiArityThreeInput1 v/destructMultiArityThreeOutput1 i/destructMultiArityThreeInput1]
           ["destructMultiArityThree2" f/destruct-multi-arity-three v/destructMultiArityThreeInput2 v/destructMultiArityThreeOutput2 i/destructMultiArityThreeInput2]
           ["destructMultiArityThree3" f/destruct-multi-arity-three v/destructMultiArityThreeInput3 v/destructMultiArityThreeOutput3 i/destructMultiArityThreeInput3]
           ["destructMultiArityMixed1" f/destruct-multi-arity-mixed v/destructMultiArityMixedInput1 v/destructMultiArityMixedOutput1 i/destructMultiArityMixedInput1]
           ["destructMultiArityMixed2" f/destruct-multi-arity-mixed v/destructMultiArityMixedInput2 v/destructMultiArityMixedOutput2 i/destructMultiArityMixedInput2]

                 ;; Destruct: plain args
           ["destructNoDestrSimple" f/destruct-no-destr-simple v/destructNoDestrSimpleInput v/destructNoDestrSimpleOutput i/destructNoDestrSimpleInput]
           ["destructNoDestrThree" f/destruct-no-destr-three v/destructNoDestrThreeInput v/destructNoDestrThreeOutput i/destructNoDestrThreeInput]
           ["destructNoDestrReturn" f/destruct-no-destr-return v/destructNoDestrReturnInput v/destructNoDestrReturnOutput i/destructNoDestrReturnInput]

                 ;; Destruct: rest args
           ["destructRestMap" f/destruct-rest-map v/destructRestMapInput v/destructRestMapOutput i/destructRestMapInput]
           ["destructRestVector" f/destruct-rest-vector v/destructRestVectorInput v/destructRestVectorOutput i/destructRestVectorInput]
           ["destructRestMixed" f/destruct-rest-mixed v/destructRestMixedInput v/destructRestMixedOutput i/destructRestMixedInput]

                 ;; Destruct: nested
           ["destructNestedMap" f/destruct-nested-map v/destructNestedMapInput v/destructNestedMapOutput i/destructNestedMapInput]
           ["destructNestedVector" f/destruct-nested-vector v/destructNestedVectorInput v/destructNestedVectorOutput i/destructNestedVectorInput]
           ["destructNestedMixed" f/destruct-nested-mixed v/destructNestedMixedInput v/destructNestedMixedOutput i/destructNestedMixedInput]
           ["destructNestedDeepMap" f/destruct-nested-deep-map v/destructNestedDeepMapInput v/destructNestedDeepMapOutput i/destructNestedDeepMapInput]
           ["destructNestedDeepVector" f/destruct-nested-deep-vector v/destructNestedDeepVectorInput v/destructNestedDeepVectorOutput i/destructNestedDeepVectorInput]
           ["destructNestedDeepMixed" f/destruct-nested-deep-mixed v/destructNestedDeepMixedInput v/destructNestedDeepMixedOutput i/destructNestedDeepMixedInput]

                 ;; Destruct: :or
           ["destructOrBasic" f/destruct-or-basic v/destructOrBasicInput v/destructOrBasicOutput i/destructOrBasicInput]
           ["destructOrNested" f/destruct-or-nested v/destructOrNestedInput v/destructOrNestedOutput i/destructOrNestedInput]
           ["destructOrRest" f/destruct-or-rest v/destructOrRestInput v/destructOrRestOutput i/destructOrRestInput]

                 ;; Destruct: :syms
           ["destructSyms" f/destruct-syms v/destructSymsInput v/destructSymsOutput i/destructSymsInput]
           ["destructSymsOr" f/destruct-syms-or v/destructSymsOrInput v/destructSymsOrOutput i/destructSymsOrInput]
           ["destructSymsMixed" f/destruct-syms-mixed v/destructSymsMixedInput v/destructSymsMixedOutput i/destructSymsMixedInput]])))
