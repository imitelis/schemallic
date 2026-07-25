(ns schemallic.fixtures.functions.core
  (:require
   [schemallic.fixtures.functions.invalid :as i]
   [schemallic.fixtures.functions.valid :as v]))

(def functions-sample
  (delay
    [;; Primitive types
     ["BoolToString" v/bool-to-string i/bool-to-string]
     ["BoolToNumber" v/bool-to-number i/bool-to-number]
     ["StringToInteger" v/string-to-integer i/string-to-integer]
     ["StringToBool" v/string-to-bool i/string-to-bool]
     ["IntToString" v/int-to-string i/int-to-string]
     ["IntToBool" v/int-to-bool i/int-to-bool]
     ["NumberToString" v/number-to-string i/number-to-string]
     ["KeywordToString" v/keyword-to-string i/keyword-to-string]
     ["SymbolToString" v/symbol-to-string i/symbol-to-string]
     ["UuidToString" v/uuid-to-string i/uuid-to-string]

     ;; Basic predicates
     ["NumberToPositive" v/number-to-positive i/number-to-positive]
     ["StringToNonEmpty" v/string-to-non-empty i/string-to-non-empty]
     ["IntToEven" v/int-to-even i/int-to-even]
     ["StringToEmailFormat" v/string-to-email-format i/string-to-email-format]
     ["AgeToAdult" v/age-to-adult i/age-to-adult]

     ;; Nested predicates
     ["GeneratePredUser" v/generate-pred-user i/generate-pred-user]
     ["GeneratePredUserScores" v/generate-pred-user-scores i/generate-pred-user-scores]
     ["GeneratePredCoordinate" v/generate-pred-coordinate i/generate-pred-coordinate]
     ["GeneratePredVectorBoundedInts" v/generate-pred-vector-bounded-ints i/generate-pred-vector-bounded-ints]
     ["GeneratePredProduct" v/generate-pred-product i/generate-pred-product]

     ;; Complex predicates
     ["PasswordToStrong" v/password-to-strong i/password-to-strong]

     ;; Basic cond-pre
     ["CreateCondPreIntOrC" v/create-cond-pre-int-or-c i/create-cond-pre-int-or-c]
     ["CreateCondPreAMapOrCMap" v/create-cond-pre-a-map-or-c-map i/create-cond-pre-a-map-or-c-map]

     ;; Nested cond-pre
     ["CreateCondPreIdk" v/create-cond-pre-idk i/create-cond-pre-idk]
     ["CreateCondPreUsername" v/create-cond-pre-username i/create-cond-pre-username]
     ["CreateCondPrePet" v/create-cond-pre-pet i/create-cond-pre-pet]
     ["CreateCondPreMixed" v/create-cond-pre-mixed i/create-cond-pre-mixed]
     ["CreateCondPreProfile" v/create-cond-pre-profile i/create-cond-pre-profile]

     ;; Complex cond-pre
     ["CreateCondPreUserSettings" v/create-cond-pre-user-settings i/create-cond-pre-user-settings]
     ["CreateCondPreGameStats" v/create-cond-pre-game-stats i/create-cond-pre-game-stats]
     ["CreateCondPreApiRoute" v/create-cond-pre-api-route i/create-cond-pre-api-route]
     ["CreateCondPreOrderEntry" v/create-cond-pre-order-entry i/create-cond-pre-order-entry]
     ["CreateCondPreTransactionRecord" v/create-cond-pre-transaction-record i/create-cond-pre-transaction-record]

     ;; Literal schemas
     ["CreateLiteralString" v/create-literal-string i/create-literal-string]
     ["CreateLiteralNumber" v/create-literal-number i/create-literal-number]
     ["CreateLiteralBoolean" v/create-literal-boolean i/create-literal-boolean]
     ["CreateLiteralKeyword" v/create-literal-keyword i/create-literal-keyword]
     ["CreateLiteralVector" v/create-literal-vector i/create-literal-vector]
     ["CreateLiteralMap" v/create-literal-map i/create-literal-map]

     ;; Mixed literals
     ["CreateLiteralMixedMap" v/create-literal-mixed-map i/create-literal-mixed-map]
     ["CreateLiteralMixedVector" v/create-literal-mixed-vector i/create-literal-mixed-vector]
     ["CreateLiteralMixedSet" v/create-literal-mixed-set i/create-literal-mixed-set]
     ["CreateLiteralMixedTuple" v/create-literal-mixed-tuple i/create-literal-mixed-tuple]

     ;; Nested literals
     ["CreateLiteralConfig" v/create-literal-config i/create-literal-config]
     ["CreateLiteralDbConnection" v/create-literal-db-connection i/create-literal-db-connection]
     ["CreateLiteralJsonLike" v/create-literal-json-like i/create-literal-json-like]

     ;; Definite basic
     ["CreateUserRole" v/create-user-role i/create-user-role]
     ["CreateApiConfig" v/create-api-config i/create-api-config]

     ;; Definite nested
     ["CreateDockerConfig" v/create-docker-config i/create-docker-config]
     ["CreateCloudFunction" v/create-cloud-function i/create-cloud-function]
     ["CreateKubernetesDeployment" v/create-kubernetes-deployment i/create-kubernetes-deployment]

     ;; Function predicates
     ["CreateCustomFunctionPredicate" v/create-custom-function-predicate i/create-custom-function-predicate]
     ["CreateFunctionNumber" v/create-function-number i/create-function-number]
     ["CreateFunctionCollection" v/create-function-collection i/create-function-collection]

     ;; Basic constrained
     ["CreateConstrainedUser" v/create-constrained-user i/create-constrained-user]
     ["CreateConstrainedProductPositivePrice" v/create-constrained-product-positive-price i/create-constrained-product-positive-price]

     ;; Nested constrained
     ["CreateConstrainedVectorPositiveInts" v/create-constrained-vector-positive-ints i/create-constrained-vector-positive-ints]
     ["CreateConstrainedStrictIncreasing" v/create-constrained-strict-increasing i/create-constrained-strict-increasing]
     ["CreateConstrainedCoordinate" v/create-constrained-coordinate i/create-constrained-coordinate]
     ["CreateConstrainedUserMinAge" v/create-constrained-user-min-age i/create-constrained-user-min-age]
     ["CreateConstrainedCoordinateContainer" v/create-constrained-coordinate-container i/create-constrained-coordinate-container]
     ["CreateConstrainedUserScores" v/create-constrained-user-scores i/create-constrained-user-scores]
     ["CreateConstrainedUserNickname" v/create-constrained-user-nickname i/create-constrained-user-nickname]
     ["CreateConstrainedVectorBoundedInts" v/create-constrained-vector-bounded-ints i/create-constrained-vector-bounded-ints]
     ["CreateConstrainedOptionalProfile" v/create-constrained-optional-profile i/create-constrained-optional-profile]
     ["CreateConstrainedProfileTuples" v/create-constrained-profile-tuples i/create-constrained-profile-tuples]

     ;; Basic schemas
     ["CreateRegexPatternMatch" v/create-regex-pattern-match i/create-regex-pattern-match]
     ["CreateVersionExactValue" v/create-version-exact-value i/create-version-exact-value]
     ["CreateApiVersionNumber" v/create-api-version-number i/create-api-version-number]
     ["CreateFeatureFlagBoolean" v/create-feature-flag-boolean i/create-feature-flag-boolean]
     ["CreateStatusEnum" v/create-status-enum i/create-status-enum]
     ["CreatePriorityEnum" v/create-priority-enum i/create-priority-enum]
     ["CreateColorEnum" v/create-color-enum i/create-color-enum]
     ["CreateMaybeString" v/create-maybe-string i/create-maybe-string]
     ["CreateMaybeUserMap" v/create-maybe-user-map i/create-maybe-user-map]
     ["CreateConditionalUserType" v/create-conditional-user-type i/create-conditional-user-type]
     ["CreateConditionalShape" v/create-conditional-shape i/create-conditional-shape]
     ["CreateSetOfKeywords" v/create-set-of-keywords i/create-set-of-keywords]
     ["CreateVectorOfInts" v/create-vector-of-ints i/create-vector-of-ints]
     ["CreateStringToIntMap" v/create-string-to-int-map i/create-string-to-int-map]

     ;; Custom primitives
     ["CreatePrimitiveString" v/create-primitive-string i/create-primitive-string]
     ["CreatePrimitiveInt" v/create-primitive-int i/create-primitive-int]
     ["CreatePrimitiveBool" v/create-primitive-bool i/create-primitive-bool]

     ;; Nested schemas
     ["CreateProduct" v/create-product i/create-product]
     ["CreateEmployee" v/create-employee i/create-employee]
     ["CreateOrder" v/create-order i/create-order]
     ["CreateAnimal" v/create-animal i/create-animal]
     ["CreateStudent" v/create-student i/create-student]
     ["CreateCourse" v/create-course i/create-course]

     ;; Function complex
     ["CreateConfigValidator" v/create-config-validator i/create-config-validator]
     ["CreateUserProfile" v/create-user-profile i/create-user-profile]
     ["CreateApiEndpoint" v/create-api-endpoint i/create-api-endpoint]
     ["CreateGameEntity" v/create-game-entity i/create-game-entity]
     ["CreateWorkflowStep" v/create-workflow-step i/create-workflow-step]

     ;; Medium complex
     ["CreateCompany" v/create-company i/create-company]
     ["CreatePost" v/create-post i/create-post]
     ["CreateLeaderboard" v/create-leaderboard i/create-leaderboard]

     ;; Ultra complex
     ["CreateGameCharacter" v/create-game-character i/create-game-character]
     ["CreateExperiment" v/create-experiment i/create-experiment]
     ["CreateIotDevice" v/create-iot-device i/create-iot-device]

     ;; Parameter types
     ["IntParamToString" v/int-param-to-string i/int-param-to-string]
     ["StringParamToBool" v/string-param-to-bool i/string-param-to-bool]
     ["BoolParamToInt" v/bool-param-to-int i/bool-param-to-int]
     ["MultiParamCreateProduct" v/multi-param-create-product i/multi-param-create-product]
     ["ComplexParamCreateGameEntity" v/complex-param-create-game-entity i/complex-param-create-game-entity]

     ;; Collection types
     ["CreateMapValue" v/create-map-value i/create-map-value]
     ["CreateVectorValue" v/create-vector-value i/create-vector-value]
     ["CreateSetValue" v/create-set-value i/create-set-value]

     ;; Multi-arity simple
     ["MultiPrintGreet" v/multi-print-greet i/multi-print-greet]
     ["MultiPrintBool" v/multi-print-bool i/multi-print-bool]
     ["MultiInBetween" v/multi-in-between i/multi-in-between]
     ["MultiLogMessage" v/multi-log-message i/multi-log-message]
     ["MultiDurationInSeconds" v/multi-duration-in-seconds i/multi-duration-in-seconds]

     ;; Multi-arity nested
     ["MultiValidateConforms" v/multi-validate-conforms i/multi-validate-conforms]
     ["MultiPrepareCourse" v/multi-prepare-course i/multi-prepare-course]
     ["MultiHandleAnimal" v/multi-handle-animal i/multi-handle-animal]

     ;; Docstring simple
     ["DocAdd" v/doc-add i/doc-add]
     ["DocGreet" v/doc-greet i/doc-greet]
     ["DocFormatName" v/doc-format-name i/doc-format-name]
     ["DocCalculateTotal" v/doc-calculate-total i/doc-calculate-total]

     ;; Docstring nested
     ["DocCreateAnimal" v/doc-create-animal i/doc-create-animal]
     ["DocCreatePredUserProfile" v/doc-create-pred-user-profile i/doc-create-pred-user-profile]

     ;; Metadata simple
     ["MetaAdd" v/meta-add i/meta-add]
     ["MetaGreet" v/meta-greet i/meta-greet]
     ["MetaFormatName" v/meta-format-name i/meta-format-name]
     ["MetaCalculateTotal" v/meta-calculate-total i/meta-calculate-total]

     ;; Metadata nested
     ["MetaCreateAnimal" v/meta-create-animal i/meta-create-animal]
     ["MetaCreatePredUserProfile" v/meta-create-pred-user-profile i/meta-create-pred-user-profile]

     ;; Docstring and metadata simple
     ["DocMetaAdd" v/doc-meta-add i/doc-meta-add]
     ["DocMetaGreet" v/doc-meta-greet i/doc-meta-greet]
     ["DocMetaFormatName" v/doc-meta-format-name i/doc-meta-format-name]
     ["DocMetaCalculateTotal" v/doc-meta-calculate-total i/doc-meta-calculate-total]

     ;; Docstring and metadata nested
     ["DocMetaCreateAnimal" v/doc-meta-create-animal i/doc-meta-create-animal]
     ["DocMetaCreatePredUserProfile" v/doc-meta-create-pred-user-profile i/doc-meta-create-pred-user-profile]

     ;; Destructuring map
     ["DestructMapKeys" v/destruct-map-keys i/destruct-map-keys]
     ["DestructMapMixedWithSimple" v/destruct-map-mixed-with-simple i/destruct-map-mixed-with-simple]
     ["DestructMapJustAs" v/destruct-map-just-as i/destruct-map-just-as]

     ;; Destructuring vector
     ["DestructVectorSum" v/destruct-vector-sum i/destruct-vector-sum]
     ["DestructVectorMixedWithSimple" v/destruct-vector-mixed-with-simple i/destruct-vector-mixed-with-simple]
     ["DestructVectorWithMap" v/destruct-vector-with-map i/destruct-vector-with-map]

     ;; Destructuring multi-arity
     ["DestructMultiArity" v/destruct-multi-arity i/destruct-multi-arity]
     ["DestructMultiArityThree" v/destruct-multi-arity-three i/destruct-multi-arity-three]
     ["DestructMultiArityMixed" v/destruct-multi-arity-mixed i/destruct-multi-arity-mixed]

     ;; Destructuring no destructuring
     ["DestructNoDestrSimple" v/destruct-no-destr-simple i/destruct-no-destr-simple]
     ["DestructNoDestrThree" v/destruct-no-destr-three i/destruct-no-destr-three]
     ["DestructNoDestrReturn" v/destruct-no-destr-return i/destruct-no-destr-return]

     ;; Destructuring rest args
     ["DestructRestMap" v/destruct-rest-map i/destruct-rest-map]
     ["DestructRestVector" v/destruct-rest-vector i/destruct-rest-vector]
     ["DestructRestMixed" v/destruct-rest-mixed i/destruct-rest-mixed]

      ;; Destructuring nested
     ["DestructNestedMap" v/destruct-nested-map i/destruct-nested-map]
     ["DestructNestedVector" v/destruct-nested-vector i/destruct-nested-vector]
     ["DestructNestedMixed" v/destruct-nested-mixed i/destruct-nested-mixed]
     ["DestructNestedDeepMap" v/destruct-nested-deep-map i/destruct-nested-deep-map]
     ["DestructNestedDeepVector" v/destruct-nested-deep-vector i/destruct-nested-deep-vector]
     ["DestructNestedDeepMixed" v/destruct-nested-deep-mixed i/destruct-nested-deep-mixed]

     ;; Destructuring :or
     ["DestructOrBasic" v/destruct-or-basic i/destruct-or-basic]
     ["DestructOrNested" v/destruct-or-nested i/destruct-or-nested]
     ["DestructOrRest" v/destruct-or-rest i/destruct-or-rest]

     ;; Destructuring :syms
     ["DestructSyms" v/destruct-syms i/destruct-syms]
     ["DestructSymsOr" v/destruct-syms-or i/destruct-syms-or]
     ["DestructSymsMixed" v/destruct-syms-mixed i/destruct-syms-mixed]]))
