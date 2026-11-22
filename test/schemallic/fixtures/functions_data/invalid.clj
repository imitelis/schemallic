(ns schemallic.fixtures.functions-data.invalid)

;; Primitive types
(def boolToStringInput "not-bool")
(def boolToNumberInput "not-bool")
(def stringToIntegerInput 123)
(def stringToBoolInput 456)
(def intToStringInput "not-int")
(def intToBoolInput "not-int")
(def numberToStringInput true)
(def keywordToStringInput 123)
(def symbolToStringInput :not-symbol)
(def uuidToStringInput "not-uuid")
(def instToStringInput "not-inst")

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
(def createConditionalUserTypeInputs ["not-keyword" 123 "not-vector"])
(def createConditionalShapeInputs ["not-keyword" "not-num" "not-num"])

;; Collection schemas
(def createSetOfKeywordsInput "not-vector")
(def createVectorOfIntsInput "not-vector")
(def createStringToIntMapInputs ["not-vector" "not-vector"])

;; Basic cond-pre
(def createCondPreIntOrCInput "not-keyword")
(def createCondPreAMapOrCMapInput "not-keyword")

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
(def multiParamCreateProductInput "not-employee")
(def multiParamCreateProductOutput "not-order")
(def complexParamCreateGameEntityInput "not-character")
(def complexParamCreateGameEntityOutput "not-device")

;; Collection types
(def createMapValueInput "not-vector")
(def createVectorValueInput "not-int")
(def createSetValueInput "not-map")

;; Multi-arity simple
(def multiPrintGreetInput1 [false])
(def multiPrintGreetInput2 ["Alice" true])

(def multiPrintBoolInput1 ["not-a-boolean"])
(def multiPrintBoolInput2 [123])
(def multiPrintBoolInput3 [true 123])
(def multiPrintBoolInput4 [nil "prefix"])

(def multiInBetweenInput1 ["not-a-number" 1 10])
(def multiInBetweenInput2 [5 "not-a-number" 10])
(def multiInBetweenInput3 [5 1 "not-a-number"])
(def multiInBetweenInput4 ["not-a-number" 10])

(def multiLogMessageInput1 [42])
(def multiLogMessageInput2 ["INFO" 123])
(def multiLogMessageInput3 ["ERROR" "Message" "not-a-map"])
(def multiLogMessageInput4 ["DEBUG" "Message" {:id 1} "not-a-keyword"])

(def multiDurationInSecondsInput1 ["not-a-number"])
(def multiDurationInSecondsInput2 [1 "not-a-number"])
(def multiDurationInSecondsInput3 [1 2 "not-a-number"])
(def multiDurationInSecondsInput4 [1 2 3 4])

;; Multi-arity nested
(def multiValidateConformsInput1 ["not-int"])
(def multiValidateConformsInput2 [123 5])

(def multiPrepareCourseInput1
  [{:code "CS101"
    :title "Intro to CS"
    :credits "4"
    :instructor "Alice"}])
(def multiPrepareCourseInput2
  [{:code "CS101"
    :title "Intro to CS"
    :credits 4
    :instructor nil}
   42])
(def multiPrepareCourseInput3
  [{:code "CS101"
    :title "Intro to CS"
    :credits 4
    :instructor "Alice"}
   "Bob"
   "5"])
(def multiPrepareCourseInput4
  [{:code "CS101"
    :title "Intro to CS"
    :credits 4
    :instructor "Alice"}
   "Bob"
   5
   7])

(def multiHandleAnimalInput1 [{:type :lion :name "Simba"}])
(def multiHandleAnimalInput2 [{:type :dog}])
(def multiHandleAnimalInput3 [{:type :cat :name "Milo"} :walk 10 :extra])
(def multiHandleAnimalInput4 [{:type :fish :name "Glob" :age 1 :owner {:name "Darwin" :phone "321"}} :dance 20])

;; Docstring simple
(def docAddInput1 ["2" 3])
(def docAddInput2 [1 2 3])

(def docGreetInput1 [42])
(def docGreetInput2 ["John" 99])

(def docFormatNameInput1 [nil])
(def docFormatNameInput2 ["Lara" 10 "Croft"])

(def docCalculateTotalInput1 ["100"])
(def docCalculateTotalInput2 [100 "0.2" 10])

;; Docstring nested
(def docCreateAnimalInput1 [:fish "Nemo"])
(def docCreateAnimalInput2 [:dog "Max" "old"])

(def docCreatePredUserProfileInput1 ["25" "a@test.com"])
(def docCreatePredUserProfileInput2 [30 "b@test.com" ["high" "low"]])

;; Metadata simple
(def metaAddInput1 ["2" 3])
(def metaAddInput2 [1 2 3])

(def metaGreetInput1 [42])
(def metaGreetInput2 ["John" 99])

(def metaFormatNameInput1 [nil])
(def metaFormatNameInput2 ["Lara" 10 "Croft"])

(def metaCalculateTotalInput1 ["100"])
(def metaCalculateTotalInput2 [100 "0.2" 10])

