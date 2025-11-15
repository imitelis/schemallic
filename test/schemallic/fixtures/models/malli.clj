(ns schemallic.fixtures.models.malli
  (:require
   [schemallic.fixtures.utils :refer [arity-1-fn? auth-valid?
                                      behavior-state-valid? custom-string-fn
                                      function-valid? input-value-valid?
                                      metadata-value-valid?
                                      params-value-valid?
                                      property-value-valid?
                                      response-validator? username-valid?
                                      valid-auth-fn? version-string?]]))

;; Primitive types
(def PrimStr [:string])
(def PrimInt [:int])
(def PrimNum number?)
(def PrimBool [:boolean])
(def PrimSymbol [:symbol])
(def PrimKeyword [:keyword])
(def PrimUuid uuid?)
(def PrimAny [:any])

;; Basic schemas
(def EnumVal [:enum :c :b :a])
(def EqVal [:= "hello"])
(def MaybeVal [:maybe :string])
(def ConditionalVal [:or :string :int])
(def SetVal [:set :string])
(def VectorVal [:vector :string])
(def TupleVal [:tuple :string :int :boolean])
(def MapVal [:map [:name :string] [:age :int]])
(def NestedMapVal [:map 
                   [:user [:map [:name :string] [:age :int]]]
                   [:active :boolean]])
(def MapOfVal [:map-of :keyword :string])
(def NestedMapOfVal [:map-of :keyword
                     [:map-of :keyword :string]])
