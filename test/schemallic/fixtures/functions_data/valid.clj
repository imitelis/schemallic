(ns schemallic.fixtures.functions-data.valid)

;; Primitive types
(def boolToStringInput true)
(def boolToStringOutput "true")

(def boolToNumberInput false)
(def boolToNumberOutput 0)

(def stringToNumberInput "hello")
(def stringToNumberOutput 5)

(def stringToBoolInput "")
(def stringToBoolOutput false)

(def intToStringInput 42)
(def intToStringOutput "42")

(def intToBoolInput 0)
(def intToBoolOutput false)

(def numberToStringInput 3.14)
(def numberToStringOutput "3.14")

(def keywordToStringInput :hello)
(def keywordToStringOutput "hello")

(def symbolToStringInput 'test)
(def symbolToStringOutput "test")

(def uuidToStringInput #uuid "550e8400-e29b-41d4-a716-446655440000")
(def uuidToStringOutput "550e8400-e29b-41d4-a716-446655440000")

;; Basic predicates
(def numberToPositiveInput -5)
(def numberToPositiveOutput 42)

(def stringToNonEmptyInput "")
(def stringToNonEmptyOutput "not empty")

(def intToEvenInput 3)
(def intToEvenOutput 14)

(def stringToEmailFormatInput "invalid")
(def stringToEmailFormatOutput "user@example.com")

(def ageToAdultInput 16)
(def ageToAdultOutput 25)

;; Nested predicates
(def generatePredUserInputs [1 "John" 30])
(def generatePredUserOutput {:id 1 :name "John" :age 30})

(def generatePredUserScoresInputs [123 [85 90 78]])
(def generatePredUserScoresOutput {:user-id 123 :scores [85 90 78]})

(def generatePredCoordinateInputs [10.5 20.3])
(def generatePredCoordinateOutput {:x 10.5 :y 20.3})

(def generatePredVectorBoundedIntsInput [[15 25 35]])
(def generatePredVectorBoundedIntsOutput [15 25 35])

(def generatePredProductInputs ["Laptop" 999.99])
(def generatePredProductOutput {:name "Laptop" :price 999.99})

;; Complex predicates
(def passwordToStrongInput "weak")
(def passwordToStrongOutput "StrongPass1")

;; Function predicates
(def createCustomFunctionPredicateInput "test")
(def createCustomFunctionPredicateOutput "passes custom function")

(def createFunctionNumberInput 123)
(def createFunctionNumberOutput 42)

(def createFunctionCollectionInput [[1 2 3 4 5]])
(def createFunctionCollectionOutput [1 2 3])

;; Literal schemas
(def createLiteralStringInput "test")
(def createLiteralStringOutput "test")

(def createLiteralNumberInput 42)
(def createLiteralNumberOutput 42)

(def createLiteralBooleanInput true)
(def createLiteralBooleanOutput true)

(def createLiteralKeywordInput :sample)
(def createLiteralKeywordOutput :sample)

(def createLiteralVectorInput "item")
(def createLiteralVectorOutput ["item"])

(def createLiteralMapInput "value")
(def createLiteralMapOutput {:key "value" :num 42})

;; Mixed literals
(def createLiteralMixedMapInputs ["hello" 3.14 true])
(def createLiteralMixedMapOutput {:string "hello" :number 3.14 :boolean true})

(def createLiteralMixedVectorInput [["a" "b" "c"]])
(def createLiteralMixedVectorOutput ["exact" 3 true])

(def createLiteralMixedSetInputs [:test 42 "string"])
(def createLiteralMixedSetOutput #{:test 42 "string"})

(def createLiteralMixedTupleInputs ["prefix" 5])
(def createLiteralMixedTupleOutput ["prefix" 5])

;; Nested literals
(def createLiteralConfigInputs ["production" false])
(def createLiteralConfigOutput {:host "production" :port 3000 :ssl false})

(def createLiteralDbConnectionInputs ["mydb" "admin"])
(def createLiteralDbConnectionOutput {:driver "postgresql" :url "jdbc:postgresql://localhost/mydb?user=admin"})

(def createLiteralJsonLikeInputs ["data" [1 2 3]])
(def createLiteralJsonLikeOutput {:exact "data" :data [1 2 3]})

;; Definite basic
(def createUserRoleInputs [:admin 8])
(def createUserRoleOutput {:role :admin :permissions ["read" "write" "admin"]})

(def createApiConfigInputs ["https://api.example.com" 30])
(def createApiConfigOutput {:base-url "https://api.example.com" :timeout 30})

;; Definite nested
(def createDockerConfigInputs ["nginx:latest" "8080:80" "/data:/app/data"])
(def createDockerConfigOutput {:image "nginx:latest" :ports ["8080:80"] :volumes ["/data:/app/data"]})

(def createCloudFunctionInputs ["nodejs16" "256MB" "60s"])
(def createCloudFunctionOutput {:runtime "nodejs16" :memory "256MB" :timeout "60s"})

(def createKubernetesDeploymentInputs ["my-app" "v1" "Deployment"])
(def createKubernetesDeploymentOutput {:apiVersion "v1" :kind "Deployment" :metadata {:name "my-app"}})

;; Basic constrained
(def createConstrainedUserInputs [1 "Alice" "alice@test.com"])
(def createConstrainedUserOutput {:id 1 :name "Alice" :email "alice@test.com"})

(def createConstrainedProductPositivePriceInputs ["Laptop" 999.99])
(def createConstrainedProductPositivePriceOutput {:name "Laptop" :price 999.99})

;; Nested constrained
(def createConstrainedVectorPositiveIntsInput [[1 2 3]])
(def createConstrainedVectorPositiveIntsOutput [1 2 3 4])

(def createConstrainedStrictIncreasingInput [[5 6 7]])
(def createConstrainedStrictIncreasingOutput [1 2 3 4])

(def createConstrainedCoordinateInputs [10.5 20.3])
(def createConstrainedCoordinateOutput {:x 10.5 :y 20.3})

(def createConstrainedUserMinAgeInputs ["John" 25])
(def createConstrainedUserMinAgeOutput {:name "John" :age 25})

(def createConstrainedCoordinateContainerInput [[{:x 1 :y 2} {:x 3 :y 4}]])
(def createConstrainedCoordinateContainerOutput {:coordinates [{:x 1 :y 2} {:x 3 :y 4}]})

(def createConstrainedUserScoresInputs [1 [85 90 92]])
(def createConstrainedUserScoresOutput {:user-id 1 :scores [85 90 92]})

(def createConstrainedUserNicknameInputs ["John" "Johnny"])
(def createConstrainedUserNicknameOutput {:name "John" :nickname "Johnny"})

(def createConstrainedVectorBoundedIntsInput [[20 30 40]])
(def createConstrainedVectorBoundedIntsOutput [10 50 75 90])

(def createConstrainedOptionalProfileInputs ["Alice" "Software Developer"])
(def createConstrainedOptionalProfileOutput {:name "Alice" :profile {:bio "Software Developer"}})

(def createConstrainedProfileTuplesInputs ["Bob" [["email" "bob@test.com"] ["phone" "123-456-7890"]]])
(def createConstrainedProfileTuplesOutput {:name "Bob" :contacts [["email" "bob@test.com"] ["phone" "123-456-7890"]]})

;; Basic schemas
(def createRegexPatternMatchInput "example")
(def createRegexPatternMatchOutput "user@example.com")

(def createVersionExactValueInput "anything")
(def createVersionExactValueOutput "1.0.0")

(def createApiVersionNumberInput "ignored")
(def createApiVersionNumberOutput 42)

(def createFeatureFlagBooleanInput "ignored")
(def createFeatureFlagBooleanOutput true)

(def createStatusEnumInput1 :active)
(def createStatusEnumOutput1 :active)

(def createPriorityEnumInput1 :high)
(def createPriorityEnumOutput1 :high)

(def createColorEnumInput1 :red)
(def createColorEnumOutput1 :red)

(def createMaybeStringInput "test")
(def createMaybeStringOutput "valid string")

(def createMaybeUserMapInputs [1 "Alice"])
(def createMaybeUserMapOutput {:id 1 :name "Alice"})

;; Conditional schemas
(def createConditionalUserTypeInputs [:admin "John" ["read" "write"]])
(def createConditionalUserTypeOutput {:type :admin :permissions ["read" "write"]})

(def createConditionalShapeInputs [:circle 5.0 0])
(def createConditionalShapeOutput {:shape :circle :radius 5.0})

;; Collection schemas
(def createSetOfKeywordsInput #{:keywords})
(def createSetOfKeywordsOutput #{:red :green :blue})

(def createVectorOfIntsInput [[1 2 3 4]])
(def createVectorOfIntsOutput [1 2 3 4])

(def createStringToIntMapInputs [["a" "b" "c"] [1 2 3]])
(def createStringToIntMapOutput {"a" 1 "b" 2 "c" 3})

;; Basic cond-pre
(def createCondPreIntOrCInput1 :int)
(def createCondPreIntOrCOutput1 42)

(def createCondPreAMapOrCMapInput1 :a)
(def createCondPreAMapOrCMapOutput1 {:type :a :value "valid"})

;; Nested cond-pre
(def createCondPreIdkInputs [1 :test])
(def createCondPreIdkOutput {:id 1 :type :test})

(def createCondPreUsernameInputs ["john" :active])
(def createCondPreUsernameOutput {:username "john" :type :active})

(def createCondPrePetInputs [:cat 4])
(def createCondPrePetOutput {:type :cat :legs 4})

(def createCondPreMixedInputs [:electronics 100])
(def createCondPreMixedOutput {:category :electronics :value 100})

(def createCondPreProfileInputs [:admin 5])
(def createCondPreProfileOutput {:role :admin :admin-level 5})

;; Complex cond-pre
(def createCondPreUserSettingsInputs [:dark :enabled])
(def createCondPreUserSettingsOutput {:theme :dark :notifications :enabled})

(def createCondPreGameStatsInputs [15 2500])
(def createCondPreGameStatsOutput {:level 15 :xp 2500})

(def createCondPreApiRouteInputs [:POST {:data "test"}])
(def createCondPreApiRouteOutput {:method :POST :body {:data "test"}})

(def createCondPreOrderEntryInputs [:shipped "2024-01-15"])
(def createCondPreOrderEntryOutput {:status :shipped :shipped-date "2024-01-15"})

(def createCondPreTransactionRecordInputs [:purchase 99.99 nil])
(def createCondPreTransactionRecordOutput {:type :purchase :amount 99.99 :original-transaction nil})

;; Custom primitives
(def createPrimitiveStringInput "hello")
(def createPrimitiveStringOutput "hello")

(def createPrimitiveIntInput 42)
(def createPrimitiveIntOutput 42)

(def createPrimitiveBoolInput true)
(def createPrimitiveBoolOutput true)

;; Nested schemas
(def createProductInputs [1 "Laptop" 999.99])
(def createProductOutput {:id 1 :name "Laptop" :price 999.99})

(def createEmployeeInputs [1 "John Doe" "Engineering"])
(def createEmployeeOutput {:id 1 :name "John Doe" :department "Engineering"})

(def createOrderInputs [1 ["item1" "item2"] 199.98])
(def createOrderOutput {:id 1 :items ["item1" "item2"] :total 199.98})

(def createAnimalInputs [1 "Canis lupus" "Golden Retriever"])
(def createAnimalOutput {:id 1 :species "Canis lupus" :breed "Golden Retriever"})

(def createStudentInputs [1 "Alice Smith" "A" "Computer Science"])
(def createStudentOutput {:id 1 :name "Alice Smith" :grade "A" :course "Computer Science"})

(def createCourseInputs [1 "Introduction to Biology" 3])
(def createCourseOutput {:id 1 :name "Introduction to Biology" :credits 3})

;; Function complex
(def createConfigValidatorInputs [["rule1" "rule2"] true])
(def createConfigValidatorOutput {:rules ["rule1" "rule2"] :strict-mode true})

(def createUserProfileInputs [1 "Bob Johnson" "bob@example.com" {:theme "dark"}])
(def createUserProfileOutput {:id 1 :name "Bob Johnson" :email "bob@example.com" :preferences {:theme "dark"}})

(def createApiEndpointInputs ["/api/users" "GET" true])
(def createApiEndpointOutput {:path "/api/users" :method "GET" :auth-required true})

(def createGameEntityInputs [1 [100.0 200.0] 80])
(def createGameEntityOutput {:id 1 :position [100.0 200.0] :health 80})

(def createWorkflowStepInputs ["Process Payment" "pending" "Send Confirmation"])
(def createWorkflowStepOutput {:name "Process Payment" :status "pending" :next-step "Send Confirmation"})

;; Medium complex
(def createCompanyInputs ["Tech Corp" 150 2015])
(def createCompanyOutput {:name "Tech Corp" :employees 150 :founded 2015})

(def createPostInputs ["Hello World" "This is my first post" "Alice"])
(def createPostOutput {:title "Hello World" :content "This is my first post" :author "Alice"})

(def createLeaderboardInputs [[{:player "Alice" :score 95} {:player "Bob" :score 87}] "2024"])
(def createLeaderboardOutput {:rankings [{:player "Alice" :score 95} {:player "Bob" :score 87}] :season "2024"})

;; Ultra complex
(def createGameCharacterInputs ["Hero" 15 ["fireball" "heal" "teleport"]])
(def createGameCharacterOutput {:name "Hero" :level 15 :skills ["fireball" "heal" "teleport"]})

(def createExperimentInputs ["Growth Test" "Plants grow faster with music" [12 15 18 20]])
(def createExperimentOutput {:name "Growth Test" :hypothesis "Plants grow faster with music" :results [12 15 18 20]})

(def createIotDeviceInputs ["sensor-001" 22.5 65])
(def createIotDeviceOutput {:device-id "sensor-001" :temperature 22.5 :humidity 65})

;; Parameter types
(def intParamToStringInput 123)
(def intParamToStringOutput "123")

(def stringParamToBoolInput1 "hello")
(def stringParamToBoolOutput1 true)

(def boolParamToIntInput1 true)
(def boolParamToIntOutput1 1)

;; Multi-parameter functions
(def multiParamCreateProductInputUser {:id 1 :name "John" :department "Engineering"})
(def multiParamCreateProductInputOrder {:id 100 :items ["laptop"] :total 999.99})
(def multiParamCreateProductOutput {:id 100 :name "Product by John" :price 999.99})

(def complexParamCreateGameEntityInputCharacter {:name "Wizard" :level 10 :skills ["magic"]})
(def complexParamCreateGameEntityInputDevice {:device-id "temp-01" :temperature 23.5 :humidity 60})
(def complexParamCreateGameEntityOutput {:id (hash "Wizard") :position [23.5 60] :health 10})

;; Collection types
(def createMapValueInput {:id 1 :name "Alice"})
(def createMapValueOutput {"users" [{:id 1 :name "Alice"} {:id 2 :name "Bob"}]})

(def createVectorValueInput 42)
(def createVectorValueOutput [42])

(def createSetValueInput {:id 1 :name "Test"})
(def createSetValueOutput #{{:id 1 :name "Test"}})