;; Metadata nested
(def metaCreateAnimalInput1 [:fish "Nemo"])
(def metaCreateAnimalInput2 [:dog "Max" "old"])

(def metaCreatePredUserProfileInput1 ["25" "a@test.com"])
(def metaCreatePredUserProfileInput2 [30 "b@test.com" ["high" "low"]])

;; Doc+meta simple
(def docMetaAddInput1 ["2" 3])
(def docMetaAddInput2 [1 2 3])

(def docMetaGreetInput1 [42])
(def docMetaGreetInput2 ["John" 99])

(def docMetaFormatNameInput1 [nil])
(def docMetaFormatNameInput2 ["Lara" 10 "Croft"])

(def docMetaCalculateTotalInput1 ["100"])
(def docMetaCalculateTotalInput2 [100 "0.2" 10])

;; Doc+meta nested
(def docMetaCreateAnimalInput1 [:fish "Nemo"])
(def docMetaCreateAnimalInput2 [:dog "Max" "old"])

(def docMetaCreatePredUserProfileInput1 ["25" "a@test.com"])
(def docMetaCreatePredUserProfileInput2 [30 "b@test.com" ["high" "low"]])
;; Destruct: map
(def destructMapKeysInput {:id "no" :name 1 :age "no"})
(def destructMapMixedWithSimpleInput ["no" "User"])
(def destructMapJustAsInput "no")

;; Destruct: vector
(def destructVectorSumInput [["a" "b" "c"]])
(def destructVectorMixedWithSimpleInput [[1 "x"] "Point"])
(def destructVectorWithMapInput [[1 2] {:label 1 :color "red"}])

;; Destruct: multi-arity
(def destructMultiArityInput1 "no")
(def destructMultiArityInput2 [{:id 1 :name "Alice" :age 30} 123])
(def destructMultiArityThreeInput1 ["no"])
(def destructMultiArityThreeInput2 [1 "x"])
(def destructMultiArityThreeInput3 [1 2 "x"])
(def destructMultiArityMixedInput1 {:a "1" :b 2})
(def destructMultiArityMixedInput2 [1 "x"])

;; Destruct: plain args
(def destructNoDestrSimpleInput [1 "x"])
(def destructNoDestrThreeInput ["a" 2 "c"])
(def destructNoDestrReturnInput "x")

;; Destruct: rest args
(def destructRestMapInput [123 :age 30 :city "NY"])
(def destructRestVectorInput [1 "x" 3 4])
(def destructRestMixedInput [123 {:label "A"} :color "red" :size 10])

;; Destruct: nested
(def destructNestedMapInput {:name 123 :address {:street "S" :city "C"}})
(def destructNestedVectorInput [[1 ["x" 3]]])
(def destructNestedMixedInput {:name 123 :coords [1 2]})
(def destructNestedDeepMapInput {:a 1 :outer {:b "2" :inner {:c "3"}}})
(def destructNestedDeepVectorInput [[[1 "x"] 3]])
(def destructNestedDeepMixedInput {:user 1 :addresses [{:street "A" :city "B"}]})

;; Destruct: :or
(def destructOrBasicInput {:name 1 :greeting "Hi"})
(def destructOrNestedInput {:name "Tom" :address {:street "S" :city 1 :zip "12345"}})
(def destructOrRestInput [123 :greeting "Yo" :prefix "Dr."])

;; Destruct: :syms
(def destructSymsInput {'name 1 'age 20})
(def destructSymsOrInput {'name 1 'role "admin"})
(def destructSymsMixedInput [{'name "A" 'age 20} 123])

(def predUserProfileInput 123)
(def predGameCharacterInput 123)
(def predApiEndpointInput 123)
(def predOrderItemInput 123)
(def predComplexOrderInput 123)

(def optUserInput 123)
(def optProductInput 123)
(def optUserProfileInput 123)
(def optApiEndpointInput 123)
(def optGameCharacterInput 123)
(def optOrderItemInput 123)
(def optUserSettingsInput 123)
(def optApiRouteInput 123)
(def optGameCharacterSettingsInput 123)
(def optOrderEntryInput 123)

(def literalSymbolInput :not-symbol)
(def literalUuidInput "not-uuid")
(def literalInstantInput "not-inst")
(def literalDateInput "not-date")
(def literalDateTimeInput "not-date-time")
(def literalNilInput "not-nil")
(def literalSetInput :not-set)
(def literalEmptyVectorInput "not-empty-vector")
(def literalEmptySetInput "not-empty-set")
(def literalEmptyMapInput "not-empty-map")
(def literalMixedNestedInput "not-map")

(def databaseConnectionInput 123)
(def gameSettingsInput 123)
(def paymentMethodInput 123)

(def longStringInput "short")
(def constrainedMaybeStringInput 42)

(def personAgeInput :invalid)
(def orderItemInput "not-tuple")
(def projectInput 123)
(def gradeInput :invalid)

(def apiConfigComplexInput 123)
