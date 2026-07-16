(ns schemallic.fixtures.models.schema
  (:require
   [schema.core :as s]
   [schemallic.core :as sc]
   [schemallic.fixtures.helpers.models :as h]))

;; Primitive types
(s/def PrimStr s/Str)
(s/def PrimInt s/Int)
(s/def PrimNum s/Num)
(s/def PrimBool s/Bool)
(s/def PrimSymbol s/Symbol)
(s/def PrimKeyword s/Keyword)
(s/def PrimUuid s/Uuid)
(s/def PrimAny s/Any)

;; Basic predicates
(s/def PredPositiveInt
  (s/pred pos?))

(s/def PredNonEmptyString
  (s/pred #(> (count %) 0)))

(s/def PredLongString
  (s/pred #(> (count %) 10)))

(s/def PredEvenNumber
  (s/pred even?))

(s/def PredValidEmail
  (s/pred #(re-matches #".*@.*\..*" %)))

;; Nested predicates
(s/def PredUser
  {:age (s/pred pos?)
   :name (s/pred #(> (count %) 0))})

(s/def PredUserScores
  {:age (s/pred pos?)
   :scores [(s/pred pos?)]})

(s/def PredCoordinate
  {:x (s/pred number?)
   :y (s/pred number?)
   :z (s/pred #(>= % 0))})

(s/def PredVectorOfBoundedInts
  [(s/pred #(<= % 100))])

(s/def PredProduct
  {:name (s/pred string?)
   :price (s/pred pos?)
   :category (s/pred keyword?)
   :tags #{(s/pred keyword?)}})

;; Complex predicates
(s/def PredUserProfile
  {:user {:age (s/pred #(>= % 18))
          :email (s/pred #(re-matches #".*@.*\..*" %))
          :scores [(s/pred #(and (>= % 0) (<= % 100)))]}
   :meta {:active (s/pred boolean?)
          :created (s/pred inst?)}})

(s/def PredGameCharacter
  {:id (s/pred uuid?)
   :stats {:level (s/pred pos?)
           :experience (s/pred #(>= % 0))
           :health (s/pred #(and (>= % 0) (<= % 100)))}
   :inventory {(s/pred keyword?) (s/pred map?)}})

(s/def PredApiEndpoint
  {:path (s/pred string?)
   :method (s/pred #{:get :post :put :delete})
   :handler (s/pred fn?)
   :middleware [(s/pred fn?)]
   :auth (s/pred boolean?)})

(s/def PredOrderItem
  {:product (s/pred string?)
   :quantity (s/pred pos?)
   :price (s/pred pos?)
   :discount (s/pred #(and (>= % 0) (<= % 1)))})

(s/def PredComplexOrder
  {:id (s/pred string?)
   :customer {:name (s/pred #(> (count %) 0))
              :email (s/pred #(re-matches #".*@.*\..*" %))}
   :items [(s/pred map?)]
   :total (s/pred pos?)
   :status (s/pred #{:pending :processing :shipped :delivered})})

;; Basic cond-pre
(s/def CondPreIntOrC
  (s/cond-pre integer? s/Int #(contains? % :c) {:c s/Bool}))

(s/def CondPreAMapOrCMap
  (s/cond-pre #(contains? % :a) {:a s/Int} #(contains? % :c) {:c s/Bool}))

;; Nested cond-pre
(s/def CondPreIdk
  (s/cond-pre integer? s/Int string? s/Str boolean? s/Bool))

(s/def CondPreUsername
  (s/cond-pre string? s/Str #(contains? % :username) {:username s/Str :active s/Bool}))

(s/def CondPrePet
  (s/cond-pre
   #(contains? % :cat) {:cat {:name s/Str :age s/Int}}
   #(contains? % :dog) {:dog {:name s/Str :breed s/Str}}
   #(contains? % :bird) {:bird {:species s/Str}}))

(s/def CondPreMixed
  (s/cond-pre
   integer? s/Int
   #(contains? % :user) {:user {:id s/Int :name s/Str}}
   #(contains? % :config) {:config {:enabled s/Bool :level s/Int}}))

(s/def CondPreProfile
  (s/cond-pre
   #(contains? % :guest) {:guest {:nickname s/Str :active s/Bool}}
   string? s/Str))

;; Complex cond-pre
(s/def CondPreUserSettings
  (s/cond-pre
   map?
   {:profile {:username (s/pred #(>= (count %) 3))
              :age (s/pred #(>= % 13))
              :emails [(s/pred #(re-matches #".*@.*\..*" %))]}
    :preferences {:theme (s/pred #{:dark :light})
                  :notifications (s/pred boolean?)}}))

(s/def CondPreGameStats
  (s/cond-pre
   map?
   {:player {:id (s/pred uuid?)
             :level (s/pred pos?)
             :achievements [(s/pred string?)]}
    :inventory {(s/pred keyword?) (s/pred map?)}}))

(s/def CondPreApiRoute
  (s/cond-pre
   map?
   {:endpoint {:url (s/pred string?)
               :method (s/pred #{:get :post :put :delete})
               :handler (s/pred fn?)}
    :security {:authenticated (s/pred boolean?)
               :roles [s/Keyword]}}))

(s/def CondPreOrderEntry
  (s/cond-pre
   map?
   {:product {:id (s/pred string?)
              :price (s/pred #(>= % 0))
              :quantity (s/pred pos?)}
    :discount (s/pred #(and (>= % 0) (<= % 0.5)))
    :tags [(s/pred string?)]}))

(s/def CondPreTransactionRecord
  (s/cond-pre
   map?
   {:transaction {:id (s/pred string?)
                  :amount (s/pred pos?)
                  :currency (s/pred #(re-matches #"[A-Z]{3}" %))
                  :timestamp (s/pred inst?)}
    :status (s/pred #{:pending :completed :failed})
    :notes [(s/pred string?)]}))

;; Basic optional-key
(s/def OptUser
  {:name s/Str
   (s/optional-key :age) s/Int
   (s/optional-key :email) s/Str})

(s/def OptProduct
  {:id s/Int
   :name s/Str
   (s/optional-key :description) s/Str
   (s/optional-key :price) s/Num
   (s/optional-key :tags) #{s/Keyword}})

;; Nested optional-key
(s/def OptUserProfile
  {:username s/Str
   (s/optional-key :age) s/Int
   (s/optional-key :email) s/Str
   (s/optional-key :address) {:street s/Str
                              :city s/Str
                              :zip s/Int}})

(s/def OptApiEndpoint
  {:path s/Str
   :method s/Keyword
   :handler (s/pred fn?)
   (s/optional-key :middleware) [(s/pred fn?)]
   (s/optional-key :auth) s/Bool})

(s/def OptGameCharacter
  {:id s/Uuid
   :stats {:level s/Int
           :experience s/Int
           :health s/Int}
   (s/optional-key :inventory) {(s/pred keyword?) (s/pred map?)}})

(s/def OptOrderItem
  {:product s/Str
   :quantity s/Int
   :price s/Num
   (s/optional-key :discount) s/Num
   (s/optional-key :tags) [(s/pred string?)]
   (s/optional-key :metadata) {:created_at s/Inst
                               :updated_at s/Inst
                               (s/optional-key :notes) [s/Str]}})

;; Complex optional-key
(s/def OptUserSettings
  {:username s/Str
   (s/optional-key :age) s/Int
   (s/optional-key :email) s/Str
   (s/optional-key :phone) s/Str
   (s/optional-key :roles) [(s/enum :user :admin :guest)]
   (s/optional-key :preferences) {:theme (s/enum :dark :light :auto)
                                  (s/optional-key :notifications) s/Bool
                                  (s/optional-key :languages) [s/Str]
                                  (s/optional-key :privacy) {:share-email s/Bool
                                                             :share-phone s/Bool}}
   (s/optional-key :friends) [OptUserProfile]
   (s/optional-key :history) [{:login-at s/Inst
                               (s/optional-key :ip) s/Str
                               (s/optional-key :actions) [s/Str]}]
   (s/optional-key :metadata) {:created-at s/Inst
                               :updated-at s/Inst}})

(s/def OptApiRoute
  {:endpoint {:url s/Str
              :method (s/enum :get :post :put :delete)
              :handler (s/pred fn?)}
   (s/optional-key :security) {:authenticated s/Bool
                               (s/optional-key :roles) [s/Keyword]
                               (s/optional-key :oauth) {:provider s/Str
                                                        :token s/Str}}
   (s/optional-key :rate-limit) {:requests s/Int
                                 :per-seconds s/Int
                                 (s/optional-key :burst) s/Int
                                 (s/optional-key :whitelist) [s/Keyword]}
   (s/optional-key :tags) [s/Str]})

(s/def OptGameCharacterSettings
  {:id uuid?
   :stats {:level s/Int
           :experience s/Int
           :health s/Int
           (s/optional-key :mana) s/Int
           (s/optional-key :stamina) s/Int
           (s/optional-key :buffs) [s/Symbol]}
   (s/optional-key :inventory) {(s/pred keyword?) (s/pred map?)}
   (s/optional-key :skills) {(s/pred keyword?) {:level s/Int
                                                :cooldown s/Num}}
   (s/optional-key :status-effects) [s/Keyword]
   (s/optional-key :party) [(s/enum :ally :neutral :enemy)]
   (s/optional-key :alignment) (s/enum :good :neutral :evil)
   (s/optional-key :achievements) [{:title s/Str
                                    :date s/Inst
                                    (s/optional-key :rewards) [s/Str]}]})

(s/def OptOrderEntry
  {:product {:id s/Str
             :price s/Num
             :quantity s/Int
             (s/optional-key :variant) s/Str
             (s/optional-key :total-units) s/Int}
   (s/optional-key :discount) s/Num
   (s/optional-key :tags) [(s/pred string?)]
   (s/optional-key :promotion) {:code s/Str
                                :expires s/Inst
                                (s/optional-key :type) (s/enum :seasonal :flash :loyalty)}
   (s/optional-key :metadata) {:created_at s/Inst
                               :updated_at s/Inst
                               (s/optional-key :notes) [s/Str]
                               (s/optional-key :extra) {:gift-wrapped s/Bool
                                                        :coupon s/Str
                                                        (s/optional-key :promos) [s/Keyword]}}})

;; Literal schemas
(s/def LitString (s/eq "exact-match"))
(s/def LitNumber (s/eq 42))
(s/def LitBoolean (s/eq true))
(s/def LitKeyword (s/eq :specific))
(s/def LitSymbol (s/eq 'exact-symbol))
(s/def LitUuid (s/eq #uuid "550e8400-e29b-41d4-a716-446655440000"))
(s/def LitInst (s/eq #inst "2024-01-15T10:30:00Z"))
(s/def LitInstDate (s/eq #inst "2024-12-25"))
(s/def LitInstDateTime (s/eq #inst "2023-06-15T14:45:30.123Z"))
(s/def LitNil (s/eq nil))
(s/def LitVector (s/eq [1 2 3]))
(s/def LitSet (s/eq #{:a :b :c}))
(s/def LitMap (s/eq {:key "value" :num 42}))
(s/def LitEmptyVector (s/eq []))
(s/def LitEmptySet (s/eq #{}))
(s/def LitEmptyMap (s/eq {}))

;; Mixed literals
(s/def LitMixedMap (s/eq {:name "John" :age s/Int :active true :role :admin}))
(s/def LitMixedVector (s/eq [1 s/Str :world true]))
(s/def LitMixedSet (s/eq #{:admin s/Keyword :guest}))
(s/def LitMixedTuple (s/eq ["user" 42 s/Bool]))
(s/def LitMixedNested (s/eq {:user {:user {:name "Alice" :age s/Int}
                                    :settings {:theme :dark :notifications true}
                                    :tags #{:admin :editor}}}))

;; Nested literals
(s/def LitConfig
  (s/eq {:config {:env "prod" :debug false}
         :ports [8080 8443]
         :features #{:auth :logging}}))

(s/def LitDbConnection
  (s/eq {:driver "postgresql"
         :config {:host "localhost"
                  :port 5432
                  :ssl_mode "require"
                  :pool_settings {:min_size 2
                                  :max_size 10
                                  :timeout 30}}
         :credentials {:username "app_user"
                       :password_env "DB_PASSWORD"
                       :cert_path "/etc/ssl/client.pem"}
         :features ["connection_pooling" "ssl_encryption" "query_logging"]}))

(s/def LitJsonLike
  (s/eq {:$schema "https://json-schema.org/draft/2020-12/schema"
         :$id #uuid "34432ab1-37d7-44e3-a2e6-1d3664d795ec"
         :$date #inst "2023-01-01"
         :type "object"
         :required ["id" "name"]
         :properties
         {"id"    {"type" "string"}
          "name"  {"type" "string"}}
         :additionalProperties false}))

;; Definite basic
(s/def DefUserRole
  {:type :user
   :role :admin
   :name "bob"
   :active true
   :permissions #{:read :write :delete}})

(s/def DefApiConfig
  {:service "auth-service"
   :version "v2.1.0"
   :port 8080
   :ssl_enabled true
   :endpoints "0"
   :timeout_ms 5000})

(s/def DefDatabaseConnection
  {:driver :postgresql
   :host "0.0.0.0"
   :port 5432
   :database "xtdb"
   :ssl_mode :require
   :pool_size 10
   :connection_timeout 30})

(s/def DefGameSettings
  {:game_mode :battle_royale
   :max_players 100
   :map_name "Kings Canyon"
   :round_time 1800
   :friendly_fire false
   :respawn_enabled true
   :server_region "east-us"})

(s/def DefPaymentMethod
  {:provider "stripe"
   :currency "USD"
   :fee_percentage 2.9
   :supported_cards ["visa" "mastercard" "amex"]
   :webhook_url "https://payments.com/webhook"
   :test_mode false})

;; Definite nested
(s/def DefDockerConfig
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

(s/def DefCloudFunction
  {:name "process-orders"
   :runtime "nodejs18"
   :memory 512
   :timeout 300
   :triggers {:http {:methods ["POST" "PUT"]
                     :cors true
                     :auth_required false}
              :pubsub {:topic "order-events"
                       :filter "eventType = 'ORDER_CREATED'"}}
   :env_vars {:DATABASE_URL "postgres://prod.db:5432/orders"
              :REDIS_HOST "cache.prod"
              :LOG_LEVEL "info"}
   :vpc_config {:subnet_ids ["subnet-abc123" "subnet-def456"]
                :security_group_ids ["sg-789xyz"]}})

(s/def DefKubernetesDeployment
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

;; Function predicates
(s/def FnCustom h/custom-string-fn)
(s/def FnNumber pos?)
(s/def FnCollection coll?)

;; Basic constrained
(s/def ConstPositiveInt
  (s/constrained s/Int pos?))

(s/def ConstNonEmptyString
  (s/constrained s/Str #(> (count %) 0)))

(s/def ConstLongString
  (s/constrained s/Str #(> (count %) 10)))

(s/def ConstMaybeString
  (s/constrained (s/maybe s/Str) #(or (nil? %) (> (count %) 2))))

;; Nested constrained
(s/def ConstVectorOfPosInts
  [(s/constrained s/Int pos?)])

(s/def ConstStrictIncreasingVector
  (s/constrained [s/Int] #(apply < %)))

(s/def ConstCoordinate
  (s/constrained {:x s/Int :y s/Int} (fn [{:keys [x y]}] (< x y))))

(s/def ConstUserWithMinAge
  {:age (s/constrained s/Int #(>= % 18))
   :name s/Str})

(s/def ConstCoordinateContainer
  {:coords ConstCoordinate
   :label s/Str})

(s/def ConstUserScores
  {:user {:age (s/constrained s/Int #(>= % 18))
          :scores [(s/constrained s/Int pos?)]}
   :meta {:active s/Bool}})

(s/def ConstUserNickname
  {:nickname (s/constrained (s/maybe s/Str) #(or (nil? %) (> (count %) 3)))})

(s/def ConstVectorOfBoundedInts
  [(s/constrained s/Int #(<= % 100))])

(s/def ConstOptionalProfile
  {:user (s/maybe
          (s/constrained
           {:age (s/constrained s/Int #(>= % 18))
            :scores [(s/constrained s/Int pos?)]}
           #(> (count (:scores %)) 0)))
   :meta {:active s/Bool}})

(s/def ConstProfileWithTuples
  {:user (s/maybe
          (s/constrained
           {:age (s/constrained s/Int #(>= % 18))
            :scores ConstVectorOfBoundedInts}
           #(> (count (:scores %)) 0)))
   :meta {:active s/Bool}})

;; Basic schemas
(s/def PredVal (s/pred even?))
(s/def CondPreVal (s/cond-pre integer? s/Int))
(s/def ConstrainedVal (s/constrained s/Int even?))
(s/def EqVal (s/eq "hello"))
(s/def EnumVal (s/enum :a :b :c))
(s/def MaybeVal (s/maybe PrimStr))
(s/def ConditionalVal (s/conditional string? PrimStr number? PrimInt))
(s/def FnVal fn?)
(s/def RegexVal #"[a-z]+")
(s/def SetVal #{PrimStr})
(s/def NestedSetVal #{[PrimInt PrimBool]})
(s/def VectorVal [PrimStr])
(s/def NestedVectorVal [[PrimBool PrimStr]])
(s/def TupleVal [PrimStr PrimInt PrimBool])
(s/def NestedTupleVal [[PrimStr PrimInt] [PrimBool PrimStr PrimInt]])
(s/def MapOfVal {s/Keyword PrimStr})
(s/def NestedMapOfVal {s/Keyword {s/Keyword PrimStr}})
(s/def MapVal {:name PrimStr :age PrimInt})
(s/def NestedMapVal {:user {:name PrimStr :age PrimInt} :active PrimBool})

;; Nested schemas
(s/def PersonAge
  (s/conditional
   #{:child :teen} (s/enum :child :teen)
   #{:adult :senior} (s/enum :adult :senior)))

(s/def Animal
  {:type (s/enum :dog :cat :bird)
   :name s/Str
   :age (s/maybe s/Int)
   :owner (s/maybe {:name s/Str :phone s/Str})})

(s/def Employee
  {:id s/Uuid
   :personal {:name s/Str
              :email s/Str
              :address {:street s/Str
                        :city s/Str
                        :zipcode #"\d{5}"}}
   :role (s/enum :manager :developer :designer)
   :skills #{s/Keyword}
   :salary (s/conditional pos? s/Num)})

(s/def OrderItem [s/Str s/Int s/Num])

(s/def Order
  {:id s/Str
   :customer {:name s/Str :tier (s/enum :bronze :silver :gold)}
   :items [OrderItem]
   :shipping (s/maybe {:method (s/enum :standard :express)
                       :address s/Str})
   :total s/Num})

(s/def Project
  {:name s/Str
   :type (s/conditional
          #(contains? % :framework) {:framework (s/enum :react :vue :angular)
                                     :backend (s/maybe (s/enum :node :python :java))}
          #(contains? % :platform) {:platform (s/enum :ios :android :crossplatform)
                                    :language (s/enum :swift :kotlin :dart)})
   :team #{s/Str}
   :deadline (s/maybe s/Inst)})

(s/def Grade
  (s/conditional
   number? (s/conditional #(and (>= % 0) (<= % 100)) s/Num)
   string? (s/enum "A" "B" "C" "D" "F")))

(s/def Course
  {:code s/Str
   :title s/Str
   :credits s/Int
   :instructor (s/maybe s/Str)})

(s/def Student
  {:id s/Int
   :info {:name s/Str
          :email #".*@.*\..*"
          :year (s/enum 1 2 3 4)}
   :courses {s/Str Course}
   :grades {s/Str Grade}
   :gpa (s/maybe s/Num)})

;; Function complex
(s/def ConfigValidator
  {:service_name (s/eq 'user-service)
   :port pos-int?
   :db_config (s/maybe {:host s/Str
                        :port (s/eq 5432)
                        :ssl (s/conditional #(= % :required) (s/eq :required)
                                            #(= % :disabled) (s/eq :disabled))})
   :auth_fn (s/maybe h/valid-auth-fn?)
   :log_level (s/enum :debug :info :warn :error)})

(s/def UserProfile
  {:id s/Uuid
   :username h/username-valid?
   :status (s/enum 'active)
   :permissions #{(s/enum :read :write :admin)}
   :metadata (s/maybe {s/Keyword h/metadata-value-valid?})
   :created_at s/Inst
   :validator_fn (s/maybe fn?)})

(s/def APIEndpoint
  {:path s/Str
   :method (s/eq 'POST)
   :handler fn?
   :middleware [(s/maybe fn?)]
   :validation
   {:params (s/maybe {s/Keyword h/params-value-valid?})
    :response_validator (s/maybe h/response-validator?)}
   :auth h/auth-valid?})

(s/def GameEntity
  {:entity_type (s/enum 'player 'npc 'item 'terrain)
   :id s/Uuid
   :position {:x number?
              :y number?
              :z (s/maybe number?)}
   :properties {s/Keyword h/property-value-valid?}
   :behavior (s/maybe {:ai_fn (s/maybe fn?)
                       :trigger_condition (s/eq 'on_interaction)
                       :state h/behavior-state-valid?})
   :metadata (s/maybe {:creator (s/eq 'system)
                       :version h/version-string?
                       :tags #{s/Symbol}})})

(s/def WorkflowStep
  {:step_id s/Symbol
   :type (s/enum 'transform 'validate 'aggregate)
   :function h/function-valid?
   :inputs [(s/maybe {s/Keyword h/input-value-valid?})]
   :output_validator (s/maybe h/arity-1-fn?)
   :error_handler (s/eq 'default)})

;; Medium complex
(s/def Product
  {:sku (s/eq "PROD-001")
   :name s/Str
   :category (s/enum :electronics :clothing :books :home)
   :price s/Num
   :availability (s/conditional
                  #(contains? % :in_stock) {:in_stock s/Int
                                            :warehouse (s/enum :east :west :central)}
                  #(= % :out_of_stock) (s/eq :out_of_stock))
   :tags #{s/Keyword}
   :metadata {:created s/Inst
              :updated (s/maybe s/Inst)
              :image_pattern #"^https://.*\.(jpg|png)$"}})

(s/def APIConfig
  {:service_name (s/eq "user-service")
   :version #"v\d+\.\d+\.\d+"
   :endpoints {s/Keyword {:method (s/enum :GET :POST :PUT :DELETE)
                          :path s/Str
                          :auth_required s/Bool
                          :rate_limit (s/maybe s/Int)
                          :validator_fn (s/maybe fn?)}}
   :databases [(s/conditional
                #(contains? % :ssl_mode) {:host s/Str
                                          :port (s/eq 5432)
                                          :ssl_mode (s/enum :require :prefer :disable)}
                #(contains? % :cluster) {:host s/Str
                                         :port (s/eq 6379)
                                         :cluster s/Bool})]
   :features #{(s/enum :logging :metrics :tracing :caching)}
   :environment (s/eq :production)})

(s/def Post
  {:id s/Uuid
   :author {:username #"^[a-zA-Z0-9_]{3,20}$"
            :display_name s/Str
            :verified s/Bool
            :follower_count (s/conditional pos? s/Int)}
   :content {:text s/Str
             :mentions [#"^@[a-zA-Z0-9_]+$"]
             :hashtags #{s/Keyword}
             :media (s/maybe [(s/conditional
                               #(contains? % :dimensions) {:url #"^https://.*\.(jpg|png|gif)$"
                                                           :alt_text (s/maybe s/Str)
                                                           :dimensions {:width s/Int :height s/Int}}
                               #(contains? % :duration) {:url #"^https://.*\.(mp4|webm)$"
                                                         :duration s/Num
                                                         :thumbnail #"^https://.*\.jpg$"})])}
   :engagement {:likes s/Int
                :shares s/Int
                :comments_enabled s/Bool}
   :visibility (s/enum :public :followers :private)
   :created_at s/Inst
   :expires_at (s/maybe s/Inst)})

(s/def Leaderboard
  {:game_id (s/eq "BATTLE_ROYALE_2024")
   :season s/Int
   :entries [{:player {:id s/Uuid
                       :username #"^[A-Za-z0-9_-]{3,16}$"
                       :rank_tier (s/enum :bronze :silver :gold :platinum :diamond)}
              :stats {:matches_played s/Int
                      :wins s/Int
                      :kills s/Int
                      :score_breakdown {(s/enum :placement :eliminations :survival_time) s/Int}}
              :achievements #{(s/enum :first_win :hundred_kills :survivor :champion)}
              :rating (s/conditional
                       map? {:value s/Int
                             :confidence s/Num
                             :tier (s/eq :master)}
                       integer? s/Int)
              :last_active s/Inst}]
   :metadata {:updated_at s/Inst
              :version #"^\d+\.\d+$"
              :region (s/enum :na :eu :asia :oce)
              :mode (s/enum :solo :duo :squad)}})

(s/def IoTDevice
  {:device_id s/Uuid
   :model (s/eq "SENSOR_PRO_V3")
   :firmware #"^\d+\.\d+\.\d+$"
   :location {:building s/Str
              :floor s/Int
              :coordinates {:lat s/Num :lng s/Num}
              :zone (s/enum :office :warehouse :lobby :parking)}
   :sensors {s/Keyword (s/conditional
                        #(contains? % :precision) {:unit (s/eq :celsius)
                                                   :range {:min (s/eq -40) :max (s/eq 85)}
                                                   :precision s/Num}
                        #(contains? % :calibration_date) {:unit (s/eq :percent)
                                                          :calibration_date s/Inst}
                        #(contains? % :detection_range) {:sensitivity (s/enum :low :medium :high)
                                                         :detection_range s/Int})}
   :network {:protocol (s/enum :wifi :ethernet :lora)
             :security {:encryption (s/eq :aes256)
                        :certificate #"^-----BEGIN CERTIFICATE-----.*"}}
   :status (s/conditional
            #(contains? % :uptime) {:uptime s/Int
                                    :last_heartbeat s/Inst}
            #(contains? % :reason) {:reason s/Str
                                    :scheduled_return s/Inst}
            #(= % :connection_lost) (s/eq :connection_lost))})

;; Ultra complex
(s/def CharacterProfile
  {:username s/Str
   :level s/Int
   :class (s/enum :warrior :mage :archer :rogue)})

(s/def MageStats
  {:intelligence s/Int
   :mana s/Int
   :spells #{(s/enum :fireball :heal :teleport)}})

(s/def WarriorStats
  {:strength s/Int
   :armor s/Int
   :weapons [s/Str]})

(s/def CharacterStats
  (s/conditional
   #(contains? % :mana) MageStats
   #(contains? % :weapons) WarriorStats))

(s/def WeaponSpec
  {:name s/Str
   :damage s/Int
   :enchantments #{s/Keyword}})

(s/def PotionSpec
  (s/maybe {:effect s/Str
            :duration s/Int}))

(s/def InventorySpec
  {s/Keyword (s/conditional
              #(contains? % :damage) WeaponSpec
              #(contains? % :effect) PotionSpec)})

(s/def GuildMemberSpec
  {:role (s/enum :leader :officer :member)
   :joined s/Inst})

(s/def GuildSpec
  {:name s/Str
   :members {s/Str GuildMemberSpec}})

(s/def GameCharacter
  {:id s/Uuid
   :profile CharacterProfile
   :stats CharacterStats
   :inventory InventorySpec
   :guild (s/maybe GuildSpec)})

(s/def CompanyHeadquarters
  {:address {:street s/Str
             :city s/Str
             :country (s/enum "US" "UK" "DE" "JP")}
   :contacts {(s/enum :phone :email :fax) s/Str}})

(s/def CompanyDepartments
  {s/Str {:manager {:id s/Uuid
                    :profile {:name s/Str
                              :credentials #{s/Keyword}}}
          :employees [{:id s/Uuid
                       :role (s/conditional
                              #(contains? % :skills) {:skills #{s/Keyword}
                                                      :projects [(s/maybe s/Str)]}
                              #(contains? % :territory) {:territory (s/enum :north :south :east :west)
                                                         :clients {s/Str (s/maybe {:industry s/Str
                                                                                   :revenue s/Num})}})
                       :compensation (s/conditional
                                      number? s/Num
                                      map? {:base s/Num
                                            :bonus (s/maybe s/Num)
                                            :equity #{s/Keyword}})}]}})

(s/def CompanyFinancial
  {:quarters {s/Int {:revenue s/Num
                     :expenses {s/Keyword s/Num}
                     :investments [(s/conditional
                                    #(contains? % :shares) {:symbol s/Str
                                                            :shares s/Int}
                                    #(contains? % :maturity) {:issuer s/Str
                                                              :maturity s/Inst})]}}
   :audits {s/Inst (s/maybe {:firm s/Str
                             :findings [s/Str]})}})

(s/def Company
  {:headquarters CompanyHeadquarters
   :departments CompanyDepartments
   :financial CompanyFinancial})

(s/def ExperimentMetadata
  {:title s/Str
   :researchers [{:name s/Str
                  :institution s/Str
                  :credentials #{(s/enum :phd :masters :postdoc)}}]
   :funding (s/maybe {:source (s/enum :government :private :university)
                      :amount s/Num})})

(s/def EquipmentSpec
  (s/conditional
   #(= (:category %) :measurement) {:category s/Keyword
                                    :precision s/Num
                                    :calibration s/Inst}
   #(= (:category %) :computation) {:category s/Keyword
                                    :specs {:cpu s/Str
                                            :memory s/Int
                                            :storage s/Int}}))

(s/def ProcedureSpec
  (s/conditional
   string? s/Str
   map? {:steps [s/Str]
         :parameters {s/Keyword (s/conditional
                                 number? s/Num
                                 string? s/Str
                                 coll? [s/Num])}}))

(s/def PhaseSpec
  {:name s/Str
   :duration s/Int
   :equipment {s/Keyword EquipmentSpec}
   :procedures [ProcedureSpec]})

(s/def MethodologySpec
  {:phases [PhaseSpec]
   :controls (s/maybe {s/Str {:variables #{s/Keyword}}})})

(s/def DatasetSpec
  {:format (s/enum :csv :json :xml)
   :size s/Int
   :analysis (s/maybe {:method s/Str
                       :confidence s/Num
                       :p_value (s/maybe s/Num)})})

(s/def ResultsSpec
  {s/Str {:datasets [DatasetSpec]
          :visualizations (s/maybe {s/Keyword {:type (s/enum :chart :graph :heatmap)
                                               :data_points s/Int}})}})

(s/def Experiment
  {:id s/Str
   :metadata ExperimentMetadata
   :methodology MethodologySpec
   :results ResultsSpec})

;; Closed schemas
(s/def ClosedUser
  ^{:closed true}
  {:name s/Str
   :age s/Int})

(s/def ClosedCompany
  ^{:closed true}
  {:name s/Str
   :employees [{:id s/Int :name s/Str :role s/Keyword}]
   :headquarters {:city s/Str :country s/Str}})

(s/def ClosedConfig
  ^{:closed true}
  {:database {:host s/Str :port s/Int}
   :api {:version s/Str :timeout s/Int}
   :features #{s/Keyword}})

;; Open schemas
(s/def OpenUser
  ^{:open true}
  {:name s/Str
   :age s/Int})

(s/def OpenProject
  ^{:open true}
  {:id s/Int
   :name s/Str
   :team {:lead s/Str :members [s/Str]}})

(s/def OpenOrder
  ^{:open true}
  {:order_id s/Str
   :customer {:name s/Str}
   :items [{:product s/Str :price s/Num}]})

;; Meta schema schemas
(s/def MetaSchemaProfile
  (with-meta
    {:username s/Str
     :age s/Int
     :active s/Bool}
    {:doc "User profile without a docstring in def"}))

(s/def MetaSchemaProduct
  (with-meta
    {:name s/Str
     :category (s/enum :electronics :books :clothing)
     :price s/Num
     :discount (s/maybe s/Num)}
    {:doc "Product schema with category validation"
     :version "1.0"
     :author "product-team"}))

(s/def MetaSchemaApiResponse
  (with-meta
    {:status s/Int
     :success s/Bool
     :data s/Any
     :errors (s/maybe [s/Str])
     :meta {:request_id s/Str
            :duration s/Num}}
    {:doc "Standard API response format"
     :examples [{:status 200 :success true :data {:users []}}]
     :version "2.1"}))

;; Meta vars schemas
(s/def
  ^{:author "me" :version "1.0"}
  MetaVarProfile
  {:username s/Str
   :age s/Int
   :active s/Bool})

(s/def
  ^{:author "auth-team" :version "2.0" :critical true}
  MetaVarUser
  {:id s/Uuid
   :credentials {:username s/Str :password-hash s/Str}
   :profile {:name s/Str :email s/Str}
   :roles #{(s/enum :admin :user :guest)}})

(s/def
  ^{:team "data" :reviewed true :security-level "high"}
  MetaVarTransaction
  {:id s/Str
   :amount s/Num
   :currency (s/enum "USD" "EUR" "GBP")
   :timestamp s/Inst
   :parties {:sender s/Str :receiver s/Str}})

;; Meta mixed schemas
(s/def
  ^{:author "me" :version "1.0"}
  MetaMixedProfile
  (with-meta
    {:username s/Str
     :age s/Int
     :active s/Bool}
    {:doc "User profile without a docstring in def"}))

(s/def
  ^{:team "orders" :priority "high" :last-updated "2024-01-15"}
  MetaMixedOrder
  (with-meta
    {:order_id s/Str
     :customer {:name s/Str :email s/Str}
     :items [{:product s/Str :quantity s/Int :price s/Num}]
     :status (s/enum :pending :processing :shipped :delivered)
     :total s/Num}
    {:doc "Complete order schema with customer and items"
     :examples [{:order_id "ORD-001" :total 99.99}]
     :validation-notes "Ensure total matches sum of item prices"}))

(s/def
  ^{:service "notifications" :env "prod" :owner "platform-team"}
  MetaMixedNotification
  (with-meta
    {:id s/Uuid
     :type (s/enum :email :sms :push :webhook)
     :recipient s/Str
     :content {:subject s/Str :body s/Str}
     :priority (s/enum :low :normal :high :urgent)
     :scheduled_at (s/maybe s/Inst)
     :delivery_status (s/enum :queued :sent :delivered :failed)}
    {:doc "Notification system message schema"
     :schema-version "3.2"
     :backwards-compatible ["3.0" "3.1"]
     :migration-notes "Added delivery_status field in v3.2"}))

;; Comm schemas
(s/def CommProfile
  "Simple user profile with basic validation"
  {:username s/Str
   :age s/Int
   :active s/Bool})

(s/def CommProduct
  "Product with enum and optional fields"
  {:name s/Str
   :category (s/enum :electronics :books :clothing)
   :price s/Num
   :discount (s/maybe s/Num)})

(s/def CommEvent
  "Event with conditional data based on type"
  {:id s/Uuid
   :type (s/enum :login :logout :purchase :error)
   :timestamp s/Inst
   :data (s/conditional
          #(contains? % :amount) {:amount s/Num :item s/Str}
          #(contains? % :message) {:message s/Str :code s/Int})})

(s/def CommTask
  "Task with constrained title and tags"
  {:title (s/constrained s/Str h/longer-than-3?)
   :priority (s/enum :low :medium :high)
   :completed s/Bool
   :tags #{s/Keyword}})

(s/def CommApiResponse
  "Standard API response format with metadata"
  {:status s/Int
   :success s/Bool
   :data s/Any
   :errors (s/maybe [s/Str])
   :meta {:request_id s/Str
          :duration s/Num}})

;; ---------------------------------------------------------------------------
;; Def syntax (schemallic.core/def) - Schema definitions (cases 1-4)
;; ---------------------------------------------------------------------------

;; Case 1: (def name schema)
(sc/def DefSyntaxBasic {:name s/Str :age s/Int})

;; Case 2: (def name "doc" schema)
(sc/def DefSyntaxDoc "A documented schema" {:name s/Str :age s/Int})

;; Case 3: (def ^{...} name schema)
(sc/def ^{:author "team-a" :version "2.0"} DefSyntaxMeta
  {:name s/Str :age s/Int})

;; Case 4: (def ^{...} name "doc" schema)
(sc/def ^{:author "team-b"} DefSyntaxDocMeta
  "Schema with both docstring and metadata"
  {:name s/Str :age s/Int})

;; ---------------------------------------------------------------------------
;; Def syntax (schemallic.core/def) - Validated variables (cases 5-8)
;; ---------------------------------------------------------------------------

;; Case 5: (def name :- schema value)
(sc/def DefSyntaxBasicVar :- s/Str "hello")

;; Case 6: (def name "doc" :- schema value)
(sc/def DefSyntaxDocVar "A documented var" :- s/Int 42)

;; Case 7: (def ^{...} name :- schema value)
(sc/def ^{:author "team-c"} DefSyntaxMetaVar :- s/Str "world")

;; Case 8: (def ^{...} name "doc" :- schema value)
(sc/def ^{:author "team-d"} DefSyntaxDocMetaVar
  "Both docstring and metadata"
  :- s/Num 3.14)

;; ---------------------------------------------------------------------------
;; Def syntax (schemallic.core/def) - Medium complex
;; ---------------------------------------------------------------------------

;; Nested map with docstring
(sc/def DefSyntaxNestedDoc
  "A user profile with nested address and contact information"
  {:name s/Str
   :address {:street s/Str
             :city s/Str}
   :contacts [{:type s/Keyword
               :value s/Str}]})

;; Schema with optional keys + docstring
(sc/def DefSyntaxOptDoc
  "User profile with optional contact fields"
  {:name s/Str
   :age s/Int
   (s/optional-key :email) s/Str
   (s/optional-key :phone) s/Str})

;; Validated var with conditional schema + metadata
(sc/def ^{:author "data-team" :version "1.0"} DefSyntaxConditionalMetaVar
  "API response with conditional data shape"
  :- {:status s/Int
      :data (s/conditional
             #(contains? % :users) {:users [{:name s/Str :age s/Int}]}
             #(contains? % :error) {:message s/Str :code s/Int})}
  {:status 200
   :data {:users [{:name "Alice" :age 30}]}})

;; Validated var with nested vector + docstring
(sc/def DefSyntaxNestedVectorDocVar
  "Order containing line items"
  :- {:order-id s/Str
      :items [{:product s/Str
               :quantity s/Int
               :price s/Num}]
      :total s/Num}
  {:order-id "ORD-001"
   :items [{:product "Widget" :quantity 2 :price 9.99}]
   :total 19.98})
