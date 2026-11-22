(ns schemallic.fixtures.functions-data.valid
  (:require
   [schemallic.core :as s]
   [schemallic.fixtures.helpers.functions :as h]))

;; Primitive types
(def boolToStringInput true)
(def boolToStringOutput "true")

(def boolToNumberInput false)
(def boolToNumberOutput 0.0)

(def stringToIntegerInput "hello")
(def stringToIntegerOutput 5)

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

(def instToStringInput #inst "2024-01-01T00:00:00.000-00:00")
(def instToStringOutput "inst")

;; Basic predicates
(def numberToPositiveInput 0.0)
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

(def generatePredUserScoresInputs [12 [85 90 78]])
(def generatePredUserScoresOutput {:age 12 :scores [85 90 78]})

(def generatePredCoordinateInputs [10.5 20.3 40.5])
(def generatePredCoordinateOutput {:x 10.5 :y 20.3 :z 40.5})

(def generatePredVectorBoundedIntsInput [[15 25 35]])
(def generatePredVectorBoundedIntsOutput [15 12])

(def generatePredProductInputs [["Laptop" 999.99 :electronics [:new :sale]]])
(def generatePredProductOutput {:name "Laptop" :price 999.99 :category :electronics :tags #{:new :sale}})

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
(def createLiteralStringInput "exact-match")
(def createLiteralStringOutput "exact-match")

(def createLiteralNumberInput 42)
(def createLiteralNumberOutput 42)

(def createLiteralBooleanInput true)
(def createLiteralBooleanOutput true)

(def createLiteralKeywordInput :specific)
(def createLiteralKeywordOutput :specific)

(def createLiteralVectorInput [[1 2 3]])
(def createLiteralVectorOutput [1 2 3])

(def createLiteralMapInput "value")
(def createLiteralMapOutput {:key "value" :num 42})

;; Mixed literals
(def createLiteralMixedMapInputs ["John" true :admin])
(def createLiteralMixedMapOutput {:name "John" :age s/Int :active true :role :admin})

(def createLiteralMixedVectorInput [[1]])
(def createLiteralMixedVectorOutput [1 s/Str :world true])

(def createLiteralMixedSetInputs [:guest])
(def createLiteralMixedSetOutput #{:admin s/Keyword :guest})

(def createLiteralMixedTupleInputs ["user" 42])
(def createLiteralMixedTupleOutput ["user" 42 s/Bool])

;; Nested literals
(def createLiteralConfigInputs ["prod" false [8080 8443] [:auth :logging]])
(def createLiteralConfigOutput {:config {:env "prod" :debug false} :ports [8080 8443] :features #{:auth :logging}})

(def createLiteralDbConnectionInputs
  ["postgresql"
   "localhost"
   5432
   "require"
   {:min_size 2 :max_size 10 :timeout 30}
   "app_user"
   "DB_PASSWORD"
   "/etc/ssl/client.pem"
   ["connection_pooling" "ssl_encryption" "query_logging"]])
(def createLiteralDbConnectionOutput
  {:driver "postgresql"
   :config {:host "localhost"
            :port 5432
            :ssl_mode "require"
            :pool_settings {:min_size 2
                            :max_size 10
                            :timeout 30}}
   :credentials {:username "app_user"
                 :password_env "DB_PASSWORD"
                 :cert_path "/etc/ssl/client.pem"}
   :features ["connection_pooling" "ssl_encryption" "query_logging"]})

(def createLiteralJsonLikeInputs
  ["https://json-schema.org/draft/2020-12/schema"
   #uuid "34432ab1-37d7-44e3-a2e6-1d3664d795ec"
   #inst "2023-01-01"
   "object"
   ["id" "name"]
   {"id" {"type" "string"}
    "name" {"type" "string"}}
   false])
(def createLiteralJsonLikeOutput
  {:$schema "https://json-schema.org/draft/2020-12/schema"
   :$id #uuid "34432ab1-37d7-44e3-a2e6-1d3664d795ec"
   :$date #inst "2023-01-01"
   :type "object"
   :required ["id" "name"]
   :properties
   {"id"    {"type" "string"}
    "name"  {"type" "string"}}
   :additionalProperties false})

;; Definite basic
(def createUserRoleInputs
  [:user
   :admin
   "bob"
   true
   #{:read :write :delete}])
(def createUserRoleOutput
  {:type :user
   :role :admin
   :name "bob"
   :active true
   :permissions #{:read :write :delete}})

(def createApiConfigInputs
  ["auth-service"
   "v2.1.0"
   8080
   true
   "0"
   5000])
(def createApiConfigOutput
  {:service "auth-service"
   :version "v2.1.0"
   :port 8080
   :ssl_enabled true
   :endpoints "0"
   :timeout_ms 5000})

;; Definite nested
(def createDockerConfigInputs
  ["nginx:1.21-alpine"
   ["80:8080" "443:8443"]
   {:NODE_ENV "production"
    :API_KEY "sk-prod-abc123"
    :DEBUG false
    :MAX_CONNECTIONS 1000}
   ["/app/data:/data" "/app/logs:/var/log"]
   ["backend" "frontend"]
   "unless-stopped"
   {:test ["CMD" "curl" "-f" "http://localhost/health"]
    :interval 30
    :timeout 10
    :retries 3}])
(def createDockerConfigOutput
  {:image "nginx:1.21-alpine"
   :ports ["80:8080" "443:8443"]
   :environment {:NODE_ENV "production"
                 :API_KEY "sk-prod-abc123"
                 :DEBUG false
                 :MAX_CONNECTIONS 1000}
   :volumes ["/app/data:/data" "/app/logs:/var/log"]
   :networks ["backend" "frontend"]
   :restart_policy "unless-stopped"
   :healthcheck {:test ["CMD" "curl" "-f" "http://localhost/health"]
                 :interval 30
                 :timeout 10
                 :retries 3}})

(def createCloudFunctionInputs
  ["process-orders"
   "nodejs18"
   512
   300
   {:http {:methods ["POST" "PUT"] :cors true :auth_required false}
    :pubsub {:topic "order-events" :filter "eventType = 'ORDER_CREATED'"}}
   {:DATABASE_URL "postgres://prod.db:5432/orders"
    :REDIS_HOST "cache.prod"
    :LOG_LEVEL "info"}
   {:subnet_ids ["subnet-abc123" "subnet-def456"]
    :security_group_ids ["sg-789xyz"]}])
(def createCloudFunctionOutput
  {:name "process-orders"
   :runtime "nodejs18"
   :memory 512
   :timeout 300
   :triggers {:http {:methods ["POST" "PUT"] :cors true :auth_required false}
              :pubsub {:topic "order-events" :filter "eventType = 'ORDER_CREATED'"}}
   :env_vars {:DATABASE_URL "postgres://prod.db:5432/orders"
              :REDIS_HOST "cache.prod"
              :LOG_LEVEL "info"}
   :vpc_config {:subnet_ids ["subnet-abc123" "subnet-def456"]
                :security_group_ids ["sg-789xyz"]}})

(def createKubernetesDeploymentInputs
  ["user-api"
   "apps/v1"
   "Deployment"
   "production"
   {:app "user-api" :version "v2.1.0" :tier "backend"}
   3
   {:matchLabels {:app "user-api"}}
   {:labels {:app "user-api"}}
   [{:name "api"
     :image "user-api:2.1.0"
     :ports [{:containerPort 8080}]
     :env [{:name "DB_HOST" :value "postgres.prod"}
           {:name "DB_PORT" :value "5432"}]}]
   [{:name "registry-secret"}]])
(def createKubernetesDeploymentOutput
  {:apiVersion "apps/v1"
   :kind "Deployment"
   :metadata {:name "user-api"
              :namespace "production"
              :labels {:app "user-api"
                       :version "v2.1.0"
                       :tier "backend"}}
   :spec {:replicas 3
          :selector {:matchLabels {:app "user-api"}}
          :template {:metadata {:labels {:app "user-api"}}
                     :spec {:containers [{:name "api"
                                          :image "user-api:2.1.0"
                                          :ports [{:containerPort 8080}]
                                          :env [{:name "DB_HOST"
                                                 :value "postgres.prod"}
                                                {:name "DB_PORT"
                                                 :value "5432"}]}]
                            :imagePullSecrets [{:name "registry-secret"}]}}}})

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

(def createConstrainedCoordinateInputs [10 20])
(def createConstrainedCoordinateOutput {:x 10 :y 20})

(def createConstrainedUserMinAgeInputs ["John" 25])
(def createConstrainedUserMinAgeOutput {:name "John" :age 25})

(def createConstrainedCoordinateContainerInput [[{:x 1 :y 3} {:x 2 :y 4}]])
(def createConstrainedCoordinateContainerOutput {:coords {:x 3 :y 7} :label "2"})

(def createConstrainedUserScoresInputs [25 [85 90 78] true])
(def createConstrainedUserScoresOutput {:user {:age 25 :scores [85 90 78]} :meta {:active true}})

(def createConstrainedUserNicknameInputs ["John" "Johnny"])
(def createConstrainedUserNicknameOutput {:name "John" :nickname "Johnny"})

(def createConstrainedVectorBoundedIntsInput [[20 30 40]])
(def createConstrainedVectorBoundedIntsOutput [10 50 75 90])

(def createConstrainedOptionalProfileInputs [25 [85 90] true])
(def createConstrainedOptionalProfileOutput {:user {:age 25 :scores [85 90]} :meta {:active true}})

(def createConstrainedProfileTuplesInputs [25 [10 20 30] true])
(def createConstrainedProfileTuplesOutput {:user {:age 25 :scores [10 20 30]} :meta {:active true}})

;; Basic schemas
(def createRegexPatternMatchInput "example")
(def createRegexPatternMatchOutput "user@example.com")

(def createVersionExactValueInput "1.0.0")
(def createVersionExactValueOutput "1.0.0")

(def createApiVersionNumberInput 2.1)
(def createApiVersionNumberOutput 2.1)

(def createFeatureFlagBooleanInput true)
(def createFeatureFlagBooleanOutput true)

(def createStatusEnumInput :active)
(def createStatusEnumOutput :active)

(def createPriorityEnumInput :high)
(def createPriorityEnumOutput :high)

(def createColorEnumInput :red)
(def createColorEnumOutput :red)

(def createMaybeStringInput "test")
(def createMaybeStringOutput "valid string")

(def createMaybeUserMapInputs [1 "Alice"])
(def createMaybeUserMapOutput {:id 1 :name "Alice"})

;; Conditional schemas
(def createConditionalUserTypeInputs [:admin "John" ["read" "write"]])
(def createConditionalUserTypeOutput {:type :admin :permissions ["read" "write"]})

(def createConditionalShapeInputs [:circle 10.0 0.0])
(def createConditionalShapeOutput {:shape :circle :radius 10.0})

;; Collection schemas
(def createSetOfKeywordsInput [[:keywords]])
(def createSetOfKeywordsOutput #{:green :red :blue})

(def createVectorOfIntsInput [[1 2 3 4]])
(def createVectorOfIntsOutput [1 2 3 4])

(def createStringToIntMapInputs [["a" "b" "c"] [1 2 3]])
(def createStringToIntMapOutput {"a" 1 "b" 2 "c" 3})

;; Basic cond-pre
(def createCondPreIntOrCInput :int)
(def createCondPreIntOrCOutput 42)

(def createCondPreAMapOrCMapInput :a)
(def createCondPreAMapOrCMapOutput {:a 42})

;; Nested cond-pre
(def createCondPreIdkInputs :test)
(def createCondPreIdkOutput ":test")

(def createCondPreUsernameInputs ["john" true])
(def createCondPreUsernameOutput {:username "john" :active true})

(def createCondPrePetInputs [:cat "Whiskers" 3])
(def createCondPrePetOutput {:cat {:name "Whiskers" :age 3}})

(def createCondPreMixedInputs [:user 123])
(def createCondPreMixedOutput {:user {:id 123 :name "123"}})

(def createCondPreProfileInputs [:user "alice" true])
(def createCondPreProfileOutput {:username "alice" :active true})

;; Complex cond-pre
(def createCondPreUserSettingsInputs ["bob" 25 ["bob@example.com"] :dark true])
(def createCondPreUserSettingsOutput
  {:profile {:username "bob" :age 25 :emails ["bob@example.com"]}
   :preferences {:theme :dark :notifications true}})

(def createCondPreGameStatsInputs [#uuid "123e4567-e89b-12d3-a456-426614174000" 15 ["achievement1"] {:sword {:damage 10}}])
(def createCondPreGameStatsOutput
  {:player {:id #uuid "123e4567-e89b-12d3-a456-426614174000"
            :level 15
            :achievements ["achievement1"]}
   :inventory {:sword {:damage 10}}})

(def createCondPreApiRouteInputs ["https://api.test.com" :post h/api-handler true [:admin :user]])
(def createCondPreApiRouteOutput
  {:endpoint
   {:url "https://api.test.com"
    :method :post
    :handler h/api-handler}
   :security {:authenticated true :roles [:admin :user]}})

(def createCondPreOrderEntryInputs ["prod-001" 99.99 2 0.1 ["tag1" "tag2"]])
(def createCondPreOrderEntryOutput
  {:product {:id "prod-001"
             :price 99.99
             :quantity 2}
   :discount 0.1
   :tags ["tag1" "tag2"]})

(def createCondPreTransactionRecordInputs ["txn-001" 99.99 "USD" #inst "2024-01-01T12:00:00.000-00:00" :completed ["note1"]])
(def createCondPreTransactionRecordOutput
  {:transaction {:id "txn-001"
                 :amount 99.99
                 :currency "USD"
                 :timestamp #inst "2024-01-01T12:00:00.000-00:00"}
   :status :completed
   :notes ["note1"]})

;; Custom primitives
(def createPrimitiveStringInput "hello")
(def createPrimitiveStringOutput "hello")

(def createPrimitiveIntInput 42)
(def createPrimitiveIntOutput 42)

(def createPrimitiveBoolInput true)
(def createPrimitiveBoolOutput true)

;; Nested schemas
(def createProductInputs
  ["PROD-001"
   "Laptop"
   :electronics
   999.99
   {:in_stock 10 :warehouse :east}
   #{:featured :sale}
   #inst "2024-01-01T00:00:00.000-00:00"
   nil
   h/valid-product?
   "https://example.com/image.jpg"])
(def createProductOutput
  {:sku "PROD-001"
   :name "Laptop"
   :category :electronics
   :price 999.99
   :availability {:in_stock 10
                  :warehouse :east}
   :tags #{:featured :sale}
   :metadata {:created #inst "2024-01-01T00:00:00.000-00:00"
              :updated nil
              :validation_fn h/valid-product?
              :image_pattern "https://example.com/image.jpg"}})

(def createEmployeeInputs
  [#uuid "123e4567-e89b-12d3-a456-426614174000"
   "John Doe"
   "john@example.com"
   "123 Main St"
   "Springfield"
   "12345"
   :developer
   #{:clojure :java}
   75000.0])
(def createEmployeeOutput
  {:id #uuid "123e4567-e89b-12d3-a456-426614174000"
   :personal {:name "John Doe"
              :email "john@example.com"
              :address {:street "123 Main St"
                        :city "Springfield"
                        :zipcode "12345"}}
   :role :developer
   :skills #{:clojure :java}
   :salary 75000.0})

(def createOrderInputs
  ["ORD-001"
   "Alice Smith"
   :gold
   [["item1" 2 19.99]
    ["item2" 1 159.99]]
   :standard
   "456 Market St"
   199.97])
(def createOrderOutput
  {:id "ORD-001"
   :customer {:name "Alice Smith"
              :tier :gold}
   :items [["item1" 2 19.99]
           ["item2" 1 159.99]]
   :shipping {:method :standard
              :address "456 Market St"}
   :total 199.97})

(def createAnimalInputs
  [:dog
   "Buddy"
   5
   "Alice Smith"
   "555-1234"])
(def createAnimalOutput
  {:type :dog
   :name "Buddy"
   :age 5
   :owner {:name "Alice Smith"
           :phone "555-1234"}})

(def createStudentInputs
  [1
   "Alice Smith"
   "alice@example.com"
   2
   {"CS101" {:code "CS101"
             :title "Intro to CS"
             :credits 3
             :instructor "Prof. X"}}
   {"CS101" "A"}
   3.8])
(def createStudentOutput
  {:id 1
   :info {:name "Alice Smith" :email "alice@example.com" :year 2}
   :courses {"CS101" {:code "CS101"
                      :title "Intro to CS"
                      :credits 3
                      :instructor "Prof. X"}}
   :grades {"CS101" "A"}
   :gpa 3.8})

(def createCourseInputs
  ["BIO101"
   "Introduction to Biology"
   3
   "Dr. Smith"])
(def createCourseOutput
  {:code "BIO101"
   :title "Introduction to Biology"
   :credits 3
   :instructor "Dr. Smith"})

;; Function complex
(def createConfigValidatorInputs
  [8080
   {:host "localhost" :port 5432 :ssl :required}
   nil
   :info])
(def createConfigValidatorOutput
  {:service_name 'user-service
   :port 8080
   :db_config {:host "localhost"
               :port 5432
               :ssl :required}
   :auth_fn nil
   :log_level :info})

(def createUserProfileInputs
  [#uuid "550e8400-e29b-41d4-a716-446655440000"
   "bobjohnson"
   #{:read :write}
   {:theme "dark"}
   #inst "2027-10-13T00:00:00.000-00:00"
   nil])
(def createUserProfileOutput
  {:id #uuid "550e8400-e29b-41d4-a716-446655440000"
   :username "bobjohnson"
   :status 'active
   :permissions #{:read :write}
   :metadata {:theme "dark"}
   :created_at #inst "2027-10-13T00:00:00.000-00:00"
   :validator_fn nil})

(def createApiEndpointInputs
  ["/users"
   h/endpoint-handler
   [h/endpoint-middleware]
   {:id :required
    :name string?
    :age 'pos-int?}
   h/endpoint-validator
   {:type :jwt
    :validator h/endpoint-auth}])
(def createApiEndpointOutput
  {:path "/users"
   :method 'POST
   :handler h/endpoint-handler
   :middleware [h/endpoint-middleware]
   :validation {:params {:id :required
                         :name string?
                         :age 'pos-int?}
                :response_validator h/endpoint-validator}
   :auth {:type :jwt
          :validator h/endpoint-auth}})

(def createGameEntityInputs
  ['player
   #uuid "550e8400-e29b-41d4-a716-446655440000"
   100.0 200.0 nil
   {:health 80}
   nil
   nil])
(def createGameEntityOutput
  {:entity_type 'player
   :id #uuid "550e8400-e29b-41d4-a716-446655440000"
   :position {:x 100.0 :y 200.0 :z nil}
   :properties {:health 80}
   :behavior nil
   :metadata nil})

(def createWorkflowStepInputs
  ['step1
   'transform
   h/two-arg-fn
   [{:param1 "value"
     :param2 'auto
     :param3 h/identity-fn}]
   h/arity-1-fn])
(def createWorkflowStepOutput
  {:step_id 'step1
   :type 'transform
   :function h/two-arg-fn
   :inputs [{:param1 "value"
             :param2 'auto
             :param3 h/identity-fn}]
   :output_validator h/arity-1-fn
   :error_handler 'default})

;; Medium complex
(def createCompanyInputs
  [{:address {:street "1 Main St" :city "NYC" :country "US"}
    :contacts {:phone "123-456" :email "ceo@example.com" :fax "123-789"}}
   {"Engineering" {:manager {:id #uuid "550e8400-e29b-41d4-a716-446655440000"
                             :profile {:name "Alice" :credentials #{:phd}}}
                   :employees [{:id #uuid "660e8400-e29b-41d4-a716-446655440000"
                                :role {:type :dev
                                       :skills #{:clojure :java}
                                       :projects ["project1"]}
                                :compensation {:base 1000.00 :bonus 100.00 :equity #{:stock}}}]}}
   {:quarters {1 {:revenue 10000.00 :expenses {:ops 500.00}
                  :investments [{:type :stock :symbol "AAPL" :shares 10}]}}
    :audits {#inst "2024-12-01" {:firm "AuditCo" :findings ["all good"]}}}])
(def createCompanyOutput
  {:headquarters
   {:address {:street "1 Main St"
              :city "NYC"
              :country "US"}
    :contacts {:phone "123-456"
               :email "ceo@example.com"
               :fax "123-789"}}
   :departments
   {"Engineering"
    {:manager {:id #uuid "550e8400-e29b-41d4-a716-446655440000"
               :profile {:name "Alice"
                         :credentials #{:phd}}}
     :employees
     [{:id #uuid "660e8400-e29b-41d4-a716-446655440000"
       :role {:type :dev
              :skills #{:clojure :java}
              :projects ["project1"]}
       :compensation {:base 1000.0
                      :bonus 100.0
                      :equity #{:stock}}}]}}
   :financial
   {:quarters {1 {:revenue 10000.0
                  :expenses {:ops 500.0}
                  :investments [{:type :stock
                                 :symbol "AAPL"
                                 :shares 10}]}}
    :audits {#inst "2024-12-01T00:00:00.000-00:00" {:firm "AuditCo"
                                                    :findings ["all good"]}}}})

(def createPostInputs
  [#uuid "550e8400-e29b-41d4-a716-446655440000"
   "This is my first post"
   "alice123"
   "Alice"
   #inst "2024-12-01T00:00:00.000-00:00"])
(def createPostOutput
  {:id #uuid "550e8400-e29b-41d4-a716-446655440000"
   :author {:username "alice123"
            :display_name "Alice"
            :verified false
            :follower_count 0}
   :content {:text "This is my first post"
             :mentions []
             :hashtags #{}
             :media nil}
   :engagement {:likes 0
                :shares 0
                :comments_enabled true}
   :visibility :public
   :created_at #inst "2024-12-01T00:00:00.000-00:00"
   :expires_at nil})

(def createLeaderboardInputs
  [2024
   [{:player {:id #uuid "11111111-1111-1111-1111-111111111111"
              :username "Alice_01"
              :rank_tier :gold}
     :stats {:matches_played 120
             :wins 18
             :kills 340
             :score_breakdown {:placement 1200
                               :eliminations 680
                               :survival_time 950}}
     :achievements #{:first_win :hundred_kills}
     :rating 2150
     :last_active #inst "2024-11-15T12:30:00.000-00:00"}
    {:player {:id #uuid "22222222-2222-2222-2222-222222222222"
              :username "Bob-77"
              :rank_tier :silver}
     :stats {:matches_played 80
             :wins 5
             :kills 140
             :score_breakdown {:placement 600
                               :eliminations 280
                               :survival_time 500}}
     :achievements #{:survivor}
     :rating 1875
     :last_active #inst "2024-11-14T18:10:00.000-00:00"}]
   :eu
   :solo
   #inst "2024-11-16T00:00:00.000-00:00"
   "1.2"])
(def createLeaderboardOutput
  {:game_id "BATTLE_ROYALE_2024"
   :season 2024
   :entries
   [{:player {:id #uuid "11111111-1111-1111-1111-111111111111"
              :username "Alice_01"
              :rank_tier :gold}
     :stats
     {:matches_played 120
      :wins 18
      :kills 340
      :score_breakdown {:placement 1200
                        :eliminations 680
                        :survival_time 950}}
     :achievements #{:hundred_kills :first_win}
     :rating {:value 2150
              :confidence 0.95
              :tier :master}
     :last_active #inst "2024-11-15T12:30:00.000-00:00"}
    {:player {:id #uuid "22222222-2222-2222-2222-222222222222"
              :username "Bob-77"
              :rank_tier :silver}
     :stats
     {:matches_played 80
      :wins 5
      :kills 140
      :score_breakdown {:placement 600
                        :eliminations 280
                        :survival_time 500}}
     :achievements #{:survivor}
     :rating 1875
     :last_active #inst "2024-11-14T18:10:00.000-00:00"}]
   :metadata {:updated_at #inst "2024-11-16T00:00:00.000-00:00"
              :version "1.2"
              :region :eu
              :mode :solo}})

;; Ultra complex
(def createGameCharacterInputs
  [#uuid "123e4567-e89b-12d3-a456-426614174000"
   "Gandalf"
   10
   :mage
   {:weapon {:name "Staff" :damage 12 :enchantments #{:fire}}}
   nil])
(def createGameCharacterOutput
  {:id #uuid "123e4567-e89b-12d3-a456-426614174000"
   :profile {:username "Gandalf"
             :level 10
             :class :mage}
   :stats {:intelligence 10
           :mana 50
           :spells #{:heal :fireball}}
   :inventory {:weapon {:name "Staff"
                        :damage 12
                        :enchantments #{:fire}}}
   :guild nil})

(def createExperimentInputs
  ["NEW-EXP-001"
   {:title "Supervised Learning Study"
    :researchers [{:name "Alice"
                   :institution "MIT"
                   :credentials #{:phd :postdoc}}
                  {:name "Bob"
                   :institution "Stanford"
                   :credentials #{:masters}}]
    :funding {:source :government
              :amount 50000.0}}
   {:phases [{:name "Data Collection"
              :duration 60
              :equipment {:sensor {:category :measurement
                                   :precision 0.01
                                   :calibration #inst "2025-12-16T00:00:00.000-00:00"}}
              :procedures [{:steps ["Step 1" "Step 2"]
                            :parameters {:temperature 37.0
                                         :note "Handle with care"
                                         :pressures [1.0 2.0 3.0]}}]}]
    :controls {"control-1" {:variables #{:temp :humidity}}}}
   {"experiment-1" {:datasets [{:format :csv
                                :size 1024
                                :analysis {:method "t-test"
                                           :confidence 0.95
                                           :p_value 0.05}}]
                    :visualizations {:chart-1 {:type :chart
                                               :data_points 100}}}}])
(def createExperimentOutput
  {:id "NEW-EXP-001"
   :metadata
   {:title "Supervised Learning Study"
    :researchers
    [{:name "Alice"
      :institution "MIT"
      :credentials #{:postdoc :phd}}
     {:name "Bob"
      :institution "Stanford"
      :credentials #{:masters}}]
    :funding {:source :government
              :amount 50000.0}}
   :methodology
   {:phases
    [{:name "Data Collection"
      :duration 60
      :equipment {:sensor {:category :measurement
                           :precision 0.01
                           :calibration #inst "2025-12-16T00:00:00.000-00:00"}}
      :procedures
      [{:steps ["Step 1" "Step 2"]
        :parameters {:temperature 37.0
                     :note "Handle with care"
                     :pressures [1.0 2.0 3.0]}}]}]
    :controls {"control-1" {:variables #{:temp :humidity}}}}
   :results
   {"experiment-1"
    {:datasets [{:format :csv
                 :size 1024
                 :analysis {:method "t-test"
                            :confidence 0.95
                            :p_value 0.05}}]
     :visualizations {:chart-1 {:type :chart
                                :data_points 100}}}}})

(def createIotDeviceInputs
  [#uuid "fa120cf6-7109-45a6-b8e0-b2c593893f10"
   "SENSOR_PRO_V3"
   "1.2.3"
   "Main HQ"
   1
   40.7128
   -74.0060
   :office
   #inst "2023-10-13T18:10:00.000-00:00"
   {:sensitivity :high :detection_range 10}
   :wifi
   "-----BEGIN CERTIFICATE-----..."
   :active
   3600
   #inst "2023-10-13T18:10:00.000-00:00"
   nil
   nil])
(def createIotDeviceOutput
  {:device_id #uuid "fa120cf6-7109-45a6-b8e0-b2c593893f10"
   :model "SENSOR_PRO_V3"
   :firmware "1.2.3"
   :location {:building "Main HQ"
              :floor 1
              :coordinates {:lat 40.7128 :lng -74.006}
              :zone :office}
   :sensors
   {:temperature {:unit :celsius
                  :range {:min -40 :max 85}
                  :precision 0.1}
    :humidity {:unit :percent
               :calibration_date #inst "2023-10-13T18:10:00.000-00:00"}
    :motion {:sensitivity :high
             :detection_range 10}}
   :network {:protocol :wifi
             :security {:encryption :aes256
                        :certificate "-----BEGIN CERTIFICATE-----..."}}
   :status {:uptime 3600
            :last_heartbeat #inst "2023-10-13T18:10:00.000-00:00"}})

;; Parameter types
(def intParamToStringInput 123)
(def intParamToStringOutput "123")

(def stringParamToBoolInput "hello")
(def stringParamToBoolOutput true)

(def boolParamToIntInput true)
(def boolParamToIntOutput 1)

;; Multi-parameter functions
(def multiParamCreateProductInput
  ["PROD-001"
   "Awesome Headphones"
   :electronics
   199.99
   10
   #{:audio :gadgets}
   #inst "2025-12-16T12:00:00.000-00:00"
   "https://example.com/images/headphones.jpg"])
(def multiParamCreateProductOutput
  {:sku "PROD-001"
   :name "Awesome Headphones"
   :category :electronics
   :price 199.99
   :availability {:in_stock 10 :warehouse :central}
   :tags #{:audio :gadgets}
   :metadata
   {:created #inst "2025-12-16T12:00:00.000-00:00"
    :updated nil
    :image_pattern "https://example.com/images/headphones.jpg"}})

(def ai-fn (fn [e] (println "AI running for" (:id e))))

(def complexParamCreateGameEntityInput
  ['player
   #uuid "123e4567-e89b-12d3-a456-426614174000"
   10
   20
   5
   {:health 100 :mana 50 :name "Hero"}
   ai-fn
   {:state-name :idle :hp 100}
   'system
   "1.0"
   #{'adventure 'multiplayer}])
(def complexParamCreateGameEntityOutput
  {:entity_type 'player
   :id #uuid "123e4567-e89b-12d3-a456-426614174000"
   :position {:x 10
              :y 20
              :z 5}
   :properties {:health 100
                :mana 50
                :name "Hero"}
   :behavior
   {:ai_fn ai-fn
    :trigger_condition 'on_interaction
    :state {:state-name :idle :hp 100}}
   :metadata {:creator 'system
              :version "1.0"
              :tags #{'multiplayer 'adventure}}})

;; Collection types
(def createMapValueInput [[{:age 21 :name "Alice"}]])
(def createMapValueOutput {:age 21 :name "Alice"})

(def createVectorValueInput 42)
(def createVectorValueOutput ["42"])

(def createSetValueInput {:id 1 :name "Test"})
(def createSetValueOutput #{"Test"})

;; Multi-arity simple
(def multiPrintGreetInput1 ["Alice"])
(def multiPrintGreetOutput1 "Hello, Alice")
(def multiPrintGreetInput2 ["Alice" "Hey"])
(def multiPrintGreetOutput2 "Hey, Alice")

(def multiPrintBoolInput1 [true])
(def multiPrintBoolOutput1 "true")
(def multiPrintBoolInput2 [false])
(def multiPrintBoolOutput2 "false")
(def multiPrintBoolInput3 [true "Result: "])
(def multiPrintBoolOutput3 "Result: true")
(def multiPrintBoolInput4 [false "Status: "])
(def multiPrintBoolOutput4 "Status: false")

(def multiInBetweenInput1 [5 1 10])
(def multiInBetweenOutput1 true)
(def multiInBetweenInput2 [15 10])
(def multiInBetweenOutput2 false)
(def multiInBetweenInput3 [0 1 10])
(def multiInBetweenOutput3 false)
(def multiInBetweenInput4 [10 1 10])
(def multiInBetweenOutput4 true)

(def multiLogMessageInput1 ["Hello"])
(def multiLogMessageOutput1 "[INFO] Hello")
(def multiLogMessageInput2 ["WARN" "Low disk space"])
(def multiLogMessageOutput2 "[WARN] Low disk space")
(def multiLogMessageInput3 ["ERROR" "Failed request" {:status 500 :service "api"}])
(def multiLogMessageOutput3 "[ERROR] Failed request | context: {:status 500, :service \"api\"}")
(def multiLogMessageInput4 ["DEBUG" "Processing item" {:id 42} :fast :retry])
(def multiLogMessageOutput4 "[DEBUG] Processing item | context: {:id 42} | tags: [:fast :retry]")

(def multiDurationInSecondsInput1 [45])
(def multiDurationInSecondsOutput1 45)
(def multiDurationInSecondsInput2 [2 30])
(def multiDurationInSecondsOutput2 150)
(def multiDurationInSecondsInput3 [1 2 3])
(def multiDurationInSecondsOutput3 3723)
(def multiDurationInSecondsInput4 [2 15 20])
(def multiDurationInSecondsOutput4 8120)

;; Multi-arity nested
(def multiValidateConformsInput1 [5])
(def multiValidateConformsOutput1 true)
(def multiValidateConformsInput2 ["hello" 3])
(def multiValidateConformsOutput2 true)

(def multiPrepareCourseInput1
  [{:code "CS101"
    :title "Intro to CS"
    :credits 4
    :instructor "Alice"}])
(def multiPrepareCourseOutput1
  {:code "CS101"
   :title "Intro to CS"
   :credits 4
   :instructor "Alice"})
(def multiPrepareCourseInput2
  [{:code "CS101"
    :title "Intro to CS"
    :credits 4
    :instructor nil}
   "Bob"])
(def multiPrepareCourseOutput2
  {:code "CS101"
   :title "Intro to CS"
   :credits 4
   :instructor "Bob"})
(def multiPrepareCourseInput3
  [{:code "CS101"
    :title "Intro to CS"
    :credits 4
    :instructor nil}
   "Bob"
   5])
(def multiPrepareCourseOutput3
  {:code "CS101"
   :title "Intro to CS"
   :credits 5
   :instructor "Bob"})
(def multiPrepareCourseInput4
  [{:code "MATH200"
    :title "Linear Algebra"
    :credits 2
    :instructor nil}])
(def multiPrepareCourseOutput4
  {:code "MATH200"
   :title "Linear Algebra"
   :credits 2
   :instructor "TBA"})

(def multiHandleAnimalInput1 [{:type :dog :name "Rex" :age 5 :owner nil}])
(def multiHandleAnimalOutput1 "Handling :dog named Rex")
(def multiHandleAnimalInput2 [{:type :cat :name "Milo" :age nil :owner nil} :feed])
(def multiHandleAnimalOutput2 "Performing feed on :cat Milo")
(def multiHandleAnimalInput3 [{:type :bird :name "Kiwi" :age 2 :owner {:name "Ana" :phone "123"}} :play 30])
(def multiHandleAnimalOutput3 "Performing play on :bird Kiwi for 30 minutes")
(def multiHandleAnimalInput4 [{:type :bird :name "Fuzz" :age 4 :owner {:name "Darwin" :phone "321"}} :dance 20])
(def multiHandleAnimalOutput4 "Performing dance on :bird Fuzz for 20 minutes")

;; Docstring simple
(def docAddInput1 [2 3])
(def docAddOutput1 5)
(def docAddInput2 [10 -4])
(def docAddOutput2 6)

(def docGreetInput1 ["Alice"])
(def docGreetOutput1 "Hello Alice")
(def docGreetInput2 ["John" "Doe"])
(def docGreetOutput2 "Hello John Doe")

(def docFormatNameInput1 ["Lara"])
(def docFormatNameOutput1 "Lara")
(def docFormatNameInput2 ["Lara" "Marie" "Croft"])
(def docFormatNameOutput2 "Lara Marie Croft")

(def docCalculateTotalInput1 [100.0])
(def docCalculateTotalOutput1 100.0)
(def docCalculateTotalInput2 [100.0 0.2 10.0])
(def docCalculateTotalOutput2 108.0)

;; Docstring nested
(def docCreateAnimalInput1 [:dog "Buddy"])
(def docCreateAnimalOutput1 {:type :dog :name "Buddy" :age nil :owner nil})
(def docCreateAnimalInput2 [:cat "Luna" 3 "Eva" "555"])
(def docCreateAnimalOutput2 {:type :cat :name "Luna" :age 3 :owner {:name "Eva" :phone "555"}})

(def docCreatePredUserProfileInput1 [25 "a@test.com" #inst "2026-01-25T19:03:23.229-00:00"])
(def docCreatePredUserProfileOutput1 {:user {:age 25 :email "a@test.com" :scores [85]} :meta {:active true :created #inst "2026-01-25T19:03:23.229-00:00"}})
(def docCreatePredUserProfileInput2 [30 "b@test.com" [90 95] false #inst "2026-01-25T19:03:23.236-00:00"])
(def docCreatePredUserProfileOutput2 {:user {:age 30 :email "b@test.com" :scores [90 95]} :meta {:active false :created #inst "2026-01-25T19:03:23.236-00:00"}})

;; Metadata simple
(def metaAddInput1 [2 3])
(def metaAddOutput1 5)
(def metaAddInput2 [10 -4])
(def metaAddOutput2 6)

(def metaGreetInput1 ["Alice"])
(def metaGreetOutput1 "Hello Alice")
(def metaGreetInput2 ["John" "Doe"])
(def metaGreetOutput2 "Hello John Doe")

(def metaFormatNameInput1 ["Lara"])
(def metaFormatNameOutput1 "Lara")
(def metaFormatNameInput2 ["Lara" "Marie" "Croft"])
(def metaFormatNameOutput2 "Lara Marie Croft")

(def metaCalculateTotalInput1 [100.0])
(def metaCalculateTotalOutput1 100.0)
(def metaCalculateTotalInput2 [100.0 0.2 10.0])
(def metaCalculateTotalOutput2 108.0)

;; Metadata nested
(def metaCreateAnimalInput1 [:dog "Buddy"])
(def metaCreateAnimalOutput1
  {:type :dog :name "Buddy" :age nil :owner nil})

(def metaCreateAnimalInput2 [:cat "Luna" 3 "Eva" "555"])
(def metaCreateAnimalOutput2
  {:type :cat :name "Luna" :age 3 :owner {:name "Eva" :phone "555"}})

(def metaCreatePredUserProfileInput1
  [25 "a@test.com" #inst "2026-01-25T19:03:23.229-00:00"])

(def metaCreatePredUserProfileOutput1
  {:user {:age 25 :email "a@test.com" :scores [85]}
   :meta {:active true :created #inst "2026-01-25T19:03:23.229-00:00"}})

(def metaCreatePredUserProfileInput2
  [30 "b@test.com" [90 95] false #inst "2026-01-25T19:03:23.236-00:00"])

(def metaCreatePredUserProfileOutput2
  {:user {:age 30 :email "b@test.com" :scores [90 95]}
   :meta {:active false :created #inst "2026-01-25T19:03:23.236-00:00"}})

;; Doc+meta simple
(def docMetaAddInput1 [2 3])
(def docMetaAddOutput1 5)
(def docMetaAddInput2 [10 -4])
(def docMetaAddOutput2 6)

(def docMetaGreetInput1 ["Alice"])
(def docMetaGreetOutput1 "Hello Alice")
(def docMetaGreetInput2 ["John" "Doe"])
(def docMetaGreetOutput2 "Hello John Doe")

(def docMetaFormatNameInput1 ["Lara"])
(def docMetaFormatNameOutput1 "Lara")
(def docMetaFormatNameInput2 ["Lara" "Marie" "Croft"])
(def docMetaFormatNameOutput2 "Lara Marie Croft")

(def docMetaCalculateTotalInput1 [100.0])
(def docMetaCalculateTotalOutput1 100.0)
(def docMetaCalculateTotalInput2 [100.0 0.2 10.0])
(def docMetaCalculateTotalOutput2 108.0)

;; Doc+meta nested
(def docMetaCreateAnimalInput1 [:dog "Buddy"])
(def docMetaCreateAnimalOutput1
  {:type :dog :name "Buddy" :age nil :owner nil})

(def docMetaCreateAnimalInput2 [:cat "Luna" 3 "Eva" "555"])
(def docMetaCreateAnimalOutput2
  {:type :cat :name "Luna" :age 3 :owner {:name "Eva" :phone "555"}})

(def docMetaCreatePredUserProfileInput1
  [25 "a@test.com" #inst "2026-01-25T19:03:23.229-00:00"])

(def docMetaCreatePredUserProfileOutput1
  {:user {:age 25 :email "a@test.com" :scores [85]}
   :meta {:active true :created #inst "2026-01-25T19:03:23.229-00:00"}})

(def docMetaCreatePredUserProfileInput2
  [30 "b@test.com" [90 95] false #inst "2026-01-25T19:03:23.236-00:00"])

(def docMetaCreatePredUserProfileOutput2
  {:user {:age 30 :email "b@test.com" :scores [90 95]}
   :meta {:active false :created #inst "2026-01-25T19:03:23.236-00:00"}})
;; Destruct: map
(def destructMapKeysInput {:id 1 :name "Alice" :age 30})
(def destructMapKeysOutput "Alice (age 30)")

(def destructMapMixedWithSimpleInput [{:id 2 :name "Bob" :age 25} "User"])
(def destructMapMixedWithSimpleOutput "User #2 Bob")

(def destructMapJustAsInput {:id 3 :name "Carol" :age 40})
(def destructMapJustAsOutput "Carol is 40")

;; Destruct: vector
(def destructVectorSumInput [[1 2 3]])
(def destructVectorSumOutput 6)

(def destructVectorMixedWithSimpleInput [[1 2] "Point"])
(def destructVectorMixedWithSimpleOutput "Point: (1, 2)")

(def destructVectorWithMapInput [[1 2] {:label "P" :color :red}])
(def destructVectorWithMapOutput "P (1,2) red")

;; Destruct: multi-arity
(def destructMultiArityInput1 {:id 1 :name "Alice" :age 30})
(def destructMultiArityOutput1 "Hello, Alice")
(def destructMultiArityInput2 [{:id 1 :name "Alice" :age 30} "Hi"])
(def destructMultiArityOutput2 "Hi, Alice (age 30)")

(def destructMultiArityThreeInput1 [1])
(def destructMultiArityThreeOutput1 "single: 1")
(def destructMultiArityThreeInput2 [1 2])
(def destructMultiArityThreeOutput2 "double: 1+2")
(def destructMultiArityThreeInput3 [1 2 3])
(def destructMultiArityThreeOutput3 "triple: 1+2+3")

(def destructMultiArityMixedInput1 {:a 1 :b 2})
(def destructMultiArityMixedOutput1 3)
(def destructMultiArityMixedInput2 [1 2])
(def destructMultiArityMixedOutput2 3)

;; Destruct: plain args
(def destructNoDestrSimpleInput [1 2])
(def destructNoDestrSimpleOutput 3)

(def destructNoDestrThreeInput ["a" "b" "c"])
(def destructNoDestrThreeOutput "abc")

(def destructNoDestrReturnInput 5)
(def destructNoDestrReturnOutput 25)

;; Destruct: rest args
(def destructRestMapInput ["Alice" :age 30 :city "NY"])
(def destructRestMapOutput "Alice age=30 city=NY")

(def destructRestVectorInput [1 2 3 4])
(def destructRestVectorOutput 10)

(def destructRestMixedInput ["Item" {:label "A"} :color "red" :size 10])
(def destructRestMixedOutput "Item A red 10")

;; Destruct: nested
(def destructNestedMapInput {:name "Alice" :address {:street "Main" :city "NY"}})
(def destructNestedMapOutput "Alice lives at Main, NY")

(def destructNestedVectorInput [[1 [2 3]]])
(def destructNestedVectorOutput 6)

(def destructNestedMixedInput {:name "Bob" :coords [1 2]})
(def destructNestedMixedOutput "Bob at (1,2)")

(def destructNestedDeepMapInput {:a "1" :outer {:b "2" :inner {:c "3"}}})
(def destructNestedDeepMapOutput "123")

(def destructNestedDeepVectorInput [[[1 2] 3]])
(def destructNestedDeepVectorOutput 6)

(def destructNestedDeepMixedInput {:user "Eve" :addresses [{:street "A" :city "B"}]})
(def destructNestedDeepMixedOutput "Eve lives at A, B")

;; Destruct: :or
(def destructOrBasicInput {:name "Tom" :greeting "Hi"})
(def destructOrBasicOutput "Hi, Tom")

(def destructOrNestedInput {:name "Tom" :address {:street "S" :city "C" :zip "12345"}})
(def destructOrNestedOutput "Tom at S, C 12345")

(def destructOrRestInput ["Tom" :greeting "Yo" :prefix "Dr."])
(def destructOrRestOutput "Dr. Tom, Yo")

;; Destruct: :syms
(def destructSymsInput {'name "A" 'age 20})
(def destructSymsOutput "A is 20")

(def destructSymsOrInput {'name "A" 'role "admin"})
(def destructSymsOrOutput "A [admin]")

(def destructSymsMixedInput [{'name "A" 'age 20} "User"])
(def destructSymsMixedOutput "User A is 20")

(def predUserProfileInput
  {:user {:age 25 :email "john@example.com" :scores [85 92 78 95]}
   :meta {:active true :created #inst "2023-06-15T14:45:30.123Z"}})
(def predUserProfileOutput predUserProfileInput)

(def predGameCharacterInput
  {:id #uuid "550e8400-e29b-41d4-a716-446655440001"
   :stats {:level 45 :experience 125000 :health 85}
   :inventory {:weapon {:type :sword} :potion {:effect "healing"}}})
(def predGameCharacterOutput predGameCharacterInput)

(def predApiEndpointInput
  {:path "/api/users"
   :method :get
   :handler identity
   :middleware [identity string?]
   :auth true})
(def predApiEndpointOutput predApiEndpointInput)

(def predOrderItemInput
  {:product "Widget A" :quantity 3 :price 29.99 :discount 0.15})
(def predOrderItemOutput predOrderItemInput)

(def predComplexOrderInput
  {:id "ORD-12345"
   :customer {:name "John Smith" :email "john@example.com"}
   :items [{:product "Item A" :quantity 2}]
   :total 59.98
   :status :processing})
(def predComplexOrderOutput predComplexOrderInput)

(def optUserInput {:name "Alice" :age 30 :email "alice@example.com"})
(def optUserOutput optUserInput)

(def optProductInput
  {:id 1 :name "Widget" :description "A fine widget" :price 29.99 :tags #{:new :featured}})
(def optProductOutput optProductInput)

(def optUserProfileInput
  {:username "alice"
   :age 25
   :email "alice@example.com"
   :address {:street "123 Main St" :city "Springfield" :zip 12345}})
(def optUserProfileOutput optUserProfileInput)

(def optApiEndpointInput
  {:path "/api/users" :method :get :handler identity :middleware [identity] :auth true})
(def optApiEndpointOutput optApiEndpointInput)

(def optGameCharacterInput
  {:id #uuid "550e8400-e29b-41d4-a716-446655440002"
   :stats {:level 45 :experience 125000 :health 85}
   :inventory {:weapon {:damage 10} :potion {:effect "healing"}}})
(def optGameCharacterOutput optGameCharacterInput)

(def optOrderItemInput
  {:product "Widget A"
   :quantity 3
   :price 29.99
   :discount 0.15
   :tags ["electronics" "sale"]
   :metadata {:created_at #inst "2024-01-01T00:00:00Z"
              :updated_at #inst "2024-01-02T00:00:00Z"
              :notes ["First order" "Priority"]}})
(def optOrderItemOutput optOrderItemInput)

(def optUserSettingsInput
  {:username "alice"
   :age 25
   :email "alice@example.com"
   :phone "555-1234"
   :roles [:admin :user]
   :preferences {:theme :dark
                 :notifications true
                 :languages ["en" "es"]
                 :privacy {:share-email true :share-phone false}}
   :friends [{:username "bob"
              :age 30
              :email "bob@example.com"
              :address {:street "456 Oak Ave" :city "Portland" :zip 97201}}]
   :history [{:login-at #inst "2024-01-03T00:00:00Z"
              :ip "192.168.1.1"
              :actions ["login" "view-profile"]}]
   :metadata {:created-at #inst "2024-01-01T00:00:00Z"
              :updated-at #inst "2024-01-02T00:00:00Z"}})
(def optUserSettingsOutput optUserSettingsInput)

(def optApiRouteInput
  {:endpoint {:url "/api/users" :method :get :handler identity}
   :security {:authenticated true
              :roles [:admin :user]
              :oauth {:provider "google" :token "abc123"}}
   :rate-limit {:requests 100 :per-seconds 60 :burst 20 :whitelist [:admin :service]}
   :tags ["v1" "public"]})
(def optApiRouteOutput optApiRouteInput)

(def optGameCharacterSettingsInput
  {:id #uuid "550e8400-e29b-41d4-a716-446655440003"
   :stats {:level 45 :experience 125000 :health 85 :mana 200 :stamina 150 :buffs ['strength 'speed]}
   :inventory {:weapon {:type :sword} :armor {:type :plate}}
   :skills {:fireball {:level 5 :cooldown 3.0} :heal {:level 3 :cooldown 5.0}}
   :status-effects [:poisoned :haste]
   :party [:ally :neutral]
   :alignment :good
   :achievements [{:title "First Blood"
                   :date #inst "2024-01-04T00:00:00Z"
                   :rewards ["gold" "xp"]}]})
(def optGameCharacterSettingsOutput optGameCharacterSettingsInput)

(def optOrderEntryInput
  {:product {:id "P1" :price 9.99 :quantity 1 :variant "Deluxe" :total-units 5}
   :discount 0.2
   :tags ["electronics" "sale"]
   :promotion {:code "SUMMER2024" :expires #inst "2024-08-31T00:00:00Z" :type :seasonal}
   :metadata {:created_at #inst "2024-01-01T00:00:00Z"
              :updated_at #inst "2024-01-02T00:00:00Z"
              :notes ["Promo applied" "Bulk discount"]
              :extra {:gift-wrapped true :coupon "SAVE10" :promos [:summer :clearance]}}})
(def optOrderEntryOutput optOrderEntryInput)

(def literalSymbolInput 'exact-symbol)
(def literalSymbolOutput literalSymbolInput)

(def literalUuidInput #uuid "550e8400-e29b-41d4-a716-446655440000")
(def literalUuidOutput literalUuidInput)

(def literalInstantInput #inst "2024-01-15T10:30:00Z")
(def literalInstantOutput literalInstantInput)

(def literalDateInput #inst "2024-12-25")
(def literalDateOutput literalDateInput)

(def literalDateTimeInput #inst "2023-06-15T14:45:30.123Z")
(def literalDateTimeOutput literalDateTimeInput)

(def literalNilInput nil)
(def literalNilOutput literalNilInput)

(def literalSetInput #{:a :b :c})
(def literalSetOutput literalSetInput)

(def literalEmptyVectorInput [[]])
(def literalEmptyVectorOutput [])

(def literalEmptySetInput #{})
(def literalEmptySetOutput literalEmptySetInput)

(def literalEmptyMapInput {})
(def literalEmptyMapOutput literalEmptyMapInput)

(def literalMixedNestedInput
  {:user {:name "Alice" :age s/Int}
   :settings {:theme :dark :notifications true}
   :tags #{:admin :editor}})
(def literalMixedNestedOutput literalMixedNestedInput)

(def databaseConnectionInput
  {:driver :postgresql :host "0.0.0.0" :port 5432 :database "xtdb"
   :ssl_mode :require :pool_size 10 :connection_timeout 30})
(def databaseConnectionOutput databaseConnectionInput)

(def gameSettingsInput
  {:game_mode :battle_royale :max_players 100 :map_name "Kings Canyon"
   :round_time 1800 :friendly_fire false :respawn_enabled true :server_region "east-us"})
(def gameSettingsOutput gameSettingsInput)

(def paymentMethodInput
  {:provider "stripe" :currency "USD" :fee_percentage 2.9
   :supported_cards ["visa" "mastercard" "amex"]
   :webhook_url "https://payments.com/webhook" :test_mode false})
(def paymentMethodOutput paymentMethodInput)

(def longStringInput "this is a very long string with more than 10 characters")
(def longStringOutput longStringInput)

(def constrainedMaybeStringInput "valid string")
(def constrainedMaybeStringOutput constrainedMaybeStringInput)

(def personAgeInput :adult)
(def personAgeOutput personAgeInput)

(def orderItemInput [["Widget A" 3 29.99]])
(def orderItemOutput ["Widget A" 3 29.99])

(def projectInput
  {:name "E-commerce Platform"
   :type {:framework :react :backend :node}
   :team #{"alice" "bob" "charlie"}
   :deadline #inst "2024-01-01T00:00:00Z"})
(def projectOutput projectInput)

(def gradeInput 85.5)
(def gradeOutput gradeInput)

(def apiConfigComplexInput
  {:service_name "user-service"
   :version "v1.2.3"
   :endpoints {:users {:method :GET :path "/users" :auth_required true :rate_limit 100 :validator_fn nil}
               :login {:method :POST :path "/login" :auth_required false :rate_limit nil :validator_fn nil}}
   :databases [{:host "db1.example.com" :port 5432 :ssl_mode :require}
               {:host "redis.example.com" :port 6379 :cluster true}]
   :features #{:logging :metrics :tracing}
   :environment :production})
(def apiConfigComplexOutput apiConfigComplexInput)
