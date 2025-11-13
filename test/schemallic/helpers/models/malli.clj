(ns schemallic.helpers.models.malli)

;; Primitive types
(def Str [:string])
(def Int [:int])
(def Num [:float])
(def Bool [:boolean])
(def Keyword [:keyword])
(def Uuid [:uuid])
(def Any [:any])

;; Basic schemas
(def Enum [:enum :c :b :a])
(def EqVal [:eq "hello"])
(def Maybe [:maybe :string])
(def Conditional [:or :string :int])
(def Set [:set :string])
(def Vector [:vector :string])
(def Tuple [:tuple :string :int :boolean])
(def Map [:map [:name :string] [:age :int]])
(def NestedMap [:map [:user [:map [:name :string] [:age :int]]] [:active :boolean]])
(def Fn [:fn string?])
(def Regex [:re #"[a-z]+"])

;; Complex nested structures
(def PersonAge [:or [:enum :child :teen] [:enum :adult :senior]])

(def Animal [:map
             [:type [:enum :dog :cat :bird]]
             [:name :string]
             [:age [:maybe :int]]
             [:owner [:maybe [:map [:name :string] [:phone :string]]]]])

(def Employee [:map
               [:id :uuid]
               [:personal [:map
                           [:name :string]
                           [:email :string]
                           [:address [:map
                                      [:street :string]
                                      [:city :string]
                                      [:zipcode [:re #"\d{5}"]]]]]]
               [:role [:enum :manager :developer :designer]]
               [:skills [:set :keyword]]
               [:salary :float]])

(def OrderItem [:tuple :string :int :float])

(def Order [:map
            [:id :string]
            [:customer [:map [:name :string] [:tier [:enum :bronze :silver :gold]]]]
            [:items [:vector [:tuple :string :int :float]]]
            [:shipping [:maybe [:map
                                [:method [:enum :standard :express]]
                                [:address :string]]]]
            [:total :float]])

(def Project [:map
              [:name :string]
              [:type [:or
                      [:map [:framework [:enum :react :vue :angular]]
                       [:backend [:maybe [:enum :node :python :java]]]]
                      [:map [:platform [:enum :ios :android :crossplatform]]
                       [:language [:enum :swift :kotlin :dart]]]]]
              [:team [:set :string]]
              [:deadline [:maybe :time/instant]]])

(def Grade [:or :float [:enum "A" "B" "C" "D" "F"]])

(def Course [:map
             [:code :string]
             [:title :string]
             [:credits :int]
             [:instructor [:maybe :string]]])

(def Student [:map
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
              [:gpa [:maybe :float]]])

;; Medium complexity examples
(def Product [:map
              [:sku [:eq "PROD-001"]]
              [:name :string]
              [:category [:enum :electronics :clothing :books :home]]
              [:price :float]
              [:availability [:or
                              [:map [:in_stock :int]
                               [:warehouse [:enum :east :west :central]]]
                              [:eq :out_of_stock]]]
              [:tags [:set :keyword]]
              [:metadata [:map
                          [:created :time/instant]
                          [:updated [:maybe :time/instant]]
                          [:validation_fn [:eq pos?]]
                          [:image_pattern [:re #"^https://.*\.(jpg|png)$"]]]]])

(def APIConfig [:map
                [:service_name [:eq "user-service"]]
                [:version [:re #"v\d+\.\d+\.\d+"]]
                [:endpoints [:map-of :keyword
                             [:map
                              [:method [:enum :GET :POST :PUT :DELETE]]
                              [:path :string]
                              [:auth_required :boolean]
                              [:rate_limit [:maybe :int]]
                              [:validator_fn [:or
                                              [:eq string?]
                                              [:eq nil]]]]]]
                [:databases [:vector
                             [:or
                              [:map [:host :string]
                               [:port [:eq 5432]]
                               [:ssl_mode [:enum :require :prefer :disable]]]
                              [:map [:host :string]
                               [:port [:eq 6379]]
                               [:cluster :boolean]]]]]
                [:features [:set [:enum :logging :metrics :tracing :caching]]]
                [:environment [:eq :production]]])

(def Post [:map
           [:id :uuid]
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
                                         [:duration :float]
                                         [:thumbnail [:re #"^https://.*\.jpg$"]]]]]]]]]
           [:engagement [:map
                         [:likes :int]
                         [:shares :int]
                         [:comments_enabled :boolean]]]
           [:visibility [:enum :public :followers :private]]
           [:created_at :time/instant]
           [:expires_at [:maybe :time/instant]]])

(def Leaderboard [:map
                  [:game_id [:eq "BATTLE_ROYALE_2024"]]
                  [:season :int]
                  [:entries [:vector
                             [:map
                              [:player [:map
                                        [:id :uuid]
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
                                         [:confidence :float]
                                         [:tier [:eq :master]]]
                                        :int]]
                              [:last_active :time/instant]]]]
                  [:metadata [:map
                              [:updated_at :time/instant]
                              [:version [:re #"^\d+\.\d+$"]]
                              [:region [:enum :na :eu :asia :oce]]
                              [:mode [:enum :solo :duo :squad]]]]])

(def IoTDevice [:map
                [:device_id :uuid]
                [:model [:eq "SENSOR_PRO_V3"]]
                [:firmware [:re #"^\d+\.\d+\.\d+$"]]
                [:location [:map
                            [:building :string]
                            [:floor :int]
                            [:coordinates [:map [:lat :float] [:lng :float]]]
                            [:zone [:enum :office :warehouse :lobby :parking]]]]
                [:sensors [:map-of :keyword
                           [:or
                            [:map [:unit [:eq :celsius]]
                             [:range [:map [:min [:eq -40]] [:max [:eq 85]]]]
                             [:precision :float]]
                            [:map [:unit [:eq :percent]]
                             [:calibration_date :time/instant]]
                            [:map [:sensitivity [:enum :low :medium :high]]
                             [:detection_range :int]]]]]
                [:network [:map
                           [:protocol [:enum :wifi :ethernet :lora]]
                           [:security [:map
                                       [:encryption [:eq :aes256]]
                                       [:certificate [:re #"^-----BEGIN CERTIFICATE-----.*"]]]]]]
                [:status [:or
                          [:map [:uptime :int]
                           [:last_heartbeat :time/instant]]
                          [:map [:reason :string]
                           [:scheduled_return :time/instant]]
                          [:eq :connection_lost]]]])

;; Ultra complex examples
(def GameCharacter [:map
                    [:id :uuid]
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
                                                 [:joined :time/instant]]]]]]]])

(def Company [:map
              [:headquarters [:map
                              [:address [:map
                                         [:street :string]
                                         [:city :string]
                                         [:country [:enum "US" "UK" "DE" "JP"]]]]
                              [:contacts [:map-of [:enum :phone :email :fax] :string]]]]
              [:departments [:map-of :string
                             [:map
                              [:manager [:map
                                         [:id :uuid]
                                         [:profile [:map
                                                    [:name :string]
                                                    [:credentials [:set :keyword]]]]]]
                              [:employees [:vector
                                           [:map
                                            [:id :uuid]
                                            [:role [:or
                                                    [:map [:skills [:set :keyword]]
                                                     [:projects [:vector [:maybe :string]]]]
                                                    [:map [:territory [:enum :north :south :east :west]]
                                                     [:clients [:map-of :string
                                                                [:maybe [:map
                                                                         [:industry :string]
                                                                         [:revenue :float]]]]]]]]
                                            [:compensation [:or
                                                            :float
                                                            [:map [:base :float]
                                                             [:bonus [:maybe :float]]
                                                             [:equity [:set :keyword]]]]]]]]]]]
              [:financial [:map
                           [:quarters [:map-of :int
                                       [:map
                                        [:revenue :float]
                                        [:expenses [:map-of :keyword :float]]
                                        [:investments [:vector
                                                       [:or
                                                        [:map [:symbol :string]
                                                         [:shares :int]]
                                                        [:map [:issuer :string]
                                                         [:maturity :time/instant]]]]]]]]
                           [:audits [:map-of :time/instant
                                     [:maybe [:map
                                              [:firm :string]
                                              [:findings [:vector :string]]]]]]]]])

(def Experiment [:map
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
                                                [:amount :float]]]]]]
                 [:methodology [:map
                                [:phases [:vector
                                          [:map
                                           [:name :string]
                                           [:duration :int]
                                           [:equipment [:map-of :keyword
                                                        [:or
                                                         [:map [:precision :float]
                                                          [:calibration :time/instant]]
                                                         [:map [:specs [:map
                                                                        [:cpu :string]
                                                                        [:memory :int]
                                                                        [:storage :int]]]]]]]
                                           [:procedures [:vector
                                                         [:or
                                                          :string
                                                          [:map [:steps [:vector :string]]
                                                           [:parameters [:map-of :keyword
                                                                         [:or :float :string [:vector :float]]]]]]]]]]]
                                [:controls [:maybe [:map-of :string
                                                    [:map
                                                     [:variables [:set :keyword]]
                                                     [:baseline [:maybe :float]]]]]]]]
                 [:results [:map-of :string
                            [:map
                             [:datasets [:vector
                                         [:map
                                          [:format [:enum :csv :json :xml]]
                                          [:size :int]
                                          [:analysis [:maybe [:map
                                                              [:method :string]
                                                              [:confidence :float]
                                                              [:p_value [:maybe :float]]]]]]]]
                             [:visualizations [:maybe [:map-of :keyword
                                                       [:map
                                                        [:type [:enum :chart :graph :heatmap]]
                                                        [:data_points :int]]]]]]]]])