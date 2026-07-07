(ns schemallic.fixtures.models.malli
  (:require
   [schema.core :as s]
   [schemallic.fixtures.helpers.models :as h]))

;; Primitive types
(def PrimStr [:string])
(def PrimInt [:int])
(def PrimNum [:float])
(def PrimBool [:boolean])
(def PrimSymbol [:symbol])
(def PrimKeyword [:keyword])
(def PrimUuid [:uuid])
(def PrimAny [:any])

;; Basic predicates
(def PredPositiveInt
  [:fn pos?])

(def PredNonEmptyString
  [:fn #(> (count %) 0)])

(def PredLongString
  [:fn #(> (count %) 10)])

(def PredEvenNumber
  [:fn even?])

(def PredValidEmail
  [:fn #(re-matches #".*@.*\..*" %)])

;; Nested predicates
(def PredUser
  [:map
   [:age [:fn pos?]]
   [:name [:fn #(> (count %) 0)]]])

(def PredUserScores
  [:map
   [:age [:fn pos?]]
   [:scores [:vector [:fn pos?]]]])

(def PredCoordinate
  [:map
   [:x [:fn number?]]
   [:y [:fn number?]]
   [:z [:fn #(>= % 0)]]])

(def PredVectorOfBoundedInts
  [:vector [:fn #(<= % 100)]])

(def PredProduct
  [:map
   [:name [:fn string?]]
   [:price [:fn pos?]]
   [:category [:keyword]]
   [:tags [:set [:keyword]]]])

;; Complex predicates
(def PredUserProfile
  [:map
   [:user [:map
           [:age [:fn #(>= % 18)]]
           [:email [:fn #(re-matches #".*@.*\..*" %)]]
           [:scores [:vector [:fn #(and (>= % 0) (<= % 100))]]]]]
   [:meta [:map
           [:active [:fn boolean?]]
           [:created [:fn inst?]]]]])

(def PredGameCharacter
  [:map
   [:id [:fn uuid?]]
   [:stats [:map
            [:level [:fn pos?]]
            [:experience [:fn #(>= % 0)]]
            [:health [:fn #(and (>= % 0) (<= % 100))]]]]
   [:inventory [:map-of [:keyword] [:fn map?]]]])

(def PredApiEndpoint
  [:map
   [:path [:fn string?]]
   [:method [:fn #{:get :post :put :delete}]]
   [:handler [:fn fn?]]
   [:middleware [:vector [:fn fn?]]]
   [:auth [:fn boolean?]]])

(def PredOrderItem
  [:map
   [:product [:fn string?]]
   [:quantity [:fn pos?]]
   [:price [:fn pos?]]
   [:discount [:fn #(and (>= % 0) (<= % 1))]]])

(def PredComplexOrder
  [:map
   [:id [:fn string?]]
   [:customer [:map
               [:name [:fn #(> (count %) 0)]]
               [:email [:fn #(re-matches #".*@.*\..*" %)]]]]
   [:items [:vector [:fn map?]]]
   [:total [:fn pos?]]
   [:status [:fn #{:pending :processing :shipped :delivered}]]])

;; Basic cond-pre
(def CondPreIntOrC
  [:or [:int] [:map [:c [:boolean]]]])

(def CondPreAMapOrCMap
  [:or [:map [:a [:int]]] [:map [:c [:boolean]]]])

;; Nested cond-pre
(def CondPreIdk
  [:or [:int] [:string] [:boolean]])

(def CondPreUsername
  [:or [:string] [:map [:username [:string]] [:active [:boolean]]]])

(def CondPrePet
  [:or
   [:map [:cat [:map [:name [:string]] [:age [:int]]]]]
   [:map [:dog [:map [:name [:string]] [:breed [:string]]]]]
   [:map [:bird [:map [:species [:string]]]]]])

(def CondPreMixed
  [:or [:int]
   [:map [:user [:map [:id [:int]] [:name [:string]]]]]
   [:map [:config [:map [:enabled [:boolean]] [:level [:int]]]]]])

(def CondPreProfile
  [:or CondPreUsername
   [:map [:guest [:map [:nickname [:string]] [:active [:boolean]]]]]
   [:string]])

;; Complex cond-pre
(def CondPreUserSettings
  [:or
   [:map
    [:profile
     [:map
      [:username [:fn #(>= % 3)]]
      [:age [:fn #(>= % 13)]]
      [:emails [:vector [:fn #(re-matches #".*@.*\..*" %)]]]]]
    [:preferences
     [:map
      [:theme [:fn #{:dark :light}]]
      [:notifications [:fn boolean?]]]]]])

(def CondPreGameStats
  [:or
   [:map
    [:player
     [:map
      [:id [:fn uuid?]]
      [:level [:fn pos?]]
      [:achievements [:vector [:fn string?]]]]]
    [:inventory [:map-of [:keyword] [:fn map?]]]]])

(def CondPreApiRoute
  [:or
   [:map [:endpoint
          [:map [:url [:fn string?]]
           [:method [:fn #{:get :post :put :delete}]]
           [:handler [:fn fn?]]]]
    [:security
     [:map
      [:authenticated [:fn boolean?]]
      [:roles        [:vector [:keyword]]]]]]])

(def CondPreOrderEntry
  [:or
   [:map
    [:product [:map
               [:id [:fn string?]]
               [:price [:fn #(>= % 0)]]
               [:quantity [:fn pos?]]]]
    [:discount [:fn #(and (>= % 0) (<= % 0.5))]]
    [:tags [:vector [:fn string?]]]]])

(def CondPreTransactionRecord
  [:or
   [:map
    [:transaction [:map
                   [:id [:fn string?]]
                   [:amount [:fn pos?]]
                   [:currency [:fn #(re-matches #"[A-Z]{3}" %)]]
                   [:timestamp [:fn inst?]]]]
    [:status [:fn #{:pending :completed :failed}]]
    [:notes [:vector [:fn string?]]]]])

;; Basic optional-key
(def OptUser
  [:map
   [:name [:string]]
   [:age {:optional true} [:int]]
   [:email {:optional true} [:string]]])

(def OptProduct
  [:map
   [:id [:int]]
   [:name [:string]]
   [:description {:optional true} [:string]]
   [:price {:optional true} [:float]]
   [:tags {:optional true} [:set [:keyword]]]])

;; Nested optional-key
(def OptUserProfile
  [:map
   [:username [:string]]
   [:age {:optional true} [:int]]
   [:email {:optional true} [:string]]
   [:address {:optional true} [:map [:street [:string]] [:city [:string]] [:zip [:int]]]]])

(def OptApiEndpoint
  [:map
   [:path [:string]]
   [:method [:keyword]]
   [:handler [:fn fn?]]
   [:middleware {:optional true} [:vector [:fn fn?]]]
   [:auth {:optional true} [:boolean]]])

(def OptGameCharacter
  [:map
   [:id [:uuid]]
   [:stats [:map [:level [:int]] [:experience [:int]] [:health [:int]]]]
   [:inventory {:optional true} [:map-of [:keyword] [:fn map?]]]])

(def OptOrderItem
  [:map
   [:product [:string]]
   [:quantity [:int]]
   [:price [:float]]
   [:discount {:optional true} [:float]]
   [:tags {:optional true} [:vector [:fn string?]]]
   [:metadata
    {:optional true}
    [:map
     [:created_at inst?]
     [:updated_at inst?]
     [:notes {:optional true} [:vector [:string]]]]]])

;; Complex optional-key
(def OptUserSettings
  [:map
   [:preferences
    {:optional true}
    [:map
     [:theme [:enum :dark :light :auto]]
     [:notifications {:optional true} [:boolean]]
     [:languages {:optional true} [:vector [:string]]]
     [:privacy {:optional true} [:map [:share-email [:boolean]] [:share-phone [:boolean]]]]]]
   [:email {:optional true} [:string]]
   [:metadata
    {:optional true}
    [:map [:created-at inst?] [:updated-at inst?]]]
   [:history
    {:optional true}
    [:vector
     [:map
      [:login-at inst?]
      [:ip {:optional true} [:string]]
      [:actions {:optional true} [:vector [:string]]]]]]
   [:age {:optional true} [:int]]
   [:username [:string]]
   [:phone {:optional true} [:string]]
   [:roles {:optional true} [:vector [:enum :admin :user :guest]]]
   [:friends
    {:optional true}
    [:vector
     [:map
      [:username [:string]]
      [:age {:optional true} [:int]]
      [:email {:optional true} [:string]]
      [:address {:optional true} [:map [:street [:string]] [:city [:string]] [:zip [:int]]]]]]]])

(def OptApiRoute
  [:map
   [:endpoint
    [:map [:url [:string]] [:method [:enum :get :delete :post :put]] [:handler [:fn fn?]]]]
   [:security
    {:optional true}
    [:map
     [:authenticated [:boolean]]
     [:roles {:optional true} [:vector [:keyword]]]
     [:oauth {:optional true} [:map [:provider [:string]] [:token [:string]]]]]]
   [:rate-limit
    {:optional true}
    [:map
     [:requests [:int]]
     [:per-seconds [:int]]
     [:burst {:optional true} [:int]]
     [:whitelist {:optional true} [:vector [:keyword]]]]]
   [:tags {:optional true} [:vector [:string]]]])

(def OptGameCharacterSetttings
  [:map
   [:id [:fn uuid?]]
   [:stats
    [:map
     [:level [:int]]
     [:experience [:int]]
     [:health [:int]]
     [:mana {:optional true} [:int]]
     [:stamina {:optional true} [:int]]
     [:buffs {:optional true} [:vector [:symbol]]]]]
   [:inventory {:optional true} [:map-of [:keyword] [:fn map?]]]
   [:skills {:optional true} [:map-of [:keyword] [:map [:level [:int]] [:cooldown [:float]]]]]
   [:status-effects {:optional true} [:vector [:keyword]]]
   [:party {:optional true} [:vector [:enum :ally :neutral :enemy]]]
   [:alignment {:optional true} [:enum :neutral :good :evil]]
   [:achievements
    {:optional true}
    [:vector
     [:map [:title [:string]] [:date inst?] [:rewards {:optional true} [:vector [:string]]]]]]])

(def OptOrderEntry
  [:map
   [:product
    [:map
     [:id [:string]]
     [:price [:float]]
     [:quantity [:int]]
     [:variant {:optional true} [:string]]
     [:total-units {:optional true} [:int]]]]
   [:discount {:optional true} [:float]]
   [:tags {:optional true} [:vector [:fn string?]]]
   [:promotion
    {:optional true}
    [:map
     [:code [:string]]
     [:expires inst?]
     [:type {:optional true} [:enum :flash :seasonal :loyalty]]]]
   [:metadata
    {:optional true}
    [:map
     [:created_at inst?]
     [:updated_at inst?]
     [:notes {:optional true} [:vector [:string]]]
     [:extra
      {:optional true}
      [:map [:gift-wrapped [:boolean]] [:coupon [:string]] [:promos {:optional true} [:vector [:keyword]]]]]]]])

;; Literal schemas
(def LitString [:= "exact-match"])
(def LitNumber [:= 42])
(def LitBoolean [:= true])
(def LitKeyword [:= :specific])
(def LitSymbol [:= 'exact-symbol])
(def LitUuid [:= #uuid "550e8400-e29b-41d4-a716-446655440000"])
(def LitInst [:= #inst "2024-01-15T10:30:00Z"])
(def LitInstDate [:= #inst "2024-12-25"])
(def LitInstDateTime [:= #inst "2023-06-15T14:45:30.123Z"])
(def LitNil [:nil])
(def LitVector [:fn #(= % [1 2 3])])
(def LitSet [:fn #(= % #{:a :b :c})])
(def LitMap [:fn #(= % {:key "value" :num 42})])
(def LitEmptyVector [:fn #(= % [])])
(def LitEmptySet [:fn #(= % #{})])
(def LitEmptyMap [:fn #(= % {})])

;; Mixed literals
(def LitMixedMap [:fn #(= % {:name "John" :age s/Int :active true :role :admin})])
(def LitMixedVector [:fn #(= % [1 s/Str :world true])])
(def LitMixedSet [:fn #(= % #{:admin s/Keyword :guest})])
(def LitMixedTuple [:fn #(= % ["user" 42 s/Bool])])
(def LitMixedNested [:fn #(= % {:user {:name "Alice" :age s/Int}
                                :settings {:theme :dark :notifications true}
                                :tags #{:admin :editor}})])

;; Nested literals
(def LitConfig [:fn #(= % {:config {:env "prod" :debug false}
                           :ports [8080 8443]
                           :features #{:auth :logging}})])

(def LitDbConnection [:fn #(= % {:driver "postgresql"
                                 :config {:host "localhost"
                                          :port 5432
                                          :ssl_mode "require"
                                          :pool_settings {:min_size 2
                                                          :max_size 10
                                                          :timeout 30}}
                                 :credentials {:username "app_user"
                                               :password_env "DB_PASSWORD"
                                               :cert_path "/etc/ssl/client.pem"}
                                 :features ["connection_pooling" "ssl_encryption" "query_logging"]})])

(def LitJsonLike [:fn #(= % {:$schema "https://json-schema.org/draft/2020-12/schema"
                             :$id #uuid "34432ab1-37d7-44e3-a2e6-1d3664d795ec"
                             :$date #inst "2023-01-01"
                             :type "object"
                             :required ["id" "name"]
                             :properties
                             {"id"    {"type" "string"}
                              "name"  {"type" "string"}}
                             :additionalProperties false})])

;; Definite basic
(def DefUserRole
  [:map
   [:type [:= :user]]
   [:role [:= :admin]]
   [:name [:= "bob"]]
   [:active [:= true]]
   [:permissions [:= #{:read :write :delete}]]])

(def DefApiConfig
  [:map
   [:service [:= "auth-service"]]
   [:version [:= "v2.1.0"]]
   [:port [:= 8080]]
   [:ssl_enabled [:= true]]
   [:endpoints [:= "0"]]
   [:timeout_ms [:= 5000]]])

(def DefDatabaseConnection
  [:map
   [:driver [:= :postgresql]]
   [:host [:= "0.0.0.0"]]
   [:port [:= 5432]]
   [:database [:= "xtdb"]]
   [:ssl_mode [:= :require]]
   [:pool_size [:= 10]]
   [:connection_timeout [:= 30]]])

(def DefGameSettings
  [:map
   [:game_mode [:= :battle_royale]]
   [:max_players [:= 100]]
   [:map_name [:= "Kings Canyon"]]
   [:round_time [:= 1800]]
   [:friendly_fire [:= false]]
   [:respawn_enabled [:= true]]
   [:server_region [:= "east-us"]]])

(def DefPaymentMethod
  [:map
   [:provider [:= "stripe"]]
   [:currency [:= "USD"]]
   [:fee_percentage [:= 2.9]]
   [:supported_cards [:= ["visa" "mastercard" "amex"]]]
   [:webhook_url [:= "https://payments.com/webhook"]]
   [:test_mode [:= false]]])

;; Definite nested
(def DefDockerConfig
  [:map
   [:image [:= "nginx:1.21-alpine"]]
   [:ports [:= ["80:8080" "443:8443"]]]
   [:environment [:map
                  [:NODE_ENV [:= "production"]]
                  [:API_KEY [:= "sk-prod-abc123"]]
                  [:DEBUG [:= false]]
                  [:MAX_CONNECTIONS [:= 1000]]]]
   [:volumes [:= ["/app/data:/data" "/app/logs:/var/log"]]]
   [:networks [:= ["backend" "frontend"]]]
   [:restart_policy [:= "unless-stopped"]]
   [:healthcheck [:map
                  [:test [:= ["CMD" "curl" "-f" "http://localhost/health"]]]
                  [:interval [:= 30]]
                  [:timeout [:= 10]]
                  [:retries [:= 3]]]]])

(def DefCloudFunction
  [:map
   [:name [:= "process-orders"]]
   [:runtime [:= "nodejs18"]]
   [:memory [:= 512]]
   [:timeout [:= 300]]
   [:triggers [:map
               [:http [:map
                       [:methods [:= ["POST" "PUT"]]]
                       [:cors [:= true]]
                       [:auth_required [:= false]]]]
               [:pubsub [:map
                         [:topic [:= "order-events"]]
                         [:filter [:= "eventType = 'ORDER_CREATED'"]]]]]]
   [:env_vars [:map
               [:DATABASE_URL [:= "postgres://prod.db:5432/orders"]]
               [:REDIS_HOST [:= "cache.prod"]]
               [:LOG_LEVEL [:= "info"]]]]
   [:vpc_config [:map
                 [:subnet_ids [:= ["subnet-abc123" "subnet-def456"]]]
                 [:security_group_ids [:= ["sg-789xyz"]]]]]])

(def DefKubernetesDeployment
  [:map
   [:apiVersion [:= "apps/v1"]]
   [:kind [:= "Deployment"]]
   [:metadata
    [:map
     [:name [:= "user-api"]]
     [:namespace [:= "production"]]
     [:labels [:map [:app [:= "user-api"]] [:version [:= "v2.1.0"]] [:tier [:= "backend"]]]]]]
   [:spec
    [:map
     [:replicas [:= 3]]
     [:selector [:map [:matchLabels [:map [:app [:= "user-api"]]]]]]
     [:template
      [:map
       [:metadata [:map [:labels [:map [:app [:= "user-api"]]]]]]
       [:spec
        [:map
         [:containers
          [:vector
           [:map
            [:name [:= "api"]]
            [:image [:= "user-api:2.1.0"]]
            [:ports [:vector [:map [:containerPort [:= 8080]]]]]
            [:env
             [:tuple
              [:map [:name [:= "DB_HOST"]] [:value [:= "postgres.prod"]]]
              [:map [:name [:= "DB_PORT"]] [:value [:= "5432"]]]]]]]]
         [:imagePullSecrets [:vector [:map [:name [:= "registry-secret"]]]]]]]]]]]])

;; Function predicates
(def FnCustom [:fn h/custom-string-fn])
(def FnNumber [:fn pos?])
(def FnCollection [:fn coll?])

;; Basic constrained
(def ConstPositiveInt
  [:and [:int] [:fn pos?]])

(def ConstNonEmptyString
  [:and [:string] [:fn #(> (count %) 0)]])

(def ConstLongString
  [:and [:string] [:fn #(> (count %) 10)]])

(def ConstMaybeString
  [:and [:maybe [:string]] [:fn #(or (nil? %) (> (count %) 2))]])

;; Nested constrained
(def ConstVectorOfPosInts
  [:vector [:and [:int] [:fn pos?]]])

(def ConstStrictIncreasingVector
  [:and [:vector [:int]] [:fn #(apply < %)]])

(def ConstCoordinate
  [:and [:map {:closed true} [:x [:int]] [:y [:int]]]
   [:fn (fn [{:keys [x y]}] (< x y))]])

(def ConstUserWithMinAge
  [:map [:age [:and [:int] [:fn #(>= % 18)]]] [:name [:string]]])

(def ConstCoordinateContainer
  [:map [:coords ConstCoordinate] [:label [:string]]])

(def ConstUserScores
  [:map
   [:user
    [:map
     [:age [:and [:int] [:fn #(>= % 18)]]]
     [:scores [:vector [:and [:int] [:fn pos?]]]]]]
   [:meta [:map [:active [:boolean]]]]])

(def ConstUserNickname
  [:map [:nickname [:and [:maybe [:string]] [:fn #(or (nil? %) (> (count %) 3))]]]])

(def ConstVectorOfBoundedInts
  [:vector [:and [:int] [:fn #(<= % 100)]]])

(def ConstOptionalProfile
  [:map
   [:user
    [:maybe
     [:and
      [:map {:closed true}
       [:age [:and [:int] [:fn #(>= % 18)]]]
       [:scores [:vector [:and [:int] [:fn pos?]]]]]
      [:fn #(> (count (:scores %)) 0)]]]]
   [:meta
    [:map
     [:active [:boolean]]]]])

(def ConstProfileWithTuples
  [:map
   [:user
    [:maybe
     [:and
      [:map {:closed true}
       [:age [:and [:int] [:fn #(>= % 18)]]]
       [:scores ConstVectorOfBoundedInts]]
      [:fn #(> (count (:scores %)) 0)]]]]
   [:meta [:map [:active [:boolean]]]]])

;; Basic schemas
(def PredVal [:fn even?])
(def CondPreVal [:or [:int]])
(def ConstrainedVal [:and [:int] [:fn even?]])
(def EqVal [:= "hello"])
(def EnumVal [:enum :c :b :a])
(def MaybeVal [:maybe [:string]])
(def ConditionalVal [:or [:string] [:int]])
(def FnVal [:fn fn?])
(def RegexVal [:re #"[a-z]+"])
(def SetVal [:set [:string]])
(def NestedSetVal [:set [:tuple [:int] [:boolean]]])
(def VectorVal [:vector [:string]])
(def NestedVectorVal [:vector [:tuple [:boolean] [:string]]])
(def TupleVal [:tuple [:string] [:int] [:boolean]])
(def NestedTupleVal [:tuple [:tuple [:string] [:int]] [:tuple [:boolean] [:string] [:int]]])
(def MapOfVal [:map-of [:keyword] [:string]])
(def NestedMapOfVal [:map-of [:keyword] [:map-of [:keyword] [:string]]])
(def MapVal [:map [:name [:string]] [:age [:int]]])
(def NestedMapVal [:map [:user [:map [:name [:string]] [:age [:int]]]] [:active [:boolean]]])

;; Nested schemas
(def PersonAge
  [:or [:enum :child :teen] [:enum :adult :senior]])

(def Animal
  [:map
   [:type [:enum :dog :cat :bird]]
   [:name [:string]]
   [:age [:maybe [:int]]]
   [:owner [:maybe [:map [:name [:string]] [:phone [:string]]]]]])

(def Employee
  [:map
   [:id [:uuid]]
   [:personal [:map
               [:name [:string]]
               [:email [:string]]
               [:address [:map
                          [:street [:string]]
                          [:city [:string]]
                          [:zipcode [:re #"\d{5}"]]]]]]
   [:role [:enum :manager :developer :designer]]
   [:skills [:set [:keyword]]]
   [:salary [:float]]])

(def OrderItem
  [:tuple [:string] [:int] [:float]])

(def Order
  [:map
   [:id [:string]]
   [:customer [:map [:name [:string]] [:tier [:enum :bronze :silver :gold]]]]
   [:items [:vector [:tuple [:string] [:int] [:float]]]]
   [:shipping [:maybe [:map
                       [:method [:enum :standard :express]]
                       [:address [:string]]]]]
   [:total [:float]]])

(def Project
  [:map
   [:name [:string]]
   [:type [:or
           [:map [:framework [:enum :react :vue :angular]]
            [:backend [:maybe [:enum :node :python :java]]]]
           [:map [:platform [:enum :ios :android :crossplatform]]
            [:language [:enum :swift :kotlin :dart]]]]]
   [:team [:set [:string]]]
   [:deadline [:maybe inst?]]])

(def Grade
  [:or [:float] [:enum "A" "B" "C" "D" "F"]])

(def Course
  [:map
   [:code [:string]]
   [:title [:string]]
   [:credits [:int]]
   [:instructor [:maybe [:string]]]])

(def Student
  [:map
   [:id [:int]]
   [:info [:map
           [:name [:string]]
           [:email [:re #".*@.*\..*"]]
           [:year [:enum 1 2 3 4]]]]
   [:courses [:map-of [:string]
              [:map
               [:code [:string]]
               [:title [:string]]
               [:credits [:int]]
               [:instructor [:maybe [:string]]]]]]
   [:grades [:map-of [:string] Grade]]
   [:gpa [:maybe [:float]]]])

;; Function complex
(def ConfigValidator
  [:map
   [:service_name [:= 'user-service]]
   [:port [:fn pos-int?]]
   [:db_config [:maybe [:map
                        [:host [:string]]
                        [:port [:= 5432]]
                        [:ssl [:or [:= :required] [:= :disabled]]]]]]
   [:auth_fn [:maybe [:fn h/valid-auth-fn?]]]
   [:log_level [:enum :debug :info :warn :error]]])

(def UserProfile
  [:map
   [:id [:uuid]]
   [:username [:fn h/username-valid?]]
   [:status [:enum 'active]]
   [:permissions [:set [:enum :read :write :admin]]]
   [:metadata
    [:maybe [:map-of [:keyword]
             [:fn h/metadata-value-valid?]]]]
   [:created_at inst?]
   [:validator_fn [:maybe [:fn fn?]]]])

(def APIEndpoint
  [:map
   [:path [:string]]
   [:method [:= 'POST]]
   [:handler [:fn fn?]]
   [:middleware [:vector [:maybe [:fn fn?]]]]
   [:validation [:map
                 [:params
                  [:maybe
                   [:map-of [:keyword] [:fn h/params-value-valid?]]]]
                 [:response_validator
                  [:maybe [:fn h/response-validator?]]]]]
   [:auth [:fn h/auth-valid?]]])

(def GameEntity
  [:map
   [:entity_type [:enum 'player 'npc 'item 'terrain]]
   [:id [:uuid]]
   [:position [:map
               [:x [:fn number?]]
               [:y [:fn number?]]
               [:z [:maybe [:fn number?]]]]]
   [:properties
    [:map-of [:keyword] [:fn h/property-value-valid?]]]
   [:behavior [:maybe [:map
                       [:ai_fn [:maybe [:fn fn?]]]
                       [:trigger_condition [:= 'on_interaction]]
                       [:state [:fn h/behavior-state-valid?]]]]]
   [:metadata [:maybe [:map
                       [:creator [:= 'system]]
                       [:version [:fn h/version-string?]]
                       [:tags [:set [:symbol]]]]]]])

(def WorkflowStep
  [:map
   [:step_id [:symbol]]
   [:type [:enum 'transform 'validate 'aggregate]]
   [:function [:fn h/function-valid?]]
   [:inputs
    [:vector [:maybe
              [:map-of [:keyword] [:fn h/input-value-valid?]]]]]
   [:output_validator [:maybe [:fn h/arity-1-fn?]]]
   [:error_handler [:= 'default]]])

;; Medium complex
(def Product
  [:map
   [:sku [:= "PROD-001"]]
   [:name [:string]]
   [:category [:enum :electronics :clothing :books :home]]
   [:price [:float]]
   [:availability [:or
                   [:map [:in_stock [:int]]
                    [:warehouse [:enum :east :west :central]]]
                   [:= :out_of_stock]]]
   [:tags [:set [:keyword]]]
   [:metadata [:map
               [:created inst?]
               [:updated [:maybe inst?]]
               [:image_pattern [:re #"^https://.*\.(jpg|png)$"]]]]])

(def APIConfig
  [:map
   [:service_name [:= "user-service"]]
   [:version [:re #"v\d+\.\d+\.\d+"]]
   [:endpoints [:map-of [:keyword]
                [:map
                 [:method [:enum :GET :POST :PUT :DELETE]]
                 [:path [:string]]
                 [:auth_required [:boolean]]
                 [:rate_limit [:maybe [:int]]]
                 [:validator_fn [:maybe [:fn fn?]]]]]]
   [:databases [:vector
                [:or
                 [:map [:host [:string]]
                  [:port [:= 5432]]
                  [:ssl_mode [:enum :require :prefer :disable]]]
                 [:map [:host [:string]]
                  [:port [:= 6379]]
                  [:cluster [:boolean]]]]]]
   [:features [:set [:enum :logging :metrics :tracing :caching]]]
   [:environment [:= :production]]])

(def Post
  [:map
   [:id [:uuid]]
   [:author [:map
             [:username [:re #"^[a-zA-Z0-9_]{3,20}$"]]
             [:display_name [:string]]
             [:verified [:boolean]]
             [:follower_count [:int]]]]
   [:content [:map
              [:text [:string]]
              [:mentions [:vector [:re #"^@[a-zA-Z0-9_]+$"]]]
              [:hashtags [:set [:keyword]]]
              [:media [:maybe [:vector
                               [:or
                                [:map [:url [:re #"^https://.*\.(jpg|png|gif)$"]]
                                 [:alt_text [:maybe [:string]]]
                                 [:dimensions [:map [:width [:int]] [:height [:int]]]]]
                                [:map [:url [:re #"^https://.*\.(mp4|webm)$"]]
                                 [:duration [:float]]
                                 [:thumbnail [:re #"^https://.*\.jpg$"]]]]]]]]]
   [:engagement [:map
                 [:likes [:int]]
                 [:shares [:int]]
                 [:comments_enabled [:boolean]]]]
   [:visibility [:enum :public :followers :private]]
   [:created_at inst?]
   [:expires_at [:maybe inst?]]])

(def Leaderboard
  [:map
   [:game_id [:= "BATTLE_ROYALE_2024"]]
   [:season [:int]]
   [:entries [:vector
              [:map
               [:player [:map
                         [:id [:uuid]]
                         [:username [:re #"^[A-Za-z0-9_-]{3,16}$"]]
                         [:rank_tier [:enum :bronze :silver :gold :platinum :diamond]]]]
               [:stats [:map
                        [:matches_played [:int]]
                        [:wins [:int]]
                        [:kills [:int]]
                        [:score_breakdown [:map-of [:enum :placement :eliminations :survival_time] [:int]]]]]
               [:achievements [:set [:enum :first_win :hundred_kills :survivor :champion]]]
               [:rating [:or
                         [:map [:value [:int]]
                          [:confidence [:float]]
                          [:tier [:= :master]]]
                         [:int]]]
               [:last_active inst?]]]]
   [:metadata [:map
               [:updated_at inst?]
               [:version [:re #"^\d+\.\d+$"]]
               [:region [:enum :na :eu :asia :oce]]
               [:mode [:enum :solo :duo :squad]]]]])

(def IoTDevice
  [:map
   [:device_id [:uuid]]
   [:model [:= "SENSOR_PRO_V3"]]
   [:firmware [:re #"^\d+\.\d+\.\d+$"]]
   [:location [:map
               [:building [:string]]
               [:floor [:int]]
               [:coordinates [:map [:lat [:float]] [:lng [:float]]]]
               [:zone [:enum :office :warehouse :lobby :parking]]]]
   [:sensors [:map-of [:keyword]
              [:or
               [:map [:unit [:= :celsius]]
                [:range [:map [:min [:= -40]] [:max [:= 85]]]]
                [:precision [:float]]]
               [:map [:unit [:= :percent]]
                [:calibration_date inst?]]
               [:map [:sensitivity [:enum :low :medium :high]]
                [:detection_range [:int]]]]]]
   [:network [:map
              [:protocol [:enum :wifi :ethernet :lora]]
              [:security [:map
                          [:encryption [:= :aes256]]
                          [:certificate [:re #"^-----BEGIN CERTIFICATE-----.*"]]]]]]
   [:status [:or
             [:map [:uptime [:int]]
              [:last_heartbeat inst?]]
             [:map [:reason [:string]]
              [:scheduled_return inst?]]
             [:= :connection_lost]]]])

;; Ultra complex
(def CharacterProfile
  [:map
   [:username [:string]]
   [:level [:int]]
   [:class [:enum :warrior :mage :archer :rogue]]])

(def MageStats
  [:map
   [:intelligence [:int]]
   [:mana [:int]]
   [:spells [:set [:enum :fireball :heal :teleport]]]])

(def WarriorStats
  [:map
   [:strength [:int]]
   [:armor [:int]]
   [:weapons [:vector [:string]]]])

(def CharacterStats
  [:or MageStats WarriorStats])

(def WeaponSpec
  [:map
   [:name [:string]]
   [:damage [:int]]
   [:enchantments [:set [:keyword]]]])

(def PotionSpec
  [:maybe [:map
           [:effect [:string]]
           [:duration [:int]]]])

(def InventorySpec
  [:map-of [:keyword]
   [:or WeaponSpec PotionSpec]])

(def GuildMemberSpec
  [:map
   [:role [:enum :leader :officer :member]]
   [:joined inst?]])

(def GuildSpec
  [:map
   [:name [:string]]
   [:members [:map-of [:string] GuildMemberSpec]]])

(def GameCharacter
  [:map
   [:id [:uuid]]
   [:profile CharacterProfile]
   [:stats CharacterStats]
   [:inventory InventorySpec]
   [:guild [:maybe GuildSpec]]])

(def CompanyHeadquarters
  [:map
   [:address [:map
              [:street [:string]]
              [:city [:string]]
              [:country [:enum "US" "UK" "DE" "JP"]]]]
   [:contacts [:map-of [:enum :phone :email :fax] [:string]]]])

(def CompanyDepartments
  [:map-of [:string]
   [:map
    [:manager [:map
               [:id [:uuid]]
               [:profile [:map
                          [:name [:string]]
                          [:credentials [:set [:keyword]]]]]]]
    [:employees [:vector
                 [:map
                  [:id [:uuid]]
                  [:role [:or
                          [:map [:skills [:set [:keyword]]]
                           [:projects [:vector [:maybe [:string]]]]]
                          [:map [:territory [:enum :north :south :east :west]]
                           [:clients [:map-of [:string]
                                      [:maybe [:map
                                               [:industry [:string]]
                                               [:revenue [:float]]]]]]]]]
                  [:compensation [:or
                                  [:float]
                                  [:map [:base [:float]]
                                   [:bonus [:maybe [:float]]]
                                   [:equity [:set [:keyword]]]]]]]]]]])

(def CompanyFinancials
  [:map
   [:quarters [:map-of [:int]
               [:map
                [:revenue [:float]]
                [:expenses [:map-of [:keyword] [:float]]]
                [:investments [:vector
                               [:or
                                [:map [:symbol [:string]]
                                 [:shares [:int]]]
                                [:map [:issuer [:string]]
                                 [:maturity inst?]]]]]]]]
   [:audits [:map-of inst?
             [:maybe [:map
                      [:firm [:string]]
                      [:findings [:vector [:string]]]]]]]])

(def Company
  [:map
   [:headquarters CompanyHeadquarters]
   [:departments CompanyDepartments]
   [:financial CompanyFinancials]])

(def ExperimentMetadata
  [:map
   [:title [:string]]
   [:researchers [:vector
                  [:map
                   [:name [:string]]
                   [:institution [:string]]
                   [:credentials [:set [:enum :phd :masters :postdoc]]]]]]
   [:funding [:maybe [:map
                      [:source [:enum :government :private :university]]
                      [:amount [:float]]]]]])

(def EquipmentSpec
  [:or
   [:map
    [:category [:keyword]]
    [:precision [:float]]
    [:calibration inst?]]
   [:map
    [:category [:keyword]]
    [:specs [:map
             [:cpu [:string]]
             [:memory [:int]]
             [:storage [:int]]]]]])

(def ProcedureSpec
  [:or
   [:string]
   [:map
    [:steps [:vector [:string]]]
    [:parameters [:map-of [:keyword]
                  [:or [:float] [:string] [:vector [:float]]]]]]])

(def PhaseSpec
  [:map
   [:name [:string]]
   [:duration [:int]]
   [:equipment [:map-of [:keyword] EquipmentSpec]]
   [:procedures [:vector ProcedureSpec]]])

(def MethodologySpec
  [:map
   [:phases [:vector PhaseSpec]]
   [:controls [:maybe [:map-of [:string]
                       [:map
                        [:variables [:set [:keyword]]]]]]]])

(def DatasetSpec
  [:map
   [:format [:enum :csv :json :xml]]
   [:size [:int]]
   [:analysis [:maybe [:map
                       [:method [:string]]
                       [:confidence [:float]]
                       [:p_value [:maybe [:float]]]]]]])

(def ResultsSpec
  [:map-of [:string]
   [:map
    [:datasets [:vector DatasetSpec]]
    [:visualizations [:maybe [:map-of [:keyword]
                              [:map
                               [:type [:enum :chart :graph :heatmap]]
                               [:data_points [:int]]]]]]]])

(def Experiment
  [:map
   [:id [:string]]
   [:metadata ExperimentMetadata]
   [:methodology MethodologySpec]
   [:results ResultsSpec]])

;; Closed schemas
(def ClosedUser
  [:map {:closed true}
   [:name [:string]]
   [:age [:int]]])

(def ClosedCompany
  [:map {:closed true}
   [:name [:string]]
   [:employees [:vector [:map [:id [:int]] [:name [:string]] [:role [:keyword]]]]]
   [:headquarters [:map [:city [:string]] [:country [:string]]]]])

(def ClosedConfig
  [:map {:closed true}
   [:database [:map [:host [:string]] [:port [:int]]]]
   [:api [:map [:version [:string]] [:timeout [:int]]]]
   [:features [:set [:keyword]]]])

;; Open schemas
(def OpenUser
  [:map {:closed false}
   [:name [:string]]
   [:age [:int]]])

(def OpenProject
  [:map {:closed false}
   [:id [:int]]
   [:name [:string]]
   [:team [:map [:lead [:string]] [:members [:vector [:string]]]]]])

(def OpenOrder
  [:map {:closed false}
   [:order_id [:string]]
   [:customer [:map [:name [:string]]]]
   [:items [:vector [:map [:product [:string]] [:price [:float]]]]]])

;; Meta schema schemas
(def MetaSchemaProfile
  [:map {:doc "User profile without a docstring in def"}
   [:username [:string]]
   [:age [:int]]
   [:active [:boolean]]])

(def MetaSchemaProduct
  [:map {:doc "Product schema with category validation"
         :version "1.0"
         :author "product-team"}
   [:name [:string]]
   [:category [:enum :books :clothing :electronics]]
   [:price [:float]]
   [:discount [:maybe [:float]]]])

(def MetaSchemaApiResponse
  [:map {:doc "Standard API response format"
         :examples [{:status 200 :success true :data {:users []}}]
         :version "2.1"}
   [:status [:int]]
   [:success [:boolean]]
   [:data [:any]]
   [:errors [:maybe [:vector [:string]]]]
   [:meta [:map [:request_id [:string]] [:duration [:float]]]]])

;; Meta vars schemas
(def MetaVarProfile
  [:map
   [:username [:string]]
   [:age [:int]]
   [:active [:boolean]]])

(def MetaVarUser
  [:map
   [:id [:uuid]]
   [:credentials [:map [:username [:string]] [:password-hash [:string]]]]
   [:profile [:map [:name [:string]] [:email [:string]]]]
   [:roles [:set [:enum :admin :user :guest]]]])

(def MetaVarTransaction
  [:map
   [:id [:string]]
   [:amount [:float]]
   [:currency [:enum "EUR" "GBP" "USD"]]
   [:timestamp inst?]
   [:parties [:map [:sender [:string]] [:receiver [:string]]]]])

;; Meta mixed schemas
(def MetaMixedProfile
  [:map {:doc "User profile without a docstring in def"}
   [:username [:string]]
   [:age [:int]]
   [:active [:boolean]]])

(def MetaMixedOrder
  [:map {:doc "Complete order schema with customer and items"
         :examples [{:order_id "ORD-001" :total 99.99}]
         :validation-notes "Ensure total matches sum of item prices"}
   [:order_id [:string]]
   [:customer [:map [:name [:string]] [:email [:string]]]]
   [:items [:vector [:map [:product [:string]] [:quantity [:int]] [:price [:float]]]]]
   [:status [:enum :processing :pending :delivered :shipped]]
   [:total [:float]]])

(def MetaMixedNotification
  [:map {:doc "Notification system message schema"
         :schema-version "3.2"
         :backwards-compatible ["3.0" "3.1"]
         :migration-notes "Added delivery_status field in v3.2"}
   [:id [:uuid]]
   [:type [:enum :email :push :webhook :sms]]
   [:recipient [:string]]
   [:content [:map [:subject [:string]] [:body [:string]]]]
   [:priority [:enum :urgent :normal :high :low]]
   [:scheduled_at [:maybe inst?]]
   [:delivery_status [:enum :delivered :sent :queued :failed]]])

;; Comm schemas
(def CommProfile
  [:map
   [:username [:string]]
   [:age [:int]]
   [:active [:boolean]]])

(def CommProduct
  [:map
   [:name [:string]]
   [:category [:enum :books :clothing :electronics]]
   [:price [:float]] [:discount [:maybe [:float]]]])

(def CommEvent
  [:map
   [:id [:uuid]]
   [:type [:enum :logout :purchase :login :error]]
   [:timestamp inst?]
   [:data [:or [:map [:amount [:float]] [:item [:string]]] [:map [:message [:string]] [:code [:int]]]]]])

(def CommTask
  [:map
   [:title [:and [:string] [:fn h/longer-than-3?]]]
   [:priority [:enum :medium :high :low]]
   [:completed [:boolean]]
   [:tags [:set [:keyword]]]])

(def CommApiResponse
  [:map
   [:status [:int]]
   [:success [:boolean]]
   [:data [:any]]
   [:errors [:maybe [:vector [:string]]]]
   [:meta [:map [:request_id [:string]] [:duration [:float]]]]])