(def FnVal [:fn fn?])
(def RegexVal [:re #"[a-z]+"])

;; Function predicates
(def CustomFn [:fn custom-string-fn])
(def NumberFn [:fn pos?])
(def CollectionFn [:fn coll?])

;; Nested complex
(def PersonAge
  [:or [:enum :child :teen] [:enum :adult :senior]])

(def Animal
  [:map
   [:type [:enum :dog :cat :bird]]
   [:name :string]
   [:age [:maybe :int]]
   [:owner [:maybe [:map [:name :string] [:phone :string]]]]])

(def Employee
  [:map
   [:id uuid?]
   [:personal [:map
               [:name :string]
               [:email :string]
               [:address [:map
                          [:street :string]
                          [:city :string]
                          [:zipcode [:re #"\d{5}"]]]]]]
   [:role [:enum :manager :developer :designer]]
   [:skills [:set :keyword]]
   [:salary number?]])

(def OrderItem
  [:tuple :string :int number?])

(def Order
  [:map
   [:id :string]
   [:customer [:map [:name :string] [:tier [:enum :bronze :silver :gold]]]]
   [:items [:vector [:tuple :string :int number?]]]
   [:shipping [:maybe [:map
                       [:method [:enum :standard :express]]
                       [:address :string]]]]
   [:total number?]])

(def Project
  [:map
   [:name :string]
   [:type [:or
           [:map [:framework [:enum :react :vue :angular]]
            [:backend [:maybe [:enum :node :python :java]]]]
           [:map [:platform [:enum :ios :android :crossplatform]]
            [:language [:enum :swift :kotlin :dart]]]]]
   [:team [:set :string]]
   [:deadline [:maybe inst?]]])

(def Grade
  [:or number? [:enum "A" "B" "C" "D" "F"]])

(def Course
  [:map
   [:code :string]
   [:title :string]
   [:credits :int]
   [:instructor [:maybe :string]]])

(def Student
  [:map
   [:id :int]
   [:info [:map
           [:name :string]
           [:email [:re #".*@.*\..*"]]
           [:year [:enum 1 2 3 4]]]]
   [:courses [:map-of :string
              [:map
               [:code :string]
               [:title :string]
               [:credits :int]
               [:instructor [:maybe :string]]]]]
   [:grades [:map-of :string Grade]]
   [:gpa [:maybe number?]]])

;; Function complex
(def ConfigValidator
  [:map
   [:service_name [:= 'user-service]]
   [:port [:fn pos-int?]]
   [:db_config [:maybe [:map
                        [:host :string]
                        [:port [:= 5432]]
                        [:ssl [:or [:= :required] [:= :disabled]]]]]]
   [:auth_fn [:maybe [:fn valid-auth-fn?]]]
   [:log_level [:enum :debug :info :warn :error]]])

(def UserProfile
  [:map
   [:id uuid?]
   [:username [:fn username-valid?]]
   [:status [:enum 'active]]
   [:permissions [:set [:enum :read :write :admin]]]
   [:metadata
    [:maybe [:map-of :keyword
             [:fn metadata-value-valid?]]]]
   [:created_at inst?]
   [:validator_fn [:maybe [:fn fn?]]]])

(def APIEndpoint
  [:map
   [:path :string]
   [:method [:= 'POST]]
   [:handler [:fn fn?]]
   [:middleware [:vector [:maybe [:fn fn?]]]]
   [:validation [:map
                 [:params
                  [:maybe
                   [:map-of :keyword [:fn params-value-valid?]]]]
                 [:response_validator
                  [:maybe [:fn response-validator?]]]]]
   [:auth [:fn auth-valid?]]])

(def GameEntity
  [:map
   [:entity_type [:enum 'player 'npc 'item 'terrain]]
   [:id uuid?]
   [:position [:map
               [:x [:fn number?]]
               [:y [:fn number?]]
               [:z [:maybe [:fn number?]]]]]
   [:properties
    [:map-of :keyword [:fn property-value-valid?]]]
   [:behavior [:maybe [:map
                       [:ai_fn [:maybe [:fn fn?]]]
                       [:trigger_condition [:= 'on_interaction]]
                       [:state [:fn behavior-state-valid?]]]]]
   [:metadata [:maybe [:map
                       [:creator [:= 'system]]
                       [:version [:fn version-string?]]
                       [:tags [:set :symbol]]]]]])

(def WorkflowStep
  [:map
   [:step_id :symbol]
   [:type [:enum 'transform 'validate 'aggregate]]
   [:function [:fn function-valid?]]
   [:inputs
    [:vector [:maybe
              [:map-of :keyword [:fn input-value-valid?]]]]]
   [:output_validator [:maybe [:fn arity-1-fn?]]]
   [:error_handler [:= 'default]]])

;; Medium complex
(def Product
  [:map
   [:sku [:= "PROD-001"]]
   [:name :string]
   [:category [:enum :electronics :clothing :books :home]]
   [:price number?]
   [:availability [:or
                   [:map [:in_stock :int]
                    [:warehouse [:enum :east :west :central]]]
                   [:= :out_of_stock]]]
   [:tags [:set :keyword]]
   [:metadata [:map
               [:created inst?]
               [:updated [:maybe inst?]]
               [:validation_fn [:= pos?]]
               [:image_pattern [:re #"^https://.*\.(jpg|png)$"]]]]])

(def APIConfig
  [:map
   [:service_name [:= "user-service"]]
   [:version [:re #"v\d+\.\d+\.\d+"]]
   [:endpoints [:map-of :keyword
                [:map
                 [:method [:enum :GET :POST :PUT :DELETE]]
                 [:path :string]
                 [:auth_required :boolean]
                 [:rate_limit [:maybe :int]]
                 [:validator_fn [:or
                                 [:= string?]
                                 [:= nil]]]]]]
   [:databases [:vector
                [:or
                 [:map [:host :string]
                  [:port [:= 5432]]
                  [:ssl_mode [:enum :require :prefer :disable]]]
                 [:map [:host :string]
                  [:port [:= 6379]]
                  [:cluster :boolean]]]]]
   [:features [:set [:enum :logging :metrics :tracing :caching]]]
   [:environment [:= :production]]])

(def Post
  [:map
   [:id uuid?]
   [:author [:map
             [:username [:re #"^[a-zA-Z0-9_]{3,20}$"]]
             [:display_name :string]
             [:verified :boolean]
             [:follower_count :int]]]
   [:content [:map
              [:text :string]
              [:mentions [:vector [:re #"^@[a-zA-Z0-9_]+$"]]]
              [:hashtags [:set :keyword]]
              [:media [:maybe [:vector
                               [:or
                                [:map [:url [:re #"^https://.*\.(jpg|png|gif)$"]]
                                 [:alt_text [:maybe :string]]
                                 [:dimensions [:map [:width :int] [:height :int]]]]
                                [:map [:url [:re #"^https://.*\.(mp4|webm)$"]]
                                 [:duration number?]
                                 [:thumbnail [:re #"^https://.*\.jpg$"]]]]]]]]]
   [:engagement [:map
                 [:likes :int]
                 [:shares :int]
                 [:comments_enabled :boolean]]]
   [:visibility [:enum :public :followers :private]]
   [:created_at inst?]
   [:expires_at [:maybe inst?]]])

(def Leaderboard
  [:map
   [:game_id [:= "BATTLE_ROYALE_2024"]]
   [:season :int]
   [:entries [:vector
              [:map
               [:player [:map
                         [:id uuid?]
                         [:username [:re #"^[A-Za-z0-9_-]{3,16}$"]]
                         [:rank_tier [:enum :bronze :silver :gold :platinum :diamond]]]]
               [:stats [:map
                        [:matches_played :int]
                        [:wins :int]
                        [:kills :int]
                        [:score_breakdown [:map-of [:enum :placement :eliminations :survival_time] :int]]]]
               [:achievements [:set [:enum :first_win :hundred_kills :survivor :champion]]]
               [:rating [:or
                         [:map [:value :int]
                          [:confidence number?]
                          [:tier [:= :master]]]
                         :int]]
               [:last_active inst?]]]]
   [:metadata [:map
               [:updated_at inst?]
               [:version [:re #"^\d+\.\d+$"]]
               [:region [:enum :na :eu :asia :oce]]
               [:mode [:enum :solo :duo :squad]]]]])

(def IoTDevice
  [:map
   [:device_id uuid?]
   [:model [:= "SENSOR_PRO_V3"]]
   [:firmware [:re #"^\d+\.\d+\.\d+$"]]
   [:location [:map
               [:building :string]
               [:floor :int]
               [:coordinates [:map [:lat number?] [:lng number?]]]
               [:zone [:enum :office :warehouse :lobby :parking]]]]
   [:sensors [:map-of :keyword
              [:or
               [:map [:unit [:= :celsius]]
                [:range [:map [:min [:= -40]] [:max [:= 85]]]]
                [:precision number?]]
               [:map [:unit [:= :percent]]
                [:calibration_date inst?]]
               [:map [:sensitivity [:enum :low :medium :high]]
                [:detection_range :int]]]]]
   [:network [:map
              [:protocol [:enum :wifi :ethernet :lora]]
              [:security [:map
                          [:encryption [:= :aes256]]
                          [:certificate [:re #"^-----BEGIN CERTIFICATE-----.*"]]]]]]
   [:status [:or
             [:map [:uptime :int]
              [:last_heartbeat inst?]]
             [:map [:reason :string]
              [:scheduled_return inst?]]
             [:= :connection_lost]]]])

;; Ultra complex
(def GameCharacter
  [:map
   [:id uuid?]
   [:profile [:map
              [:username :string]
              [:level :int]
              [:class [:enum :warrior :mage :archer :rogue]]]]
   [:stats [:or
            [:map [:intelligence :int]
             [:mana :int]
             [:spells [:set [:enum :fireball :heal :teleport]]]]
            [:map [:strength :int]
             [:armor :int]
             [:weapons [:vector :string]]]]]
   [:inventory [:map-of :keyword
                [:or
                 [:map [:name :string]
                  [:damage :int]
                  [:enchantments [:set :keyword]]]
                 [:maybe [:map [:effect :string]
                          [:duration :int]]]]]]
   [:guild [:maybe [:map
                    [:name :string]
                    [:members [:map-of :string
                               [:map [:role [:enum :leader :officer :member]]
                                [:joined inst?]]]]]]]])

(def Company
  [:map
   [:headquarters [:map
                   [:address [:map
                              [:street :string]
                              [:city :string]
                              [:country [:enum "US" "UK" "DE" "JP"]]]]
                   [:contacts [:map-of [:enum :phone :email :fax] :string]]]]
   [:departments [:map-of :string
                  [:map
                   [:manager [:map
                              [:id uuid?]
                              [:profile [:map
                                         [:name :string]
                                         [:credentials [:set :keyword]]]]]]
                   [:employees [:vector
                                [:map
                                 [:id uuid?]
                                 [:role [:or
                                         [:map [:skills [:set :keyword]]
                                          [:projects [:vector [:maybe :string]]]]
                                         [:map [:territory [:enum :north :south :east :west]]
                                          [:clients [:map-of :string
                                                     [:maybe [:map
                                                              [:industry :string]
                                                              [:revenue number?]]]]]]]]
                                 [:compensation [:or
                                                 number?
                                                 [:map [:base number?]
                                                  [:bonus [:maybe number?]]
                                                  [:equity [:set :keyword]]]]]]]]]]]
   [:financial [:map
                [:quarters [:map-of :int
                            [:map
                             [:revenue number?]
                             [:expenses [:map-of :keyword number?]]
                             [:investments [:vector
                                            [:or
                                             [:map [:symbol :string]
                                              [:shares :int]]
                                             [:map [:issuer :string]
                                              [:maturity inst?]]]]]]]]
                [:audits [:map-of inst?
                          [:maybe [:map
                                   [:firm :string]
                                   [:findings [:vector :string]]]]]]]]])

(def Experiment
  [:map
   [:id :string]
   [:metadata [:map
               [:title :string]
               [:researchers [:vector
                              [:map
                               [:name :string]
                               [:institution :string]
                               [:credentials [:set [:enum :phd :masters :postdoc]]]]]]
               [:funding [:maybe [:map
                                  [:source [:enum :government :private :university]]
                                  [:amount number?]]]]]]
   [:methodology [:map
                  [:phases [:vector
                            [:map
                             [:name :string]
                             [:duration :int]
                             [:equipment [:map-of :keyword
                                          [:or
                                           [:map [:precision number?]
                                            [:calibration inst?]]
                                           [:map [:specs [:map
                                                          [:cpu :string]
                                                          [:memory :int]
                                                          [:storage :int]]]]]]]
                             [:procedures [:vector
                                           [:or
                                            :string
                                            [:map [:steps [:vector :string]]
                                             [:parameters [:map-of :keyword
                                                           [:or number? :string [:vector number?]]]]]]]]]]]
                  [:controls [:maybe [:map-of :string
                                      [:map
                                       [:variables [:set :keyword]]
                                       [:baseline [:maybe number?]]]]]]]]
   [:results [:map-of :string
              [:map
               [:datasets [:vector
                           [:map
                            [:format [:enum :csv :json :xml]]
                            [:size :int]
                            [:analysis [:maybe [:map
                                                [:method :string]
                                                [:confidence number?]
                                                [:p_value [:maybe number?]]]]]]]]
               [:visualizations [:maybe [:map-of :keyword
                                         [:map
                                          [:type [:enum :chart :graph :heatmap]]
                                          [:data_points :int]]]]]]]]])