(ns schemallic.fixtures.models.malli
  (:require
   [schemallic.core :as s]
   [schemallic.fixtures.helpers.models :as h]))

;; Primitive types
(def PrimStr [:string])
(def PrimInt [:int])
(def PrimNum [:number])
(def PrimBool [:boolean])
(def PrimSymbol [:symbol])
(def PrimKeyword [:keyword])
(def PrimUuid [:uuid])
(def PrimInst [:inst])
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
  [:map {:closed true}
   [:id [:int]]
   [:age [:fn pos?]]
   [:name [:fn #(> (count %) 0)]]])

(def PredUserScores
  [:map {:closed true}
   [:age [:fn pos?]]
   [:scores [:vector [:fn pos?]]]])

(def PredCoordinate
  [:map {:closed true}
   [:x [:fn number?]]
   [:y [:fn number?]]
   [:z [:fn #(>= % 0)]]])

(def PredVectorOfBoundedInts
  [:vector [:fn #(<= % 100)]])

(def PredProduct
  [:map {:closed true}
   [:name [:fn string?]]
   [:price [:fn pos?]]
   [:category [:keyword]]
   [:tags [:set [:keyword]]]])

;; Complex predicates
(def PredUserProfile
  [:map {:closed true}
   [:user [:map {:closed true}
           [:age [:fn #(>= % 18)]]
           [:email [:fn #(re-matches #".*@.*\..*" %)]]
           [:scores [:vector [:fn #(and (>= % 0) (<= % 100))]]]]]
   [:meta [:map {:closed true}
           [:active [:fn boolean?]]
           [:created [:inst]]]]])

(def PredGameCharacter
  [:map {:closed true}
   [:id [:fn uuid?]]
   [:stats [:map {:closed true}
            [:level [:fn pos?]]
            [:experience [:fn #(>= % 0)]]
            [:health [:fn #(and (>= % 0) (<= % 100))]]]]
   [:inventory [:map-of [:keyword] [:fn map?]]]])

(def PredApiEndpoint
  [:map {:closed true}
   [:path [:fn string?]]
   [:method [:fn #{:get :post :put :delete}]]
   [:handler [:fn fn?]]
   [:middleware [:vector [:fn fn?]]]
   [:auth [:fn boolean?]]])

(def PredOrderItem
  [:map {:closed true}
   [:product [:fn string?]]
   [:quantity [:fn pos?]]
   [:price [:fn pos?]]
   [:discount [:fn #(and (>= % 0) (<= % 1))]]])

(def PredComplexOrder
  [:map {:closed true}
   [:id [:fn string?]]
   [:customer [:map {:closed true}
               [:name [:fn #(> (count %) 0)]]
               [:email [:fn #(re-matches #".*@.*\..*" %)]]]]
   [:items [:vector [:fn map?]]]
   [:total [:fn pos?]]
   [:status [:fn #{:pending :processing :shipped :delivered}]]])

;; Basic cond-pre
(def CondPreIntOrC
  [:or [:and [:fn integer?] [:int]]
   [:and [:fn #(contains? % :c)] [:map {:closed true} [:c [:boolean]]]]])

(def CondPreAMapOrCMap
  [:or [:and [:fn #(contains? % :a)] [:map {:closed true} [:a [:int]]]]
   [:and [:fn #(contains? % :c)] [:map {:closed true} [:c [:boolean]]]]])

;; Nested cond-pre
(def CondPreIdk
  [:or [:and [:fn integer?] [:int]] [:and [:fn string?] [:string]] [:and [:fn boolean?] [:boolean]]])

(def CondPreUsername
  [:or [:and [:fn string?] [:string]]
   [:and [:fn #(contains? % :username)] [:map {:closed true} [:username [:string]] [:active [:boolean]]]]])

(def CondPrePet
  [:or [:and [:fn #(contains? % :cat)]
        [:map {:closed true} [:cat [:map {:closed true} [:name [:string]] [:age [:int]]]]]]
   [:and [:fn #(contains? % :dog)]
    [:map {:closed true} [:dog [:map {:closed true} [:name [:string]] [:breed [:string]]]]]]
   [:and [:fn #(contains? % :bird)]
    [:map {:closed true} [:bird [:map {:closed true} [:species [:string]]]]]]])

(def CondPreMixed
  [:or [:and [:fn integer?] [:int]]
   [:and [:fn #(contains? % :user)]
    [:map {:closed true} [:user [:map {:closed true} [:id [:int]] [:name [:string]]]]]]
   [:and [:fn #(contains? % :config)]
    [:map {:closed true} [:config [:map {:closed true} [:enabled [:boolean]] [:level [:int]]]]]]])

(def CondPreProfile
  [:or [:and [:fn #(contains? % :guest)] [:map {:closed true} [:guest [:map {:closed true} [:nickname [:string]] [:active [:boolean]]]]]]
   [:and [:fn #(contains? % :username)] [:map {:closed true} [:username [:string]] [:active [:boolean]]]]
   [:and [:fn string?] [:string]]])

;; Complex cond-pre
(def CondPreUserSettings
  [:or [:and [:fn map?]
        [:map {:closed true}
         [:profile
          [:map {:closed true}
           [:username [:fn #(>= % 3)]]
           [:age [:fn #(>= % 13)]]
           [:emails [:vector [:fn #(re-matches #".*@.*\..*" %)]]]]]
         [:preferences
          [:map {:closed true}
           [:theme [:fn #{:dark :light}]]
           [:notifications [:fn boolean?]]]]]]])

(def CondPreGameStats
  [:or [:and [:fn map?]
        [:map {:closed true}
         [:player
          [:map {:closed true}
           [:id [:fn uuid?]]
           [:level [:fn pos?]]
           [:achievements [:vector [:fn string?]]]]]
         [:inventory [:map-of [:keyword] [:fn map?]]]]]])

(def CondPreApiRoute
  [:or [:and [:fn map?]
        [:map {:closed true} [:endpoint
                              [:map {:closed true} [:url [:fn string?]]
                               [:method [:fn #{:get :post :put :delete}]]
                               [:handler [:fn fn?]]]]
         [:security
          [:map {:closed true}
           [:authenticated [:fn boolean?]]
           [:roles        [:vector [:keyword]]]]]]]])

(def CondPreOrderEntry
  [:or [:and [:fn map?]
        [:map {:closed true}
         [:product [:map {:closed true}
                    [:id [:fn string?]]
                    [:price [:fn #(>= % 0)]]
                    [:quantity [:fn pos?]]]]
         [:discount [:fn #(and (>= % 0) (<= % 0.5))]]
         [:tags [:vector [:fn string?]]]]]])

(def CondPreTransactionRecord
  [:or [:and [:fn map?]
        [:map {:closed true}
         [:transaction [:map {:closed true}
                        [:id [:fn string?]]
                        [:amount [:fn pos?]]
                        [:currency [:fn #(re-matches #"[A-Z]{3}" %)]]
                        [:timestamp [:inst]]]]
         [:status [:fn #{:pending :completed :failed}]]
         [:notes [:vector [:fn string?]]]]]])

;; Basic optional-key
(def OptUser
  [:map {:closed true}
   [:name [:string]]
   [:age {:optional true} [:int]]
   [:email {:optional true} [:string]]])

(def OptProduct
  [:map {:closed true}
   [:id [:int]]
   [:name [:string]]
   [:description {:optional true} [:string]]
   [:price {:optional true} [:number]]
   [:tags {:optional true} [:set [:keyword]]]])

;; Nested optional-key
(def OptUserProfile
  [:map {:closed true}
   [:username [:string]]
   [:age {:optional true} [:int]]
   [:email {:optional true} [:string]]
   [:address {:optional true} [:map {:closed true} [:street [:string]] [:city [:string]] [:zip [:int]]]]])

(def OptApiEndpoint
  [:map {:closed true}
   [:path [:string]]
   [:method [:keyword]]
   [:handler [:fn fn?]]
   [:middleware {:optional true} [:vector [:fn fn?]]]
   [:auth {:optional true} [:boolean]]])

(def OptGameCharacter
  [:map {:closed true}
   [:id [:uuid]]
   [:stats [:map {:closed true} [:level [:int]] [:experience [:int]] [:health [:int]]]]
   [:inventory {:optional true} [:map-of [:keyword] [:fn map?]]]])

(def OptOrderItem
  [:map {:closed true}
   [:product [:string]]
   [:quantity [:int]]
   [:price [:number]]
   [:discount {:optional true} [:number]]
   [:tags {:optional true} [:vector [:fn string?]]]
   [:metadata
    {:optional true}
    [:map {:closed true}
     [:created_at [:inst]]
     [:updated_at [:inst]]
     [:notes {:optional true} [:vector [:string]]]]]])

;; Complex optional-key
(def OptUserSettings
  [:map {:closed true}
   [:preferences
    {:optional true}
    [:map {:closed true}
     [:theme [:enum :dark :light :auto]]
     [:notifications {:optional true} [:boolean]]
     [:languages {:optional true} [:vector [:string]]]
     [:privacy {:optional true} [:map {:closed true} [:share-email [:boolean]] [:share-phone [:boolean]]]]]]
   [:email {:optional true} [:string]]
   [:metadata
    {:optional true}
    [:map {:closed true} [:created-at [:inst]] [:updated-at [:inst]]]]
   [:history
    {:optional true}
    [:vector
     [:map {:closed true}
      [:login-at [:inst]]
      [:ip {:optional true} [:string]]
      [:actions {:optional true} [:vector [:string]]]]]]
   [:age {:optional true} [:int]]
   [:username [:string]]
   [:phone {:optional true} [:string]]
   [:roles {:optional true} [:vector [:enum :admin :user :guest]]]
   [:friends
    {:optional true}
    [:vector
     [:map {:closed true}
      [:username [:string]]
      [:age {:optional true} [:int]]
      [:email {:optional true} [:string]]
      [:address {:optional true} [:map {:closed true} [:street [:string]] [:city [:string]] [:zip [:int]]]]]]]])

(def OptApiRoute
  [:map {:closed true}
   [:endpoint
    [:map {:closed true} [:url [:string]] [:method [:enum :get :delete :post :put]] [:handler [:fn fn?]]]]
   [:security
    {:optional true}
    [:map {:closed true}
     [:authenticated [:boolean]]
     [:roles {:optional true} [:vector [:keyword]]]
     [:oauth {:optional true} [:map {:closed true} [:provider [:string]] [:token [:string]]]]]]
   [:rate-limit
    {:optional true}
    [:map {:closed true}
     [:requests [:int]]
     [:per-seconds [:int]]
     [:burst {:optional true} [:int]]
     [:whitelist {:optional true} [:vector [:keyword]]]]]
   [:tags {:optional true} [:vector [:string]]]])

(def OptGameCharacterSettings
  [:map {:closed true}
   [:id [:fn uuid?]]
   [:stats
    [:map {:closed true}
     [:level [:int]]
     [:experience [:int]]
     [:health [:int]]
     [:mana {:optional true} [:int]]
     [:stamina {:optional true} [:int]]
     [:buffs {:optional true} [:vector [:symbol]]]]]
   [:inventory {:optional true} [:map-of [:keyword] [:fn map?]]]
   [:skills {:optional true} [:map-of [:keyword] [:map {:closed true} [:level [:int]] [:cooldown [:number]]]]]
   [:status-effects {:optional true} [:vector [:keyword]]]
   [:party {:optional true} [:vector [:enum :ally :neutral :enemy]]]
   [:alignment {:optional true} [:enum :neutral :good :evil]]
   [:achievements
    {:optional true}
    [:vector
     [:map {:closed true} [:title [:string]] [:date [:inst]] [:rewards {:optional true} [:vector [:string]]]]]]])

(def OptOrderEntry
  [:map {:closed true}
   [:product
    [:map {:closed true}
     [:id [:string]]
     [:price [:number]]
     [:quantity [:int]]
     [:variant {:optional true} [:string]]
     [:total-units {:optional true} [:int]]]]
   [:discount {:optional true} [:number]]
   [:tags {:optional true} [:vector [:fn string?]]]
   [:promotion
    {:optional true}
    [:map {:closed true}
     [:code [:string]]
     [:expires [:inst]]
     [:type {:optional true} [:enum :flash :seasonal :loyalty]]]]
   [:metadata
    {:optional true}
    [:map {:closed true}
     [:created_at [:inst]]
     [:updated_at [:inst]]
     [:notes {:optional true} [:vector [:string]]]
     [:extra
      {:optional true}
      [:map {:closed true} [:gift-wrapped [:boolean]] [:coupon [:string]] [:promos {:optional true} [:vector [:keyword]]]]]]]])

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
  [:map {:closed true}
   [:type [:= :user]]
   [:role [:= :admin]]
   [:name [:= "bob"]]
   [:active [:= true]]
   [:permissions [:= #{:read :write :delete}]]])

(def DefApiConfig
  [:map {:closed true}
   [:service [:= "auth-service"]]
   [:version [:= "v2.1.0"]]
   [:port [:= 8080]]
   [:ssl_enabled [:= true]]
   [:endpoints [:= "0"]]
   [:timeout_ms [:= 5000]]])

(def DefDatabaseConnection
  [:map {:closed true}
   [:driver [:= :postgresql]]
   [:host [:= "0.0.0.0"]]
   [:port [:= 5432]]
   [:database [:= "xtdb"]]
   [:ssl_mode [:= :require]]
   [:pool_size [:= 10]]
   [:connection_timeout [:= 30]]])

(def DefGameSettings
  [:map {:closed true}
   [:game_mode [:= :battle_royale]]
   [:max_players [:= 100]]
   [:map_name [:= "Kings Canyon"]]
   [:round_time [:= 1800]]
   [:friendly_fire [:= false]]
   [:respawn_enabled [:= true]]
   [:server_region [:= "east-us"]]])

(def DefPaymentMethod
  [:map {:closed true}
   [:provider [:= "stripe"]]
   [:currency [:= "USD"]]
   [:fee_percentage [:= 2.9]]
   [:supported_cards [:= ["visa" "mastercard" "amex"]]]
   [:webhook_url [:= "https://payments.com/webhook"]]
   [:test_mode [:= false]]])

;; Definite nested
(def DefDockerConfig
  [:map {:closed true}
   [:image [:= "nginx:1.21-alpine"]]
   [:ports [:= ["80:8080" "443:8443"]]]
   [:environment [:map {:closed true}
                  [:NODE_ENV [:= "production"]]
                  [:API_KEY [:= "sk-prod-abc123"]]
                  [:DEBUG [:= false]]
                  [:MAX_CONNECTIONS [:= 1000]]]]
   [:volumes [:= ["/app/data:/data" "/app/logs:/var/log"]]]
   [:networks [:= ["backend" "frontend"]]]
   [:restart_policy [:= "unless-stopped"]]
   [:healthcheck [:map {:closed true}
                  [:test [:= ["CMD" "curl" "-f" "http://localhost/health"]]]
                  [:interval [:= 30]]
                  [:timeout [:= 10]]
                  [:retries [:= 3]]]]])

(def DefCloudFunction
  [:map {:closed true}
   [:name [:= "process-orders"]]
   [:runtime [:= "nodejs18"]]
   [:memory [:= 512]]
   [:timeout [:= 300]]
   [:triggers [:map {:closed true}
               [:http [:map {:closed true}
                       [:methods [:= ["POST" "PUT"]]]
                       [:cors [:= true]]
                       [:auth_required [:= false]]]]
               [:pubsub [:map {:closed true}
                         [:topic [:= "order-events"]]
                         [:filter [:= "eventType = 'ORDER_CREATED'"]]]]]]
   [:env_vars [:map {:closed true}
               [:DATABASE_URL [:= "postgres://prod.db:5432/orders"]]
               [:REDIS_HOST [:= "cache.prod"]]
               [:LOG_LEVEL [:= "info"]]]]
   [:vpc_config [:map {:closed true}
                 [:subnet_ids [:= ["subnet-abc123" "subnet-def456"]]]
                 [:security_group_ids [:= ["sg-789xyz"]]]]]])

(def DefKubernetesDeployment
  [:map {:closed true}
   [:apiVersion [:= "apps/v1"]]
   [:kind [:= "Deployment"]]
   [:metadata
    [:map {:closed true}
     [:name [:= "user-api"]]
     [:namespace [:= "production"]]
     [:labels [:map {:closed true} [:app [:= "user-api"]] [:version [:= "v2.1.0"]] [:tier [:= "backend"]]]]]]
   [:spec
    [:map {:closed true}
     [:replicas [:= 3]]
     [:selector [:map {:closed true} [:matchLabels [:map {:closed true} [:app [:= "user-api"]]]]]]
     [:template
      [:map {:closed true}
       [:metadata [:map {:closed true} [:labels [:map {:closed true} [:app [:= "user-api"]]]]]]
       [:spec
        [:map {:closed true}
         [:containers
          [:vector
           [:map {:closed true}
            [:name [:= "api"]]
            [:image [:= "user-api:2.1.0"]]
            [:ports [:vector [:map {:closed true} [:containerPort [:= 8080]]]]]
            [:env
             [:tuple
              [:map {:closed true} [:name [:= "DB_HOST"]] [:value [:= "postgres.prod"]]]
              [:map {:closed true} [:name [:= "DB_PORT"]] [:value [:= "5432"]]]]]]]]
         [:imagePullSecrets [:vector [:map {:closed true} [:name [:= "registry-secret"]]]]]]]]]]]])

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
  [:map {:closed true} [:age [:and [:int] [:fn #(>= % 18)]]] [:name [:string]]])

(def ConstCoordinateContainer
  [:map {:closed true} [:coords ConstCoordinate] [:label [:string]]])

(def ConstUserScores
  [:map {:closed true}
   [:user
    [:map {:closed true}
     [:age [:and [:int] [:fn #(>= % 18)]]]
     [:scores [:vector [:and [:int] [:fn pos?]]]]]]
   [:meta [:map {:closed true} [:active [:boolean]]]]])

(def ConstUserNickname
  [:map {:closed true} [:name [:string]] [:nickname [:and [:maybe [:string]] [:fn #(or (nil? %) (> (count %) 3))]]]])

(def ConstVectorOfBoundedInts
  [:vector [:and [:int] [:fn #(<= % 100)]]])

(def ConstOptionalProfile
  [:map {:closed true}
   [:user
    [:maybe
     [:and
      [:map {:closed true}
       [:age [:and [:int] [:fn #(>= % 18)]]]
       [:scores [:vector [:and [:int] [:fn pos?]]]]]
      [:fn #(> (count (:scores %)) 0)]]]]
   [:meta
    [:map {:closed true}
     [:active [:boolean]]]]])

(def ConstProfileWithTuples
  [:map {:closed true}
   [:user
    [:maybe
     [:and
      [:map {:closed true}
       [:age [:and [:int] [:fn #(>= % 18)]]]
       [:scores ConstVectorOfBoundedInts]]
      [:fn #(> (count (:scores %)) 0)]]]]
   [:meta [:map {:closed true} [:active [:boolean]]]]])

;; Basic schemas
(def PredVal [:fn even?])
(def CondPreVal [:or [:and [:fn integer?] [:int]]])
(def ConstrainedVal [:and [:int] [:fn even?]])
(def EqVal [:= "hello"])
(def EnumVal [:enum :c :b :a])
(def MaybeVal [:maybe [:string]])
(def EitherVal [:or [:int] [:string]])
(def BothVal [:and [:int] [:fn pos?]])
(def ConditionalVal [:or [:and [:fn string?] [:string]] [:and [:fn number?] [:int]]])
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
(def MapVal [:map {:closed true} [:name [:string]] [:age [:int]]])
(def NestedMapVal [:map {:closed true} [:user [:map {:closed true} [:name [:string]] [:age [:int]]]] [:active [:boolean]]])

;; Nested schemas
(def PersonAge
  [:or [:and [:fn #{:child :teen}] [:enum :child :teen]]
   [:and [:fn #{:adult :senior}] [:enum :adult :senior]]])

(def Animal
  [:map {:closed true}
   [:type [:enum :dog :cat :bird]]
   [:name [:string]]
   [:age [:maybe [:int]]]
   [:owner [:maybe [:map {:closed true} [:name [:string]] [:phone [:string]]]]]])

(def Employee
  [:map {:closed true}
   [:id [:uuid]]
   [:personal [:map {:closed true}
               [:name [:string]]
               [:email [:string]]
               [:address [:map {:closed true}
                          [:street [:string]]
                          [:city [:string]]
                          [:zipcode [:re #"\d{5}"]]]]]]
   [:role [:enum :manager :developer :designer]]
   [:skills [:set [:keyword]]]
   [:salary [:and [:fn pos?] [:number]]]])

(def OrderItem
  [:tuple [:string] [:int] [:number]])

(def Order
  [:map {:closed true}
   [:id [:string]]
   [:customer [:map {:closed true} [:name [:string]] [:tier [:enum :bronze :silver :gold]]]]
   [:items [:vector [:tuple [:string] [:int] [:number]]]]
   [:shipping [:maybe [:map {:closed true}
                       [:method [:enum :standard :express]]
                       [:address [:string]]]]]
   [:total [:number]]])

(def Project
  [:map {:closed true}
   [:name [:string]]
   [:type [:or
           [:and [:fn #(contains? % :framework)]
            [:map {:closed true} [:framework [:enum :react :vue :angular]]
             [:backend [:maybe [:enum :node :python :java]]]]]
           [:and [:fn #(contains? % :platform)]
            [:map {:closed true} [:platform [:enum :ios :android :crossplatform]]
             [:language [:enum :swift :kotlin :dart]]]]]]
   [:team [:set [:string]]]
   [:deadline [:maybe [:inst]]]])

(def Grade
  [:or [:and [:fn number?] [:and [:fn #(and (>= % 0) (<= % 100))] [:number]]]
   [:and [:fn string?] [:enum "A" "B" "C" "D" "F"]]])

(def Course
  [:map {:closed true}
   [:code [:string]]
   [:title [:string]]
   [:credits [:int]]
   [:instructor [:maybe [:string]]]])

(def Student
  [:map {:closed true}
   [:id [:int]]
   [:info [:map {:closed true}
           [:name [:string]]
           [:email [:re #".*@.*\..*"]]
           [:year [:enum 1 2 3 4]]]]
   [:courses [:map-of [:string]
              [:map {:closed true}
               [:code [:string]]
               [:title [:string]]
               [:credits [:int]]
               [:instructor [:maybe [:string]]]]]]
   [:grades [:map-of [:string] Grade]]
   [:gpa [:maybe [:number]]]])

;; Function complex
(def ConfigValidator
  [:map {:closed true}
   [:service_name [:= 'user-service]]
   [:port [:fn pos-int?]]
   [:db_config [:maybe [:map {:closed true}
                        [:host [:string]]
                        [:port [:= 5432]]
                        [:ssl [:or [:and [:fn #(= % :required)] [:= :required]]
                               [:and [:fn #(= % :disabled)] [:= :disabled]]]]]]]
   [:auth_fn [:maybe [:fn h/valid-auth-fn?]]]
   [:log_level [:enum :debug :info :warn :error]]])

(def UserProfile
  [:map {:closed true}
   [:id [:uuid]]
   [:username [:fn h/username-valid?]]
   [:status [:enum 'active]]
   [:permissions [:set [:enum :read :write :admin]]]
   [:metadata
    [:maybe [:map-of [:keyword]
             [:fn h/metadata-value-valid?]]]]
   [:created_at [:inst]]
   [:validator_fn [:maybe [:fn fn?]]]])

(def APIEndpoint
  [:map {:closed true}
   [:path [:string]]
   [:method [:= 'POST]]
   [:handler [:fn fn?]]
   [:middleware [:vector [:maybe [:fn fn?]]]]
   [:validation [:map {:closed true}
                 [:params
                  [:maybe
                   [:map-of [:keyword] [:fn h/params-value-valid?]]]]
                 [:response_validator
                  [:maybe [:fn h/response-validator?]]]]]
   [:auth [:fn h/auth-valid?]]])

(def GameEntity
  [:map {:closed true}
   [:entity_type [:enum 'player 'npc 'item 'terrain]]
   [:id [:uuid]]
   [:position [:map {:closed true}
               [:x [:fn number?]]
               [:y [:fn number?]]
               [:z [:maybe [:fn number?]]]]]
   [:properties
    [:map-of [:keyword] [:fn h/property-value-valid?]]]
   [:behavior [:maybe [:map {:closed true}
                       [:ai_fn [:maybe [:fn fn?]]]
                       [:trigger_condition [:= 'on_interaction]]
                       [:state [:fn h/behavior-state-valid?]]]]]
   [:metadata [:maybe [:map {:closed true}
                       [:creator [:= 'system]]
                       [:version [:fn h/version-string?]]
                       [:tags [:set [:symbol]]]]]]])

(def WorkflowStep
  [:map {:closed true}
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
  [:map {:closed true}
   [:sku [:= "PROD-001"]]
   [:name [:string]]
   [:category [:enum :electronics :clothing :books :home]]
   [:price [:number]]
   [:availability [:or
                   [:and [:fn #(contains? % :in_stock)]
                    [:map {:closed true} [:in_stock [:int]]
                     [:warehouse [:enum :east :west :central]]]]
                   [:and [:fn #(= % :out_of_stock)] [:= :out_of_stock]]]]
   [:tags [:set [:keyword]]]
   [:metadata [:map {:closed true}
               [:created [:inst]]
               [:updated [:maybe [:inst]]]
               [:validation_fn {:optional true} [:fn fn?]]
               [:image_pattern [:re #"^https://.*\.(jpg|png)$"]]]]])

(def APIConfig
  [:map {:closed true}
   [:service_name [:= "user-service"]]
   [:version [:re #"v\d+\.\d+\.\d+"]]
   [:endpoints [:map-of [:keyword]
                [:map {:closed true}
                 [:method [:enum :GET :POST :PUT :DELETE]]
                 [:path [:string]]
                 [:auth_required [:boolean]]
                 [:rate_limit [:maybe [:int]]]
                 [:validator_fn [:maybe [:fn fn?]]]]]]
   [:databases [:vector
                [:or
                 [:and [:fn #(contains? % :ssl_mode)]
                  [:map {:closed true} [:host [:string]]
                   [:port [:= 5432]]
                   [:ssl_mode [:enum :require :prefer :disable]]]]
                 [:and [:fn #(contains? % :cluster)]
                  [:map {:closed true} [:host [:string]]
                   [:port [:= 6379]]
                   [:cluster [:boolean]]]]]]]
   [:features [:set [:enum :logging :metrics :tracing :caching]]]
   [:environment [:= :production]]])

(def Post
  [:map {:closed true}
   [:id [:uuid]]
   [:author [:map {:closed true}
             [:username [:re #"^[a-zA-Z0-9_]{3,20}$"]]
             [:display_name [:string]]
             [:verified [:boolean]]
             [:follower_count [:and [:fn #(>= % 0)] [:int]]]]]
   [:content [:map {:closed true}
              [:text [:string]]
              [:mentions [:vector [:re #"^@[a-zA-Z0-9_]+$"]]]
              [:hashtags [:set [:keyword]]]
              [:media [:maybe [:vector
                               [:or
                                [:and [:fn #(contains? % :dimensions)]
                                 [:map {:closed true} [:url [:re #"^https://.*\.(jpg|png|gif)$"]]
                                  [:alt_text [:maybe [:string]]]
                                  [:dimensions [:map {:closed true} [:width [:int]] [:height [:int]]]]]]
                                [:and [:fn #(contains? % :duration)]
                                 [:map {:closed true} [:url [:re #"^https://.*\.(mp4|webm)$"]]
                                  [:duration [:number]]
                                  [:thumbnail [:re #"^https://.*\.jpg$"]]]]]]]]]]
   [:engagement [:map {:closed true}
                 [:likes [:int]]
                 [:shares [:int]]
                 [:comments_enabled [:boolean]]]]
   [:visibility [:enum :public :followers :private]]
   [:created_at [:inst]]
   [:expires_at [:maybe [:inst]]]])

(def Leaderboard
  [:map {:closed true}
   [:game_id [:= "BATTLE_ROYALE_2024"]]
   [:season [:int]]
   [:entries [:vector
              [:map {:closed true}
               [:player [:map {:closed true}
                         [:id [:uuid]]
                         [:username [:re #"^[A-Za-z0-9_-]{3,16}$"]]
                         [:rank_tier [:enum :bronze :silver :gold :platinum :diamond]]]]
               [:stats [:map {:closed true}
                        [:matches_played [:int]]
                        [:wins [:int]]
                        [:kills [:int]]
                        [:score_breakdown [:map-of [:enum :placement :eliminations :survival_time] [:int]]]]]
               [:achievements [:set [:enum :first_win :hundred_kills :survivor :champion]]]
               [:rating [:or
                         [:and [:fn map?]
                          [:map {:closed true} [:value [:int]]
                           [:confidence [:number]]
                           [:tier [:= :master]]]]
                         [:and [:fn integer?] [:int]]]]
               [:last_active [:inst]]]]]
   [:metadata [:map {:closed true}
               [:updated_at [:inst]]
               [:version [:re #"^\d+\.\d+$"]]
               [:region [:enum :na :eu :asia :oce]]
               [:mode [:enum :solo :duo :squad]]]]])

(def IoTDevice
  [:map {:closed true}
   [:device_id [:uuid]]
   [:model [:= "SENSOR_PRO_V3"]]
   [:firmware [:re #"^\d+\.\d+\.\d+$"]]
   [:location [:map {:closed true}
               [:building [:string]]
               [:floor [:int]]
               [:coordinates [:map {:closed true} [:lat [:number]] [:lng [:number]]]]
               [:zone [:enum :office :warehouse :lobby :parking]]]]
   [:sensors [:map-of [:keyword]
              [:or
               [:and [:fn #(contains? % :precision)]
                [:map {:closed true} [:unit [:= :celsius]]
                 [:range [:map {:closed true} [:min [:= -40]] [:max [:= 85]]]]
                 [:precision [:number]]]]
               [:and [:fn #(contains? % :calibration_date)]
                [:map {:closed true} [:unit [:= :percent]]
                 [:calibration_date [:inst]]]]
               [:and [:fn #(contains? % :detection_range)]
                [:map {:closed true} [:sensitivity [:enum :low :medium :high]]
                 [:detection_range [:int]]]]]]]
   [:network [:map {:closed true}
              [:protocol [:enum :wifi :ethernet :lora]]
              [:security [:map {:closed true}
                          [:encryption [:= :aes256]]
                          [:certificate [:re #"^-----BEGIN CERTIFICATE-----.*"]]]]]]
   [:status [:or
             [:and [:fn #(contains? % :uptime)]
              [:map {:closed true} [:uptime [:int]]
               [:last_heartbeat [:inst]]]]
             [:and [:fn #(contains? % :reason)]
              [:map {:closed true} [:reason [:string]]
               [:scheduled_return [:inst]]]]
             [:and [:fn #(= % :connection_lost)] [:= :connection_lost]]]]])

;; Ultra complex
(def CharacterProfile
  [:map {:closed true}
   [:username [:string]]
   [:level [:int]]
   [:class [:enum :warrior :mage :archer :rogue]]])

(def MageStats
  [:map {:closed true}
   [:intelligence [:int]]
   [:mana [:int]]
   [:spells [:set [:enum :fireball :heal :teleport]]]])

(def WarriorStats
  [:map {:closed true}
   [:strength [:int]]
   [:armor [:int]]
   [:weapons [:vector [:string]]]])

(def CharacterStats
  [:or [:and [:fn #(contains? % :mana)] MageStats]
   [:and [:fn #(contains? % :weapons)] WarriorStats]])

(def WeaponSpec
  [:map {:closed true}
   [:name [:string]]
   [:damage [:int]]
   [:enchantments [:set [:keyword]]]])

(def PotionSpec
  [:maybe [:map {:closed true}
           [:effect [:string]]
           [:duration [:int]]]])

(def InventorySpec
  [:map-of [:keyword]
   [:or [:and [:fn #(contains? % :damage)] WeaponSpec]
    [:and [:fn #(contains? % :effect)] PotionSpec]]])

(def GuildMemberSpec
  [:map {:closed true}
   [:role [:enum :leader :officer :member]]
   [:joined [:inst]]])

(def GuildSpec
  [:map {:closed true}
   [:name [:string]]
   [:members [:map-of [:string] GuildMemberSpec]]])

(def GameCharacter
  [:map {:closed true}
   [:id [:uuid]]
   [:profile CharacterProfile]
   [:stats CharacterStats]
   [:inventory InventorySpec]
   [:guild [:maybe GuildSpec]]])

(def CompanyHeadquarters
  [:map {:closed true}
   [:address [:map {:closed true}
              [:street [:string]]
              [:city [:string]]
              [:country [:enum "US" "UK" "DE" "JP"]]]]
   [:contacts [:map-of [:enum :phone :email :fax] [:string]]]])

(def CompanyDepartments
  [:map-of [:string]
   [:map {:closed true}
    [:manager [:map {:closed true}
               [:id [:uuid]]
               [:profile [:map {:closed true}
                          [:name [:string]]
                          [:credentials [:set [:keyword]]]]]]]
    [:employees [:vector
                 [:map {:closed true}
                  [:id [:uuid]]
                  [:role [:or
                          [:and [:fn #(contains? % :skills)]
                           [:map {:closed true} [:type [:keyword]]
                            [:skills [:set [:keyword]]]
                            [:projects [:vector [:maybe [:string]]]]]]
                          [:and [:fn #(contains? % :territory)]
                           [:map {:closed true} [:territory [:enum :north :south :east :west]]
                            [:clients [:map-of [:string]
                                       [:maybe [:map {:closed true}
                                                [:industry [:string]]
                                                [:revenue [:number]]]]]]]]]]
                  [:compensation [:or
                                  [:and [:fn number?] [:number]]
                                  [:and [:fn map?]
                                   [:map {:closed true} [:base [:number]]
                                    [:bonus [:maybe [:number]]]
                                    [:equity [:set [:keyword]]]]]]]]]]]])
(def CompanyFinancials
  [:map {:closed true}
   [:quarters [:map-of [:int]
               [:map {:closed true}
                [:revenue [:number]]
                [:expenses [:map-of [:keyword] [:number]]]
                [:investments [:vector
                               [:or
                                [:and [:fn #(contains? % :shares)]
                                 [:map {:closed true} [:type [:keyword]]
                                  [:symbol [:string]]
                                  [:shares [:int]]]]
                                [:and [:fn #(contains? % :maturity)]
                                 [:map {:closed true} [:issuer [:string]]
                                  [:maturity [:inst]]]]]]]]]]
   [:audits [:map-of [:inst]
             [:maybe [:map {:closed true}
                      [:firm [:string]]
                      [:findings [:vector [:string]]]]]]]])

(def Company
  [:map {:closed true}
   [:headquarters CompanyHeadquarters]
   [:departments CompanyDepartments]
   [:financial CompanyFinancials]])

(def ExperimentMetadata
  [:map {:closed true}
   [:title [:string]]
   [:researchers [:vector
                  [:map {:closed true}
                   [:name [:string]]
                   [:institution [:string]]
                   [:credentials [:set [:enum :phd :masters :postdoc]]]]]]
   [:funding [:maybe [:map {:closed true}
                      [:source [:enum :government :private :university]]
                      [:amount [:number]]]]]])

(def EquipmentSpec
  [:or
   [:and [:fn #(= (:category %) :measurement)]
    [:map {:closed true}
     [:category [:keyword]]
     [:precision [:number]]
     [:calibration [:inst]]]]
   [:and [:fn #(= (:category %) :computation)]
    [:map {:closed true}
     [:category [:keyword]]
     [:specs [:map {:closed true}
              [:cpu [:string]]
              [:memory [:int]]
              [:storage [:int]]]]]]])

(def ProcedureSpec
  [:or
   [:and [:fn string?] [:string]]
   [:and [:fn map?]
    [:map {:closed true}
     [:steps [:vector [:string]]]
     [:parameters [:map-of [:keyword]
                   [:or [:and [:fn number?] [:number]]
                    [:and [:fn string?] [:string]]
                    [:and [:fn coll?] [:vector [:number]]]]]]]]])

(def PhaseSpec
  [:map {:closed true}
   [:name [:string]]
   [:duration [:int]]
   [:equipment [:map-of [:keyword] EquipmentSpec]]
   [:procedures [:vector ProcedureSpec]]])

(def MethodologySpec
  [:map {:closed true}
   [:phases [:vector PhaseSpec]]
   [:controls [:maybe [:map-of [:string]
                       [:map {:closed true}
                        [:variables [:set [:keyword]]]]]]]])

(def DatasetSpec
  [:map {:closed true}
   [:format [:enum :csv :json :xml]]
   [:size [:int]]
   [:analysis [:maybe [:map {:closed true}
                       [:method [:string]]
                       [:confidence [:number]]
                       [:p_value [:maybe [:number]]]]]]])

(def ResultsSpec
  [:map-of [:string]
   [:map {:closed true}
    [:datasets [:vector DatasetSpec]]
    [:visualizations [:maybe [:map-of [:keyword]
                              [:map {:closed true}
                               [:type [:enum :chart :graph :heatmap]]
                               [:data_points [:int]]]]]]]])

(def Experiment
  [:map {:closed true}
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
   [:employees [:vector [:map {:closed true} [:id [:int]] [:name [:string]] [:role [:keyword]]]]]
   [:headquarters [:map {:closed true} [:city [:string]] [:country [:string]]]]])

(def ClosedConfig
  [:map {:closed true}
   [:database [:map {:closed true} [:host [:string]] [:port [:int]]]]
   [:api [:map {:closed true} [:version [:string]] [:timeout [:int]]]]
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
   [:team [:map {:closed true} [:lead [:string]] [:members [:vector [:string]]]]]])

(def OpenOrder
  [:map {:closed false}
   [:order_id [:string]]
   [:customer [:map {:closed true} [:name [:string]]]]
   [:items [:vector [:map {:closed true} [:product [:string]] [:price [:number]]]]]])

;; Metadata schema schemas
(def MetaSchemaProfile
  [:map {:closed true}
   [:username [:string]]
   [:age [:int]]
   [:active [:boolean]]])

(def MetaSchemaProduct
  [:map {:version "1.0"
         :author "product-team" :closed true}
   [:name [:string]]
   [:category [:enum :books :clothing :electronics]]
   [:price [:number]]
   [:discount [:maybe [:number]]]])

(def MetaSchemaApiResponse
  [:map {:examples [{:status 200 :success true :data {:users []}}]
         :version "2.1" :closed true}
   [:status [:int]]
   [:success [:boolean]]
   [:data [:any]]
   [:errors [:maybe [:vector [:string]]]]
   [:meta [:map {:closed true} [:request_id [:string]] [:duration [:number]]]]])

;; Metadata vars schemas
(def MetaVarProfile
  [:map {:closed true}
   [:username [:string]]
   [:age [:int]]
   [:active [:boolean]]])

(def MetaVarUser
  [:map {:closed true}
   [:id [:uuid]]
   [:credentials [:map {:closed true} [:username [:string]] [:password-hash [:string]]]]
   [:profile [:map {:closed true} [:name [:string]] [:email [:string]]]]
   [:roles [:set [:enum :admin :user :guest]]]])

(def MetaVarTransaction
  [:map {:closed true}
   [:id [:string]]
   [:amount [:number]]
   [:currency [:enum "EUR" "GBP" "USD"]]
   [:timestamp [:inst]]
   [:parties [:map {:closed true} [:sender [:string]] [:receiver [:string]]]]])

;; with-meta schemas
(def WithMetaProfile
  [:map {:closed true}
   [:username [:string]]
   [:age [:int]]
   [:active [:boolean]]])

(def WithMetaOrder
  [:map {:examples [{:order_id "ORD-001" :total 99.99}]
         :validation-notes "Ensure total matches sum of item prices" :closed true}
   [:order_id [:string]]
   [:customer [:map {:closed true} [:name [:string]] [:email [:string]]]]
   [:items [:vector [:map {:closed true} [:product [:string]] [:quantity [:int]] [:price [:number]]]]]
   [:status [:enum :processing :pending :delivered :shipped]]
   [:total [:number]]])

(def WithMetaNotification
  [:map {:schema-version "3.2"
         :backwards-compatible ["3.0" "3.1"]
         :migration-notes "Added delivery_status field in v3.2" :closed true}
   [:id [:uuid]]
   [:type [:enum :email :push :webhook :sms]]
   [:recipient [:string]]
   [:content [:map {:closed true} [:subject [:string]] [:body [:string]]]]
   [:priority [:enum :urgent :normal :high :low]]
   [:scheduled_at [:maybe [:inst]]]
   [:delivery_status [:enum :delivered :sent :queued :failed]]])

;; Docstring schemas
(def DocProfile
  [:map {:closed true}
   [:username [:string]]
   [:age [:int]]
   [:active [:boolean]]])

(def DocProduct
  [:map {:closed true}
   [:name [:string]]
   [:category [:enum :books :clothing :electronics]]
   [:price [:number]] [:discount [:maybe [:number]]]])

(def DocEvent
  [:map {:closed true}
   [:id [:uuid]]
   [:type [:enum :logout :purchase :login :error]]
   [:timestamp [:inst]]
   [:data [:or [:and [:fn #(contains? % :amount)] [:map {:closed true} [:amount [:number]] [:item [:string]]]]
           [:and [:fn #(contains? % :message)] [:map {:closed true} [:message [:string]] [:code [:int]]]]]]])

(def DocTask
  [:map {:closed true}
   [:title [:and [:string] [:fn h/longer-than-3?]]]
   [:priority [:enum :medium :high :low]]
   [:completed [:boolean]]
   [:tags [:set [:keyword]]]])

(def DocApiResponse
  [:map {:closed true}
   [:status [:int]]
   [:success [:boolean]]
   [:data [:any]]
   [:errors [:maybe [:vector [:string]]]]
   [:meta [:map {:closed true} [:request_id [:string]] [:duration [:number]]]]])

;; Docstring + metadata schemas
(def DocMetaProfile
  [:map {:author "team" :version "1.0" :closed true}
   [:username [:string]]
   [:age [:int]]
   [:active [:boolean]]])

(def DocMetaOrder
  [:map {:team "orders" :priority "high" :closed true}
   [:order_id [:string]]
   [:customer [:map {:closed true} [:name [:string]] [:email [:string]]]]
   [:items [:vector [:map {:closed true} [:product [:string]] [:quantity [:int]] [:price [:number]]]]]
   [:status [:enum :processing :pending :delivered :shipped]]
   [:total [:number]]])

(def DocMetaNotification
  [:map {:service "notifications" :env "prod" :closed true}
   [:id [:uuid]]
   [:type [:enum :email :push :webhook :sms]]
   [:recipient [:string]]
   [:content [:map {:closed true} [:subject [:string]] [:body [:string]]]]
   [:priority [:enum :urgent :normal :high :low]]
   [:scheduled_at [:maybe [:inst]]]
   [:delivery_status [:enum :delivered :sent :queued :failed]]])

;; Docstring + with-meta schemas
(def DocWithMetaProfile
  [:map {:author "team" :version "1.0" :closed true}
   [:username [:string]]
   [:age [:int]]
   [:active [:boolean]]])

(def DocWithMetaOrder
  [:map {:team "orders" :priority "high" :closed true}
   [:order_id [:string]]
   [:customer [:map {:closed true} [:name [:string]] [:email [:string]]]]
   [:items [:vector [:map {:closed true} [:product [:string]] [:quantity [:int]] [:price [:number]]]]]
   [:status [:enum :processing :pending :delivered :shipped]]
   [:total [:number]]])

(def DocWithMetaNotification
  [:map {:service "notifications" :env "prod" :closed true}
   [:id [:uuid]]
   [:type [:enum :email :push :webhook :sms]]
   [:recipient [:string]]
   [:content [:map {:closed true} [:subject [:string]] [:body [:string]]]]
   [:priority [:enum :urgent :normal :high :low]]
   [:scheduled_at [:maybe [:inst]]]
   [:delivery_status [:enum :delivered :sent :queued :failed]]])

;; Recursive schemas
(def RecursiveTree
  [:map {:closed true}
   [:value [:int]]
   [:children
    [:vector
     [:schema
      {:registry
       {:schemallic.fixtures.models.schema/RecursiveTree
        [:map {:closed true}
         [:value [:int]]
         [:children [:vector [:ref :schemallic.fixtures.models.schema/RecursiveTree]]]]}}
      :schemallic.fixtures.models.schema/RecursiveTree]]]])

(def RecursiveList
  [:map {:closed true}
   [:value [:int]]
   [:next
    [:maybe
     [:schema
      {:registry
       {:schemallic.fixtures.models.schema/RecursiveList
        [:map {:closed true}
         [:value [:int]]
         [:next [:maybe [:ref :schemallic.fixtures.models.schema/RecursiveList]]]]}}
      :schemallic.fixtures.models.schema/RecursiveList]]]])

(def RecursiveBinaryTree
  [:map {:closed true}
   [:value [:int]]
   [:left
    [:maybe
     [:schema
      {:registry
       {:schemallic.fixtures.models.schema/RecursiveBinaryTree
        [:map {:closed true}
         [:value [:int]]
         [:left [:maybe [:ref :schemallic.fixtures.models.schema/RecursiveBinaryTree]]]
         [:right [:maybe [:ref :schemallic.fixtures.models.schema/RecursiveBinaryTree]]]]}}
      :schemallic.fixtures.models.schema/RecursiveBinaryTree]]]
   [:right
    [:maybe
     [:schema
      {:registry
       {:schemallic.fixtures.models.schema/RecursiveBinaryTree
        [:map {:closed true}
         [:value [:int]]
         [:left [:maybe [:ref :schemallic.fixtures.models.schema/RecursiveBinaryTree]]]
         [:right [:maybe [:ref :schemallic.fixtures.models.schema/RecursiveBinaryTree]]]]}}
      :schemallic.fixtures.models.schema/RecursiveBinaryTree]]]])
