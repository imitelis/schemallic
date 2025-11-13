(ns schemallic.core-test
  (:require
   [schema.core :as s]
   [schemallic.core :refer [schema->malli]]
   [schemallic.helpers :refer [malli=]]))

;; Primitive type tests
(def sStr s/Str)
(def mStr [:string])
(schema->malli sStr)
(= mStr (schema->malli sStr))

(def sInt s/Int)
(def mInt [:int])
(schema->malli sInt)
(= mInt (schema->malli sInt))

(def sNum s/Num)
(def mNum [:float])
(schema->malli sNum)
(= mNum (schema->malli sNum))

(def sBool s/Bool)
(def mBool [:boolean])
(schema->malli sBool)
(= mBool (schema->malli sBool))

(def sKeyword s/Keyword)
(def mKeyword [:keyword])
(schema->malli sKeyword)
(= mKeyword (schema->malli sKeyword))

(def sUuid s/Uuid)
(def mUuid [:uuid])
(schema->malli sUuid)
(= mUuid (schema->malli sUuid))

(def sAny s/Any)
(def mAny [:any])
(schema->malli sAny)
(= mAny (schema->malli sAny))

;; Enum test
(def sEnum (s/enum :a :b :c))
(def mEnum [:enum :c :b :a])
(schema->malli sEnum)
(= mEnum (schema->malli sEnum))

;; Eq test
(def sEqVal (s/eq "hello"))
(def mEqVal [:eq "hello"])
(schema->malli sEqVal)
(= mEqVal (schema->malli sEqVal))

;; Maybe test
(def sMaybe (s/maybe s/Str))
(def mMaybe [:maybe :string])
(schema->malli sMaybe)
(= mMaybe (schema->malli sMaybe))

;; Conditional test
(def sConditional (s/conditional string? s/Str number? s/Int))
(def mConditional [:or :string :int])
(schema->malli sConditional)
(= mConditional (schema->malli sConditional))

;; Set test
(def sSet #{s/Str})
(def mSet [:set :string])
(schema->malli sSet)
(= mSet (schema->malli sSet))

;; Vector test - single element
(def sVector [s/Str])
(def mVector [:vector :string])
(schema->malli sVector)
(= mVector (schema->malli sVector))

;; Vector test - tuple
(def sTuple [s/Str s/Int s/Bool])
(def mTuple [:tuple :string :int :boolean])
(schema->malli sTuple)
(= mTuple (schema->malli sTuple))

;; Map test - simple
(def sMap {:name s/Str :age s/Int})
(def mMap [:map [:name :string] [:age :int]])
(schema->malli sMap)
(= mMap (schema->malli sMap))

;; Map test - nested
(def sNestedMap {:user {:name s/Str :age s/Int} :active s/Bool})
(def mNestedMap [:map [:user [:map [:name :string] [:age :int]]] [:active :boolean]])
(schema->malli sNestedMap)
(= mNestedMap (schema->malli sNestedMap))

;; Function predicate test
(def sFn string?)
(def mFn [:fn string?])
(schema->malli sFn)
(= mFn (schema->malli sFn))

;; Regex test
(def sRegex #"[a-z]+")
(def mRegex [:re #"[a-z]+"])
(malli= [:re #"[a-z]+"] [:re #"[a-z]+"])
(schema->malli sRegex)
(malli= mRegex (schema->malli sRegex))

;; Complex nested structures

;; Nested conditional with maybe
(def sPersonAge (s/conditional
                 #(< % 18) (s/enum :child :teen)
                 #(>= % 18) (s/enum :adult :senior)))
(def mPersonAge [:or [:enum :child :teen] [:enum :adult :senior]])
(schema->malli sPersonAge)
(malli= mPersonAge (schema->malli sPersonAge))

;; Animal with nested conditionals and maybes
(def sAnimal {:type (s/enum :dog :cat :bird)
              :name s/Str
              :age (s/maybe s/Int)
              :owner (s/maybe {:name s/Str :phone s/Str})})
(def mAnimal [:map
              [:type [:enum :dog :cat :bird]]
              [:name :string]
              [:age [:maybe :int]]
              [:owner [:maybe [:map [:name :string] [:phone :string]]]]])
(schema->malli sAnimal)
(malli= mAnimal (schema->malli sAnimal))

;; Employee with complex nesting
(def sEmployee
  {:id s/Uuid
   :personal {:name s/Str
              :email s/Str
              :address {:street s/Str
                        :city s/Str
                        :zipcode #"\d{5}"}}
   :role (s/enum :manager :developer :designer)
   :skills #{s/Keyword}
   :salary (s/conditional pos? s/Num)})
(def mEmployee
  [:map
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
(schema->malli sEmployee)
(malli= mEmployee (schema->malli sEmployee))

;; Order system with tuples and nested structures
(def sOrderItem [s/Str s/Int s/Num])
(def mOrderItem [:tuple :string :int :float])
(schema->malli sOrderItem)
(malli= mOrderItem (schema->malli sOrderItem))

(def sOrder {:id s/Str
             :customer {:name s/Str :tier (s/enum :bronze :silver :gold)}
             :items [sOrderItem]
             :shipping (s/maybe {:method (s/enum :standard :express)
                                 :address s/Str})
             :total s/Num})
(def mOrder [:map
             [:id :string]
             [:customer [:map [:name :string] [:tier [:enum :bronze :silver :gold]]]]
             [:items [:vector [:tuple :string :int :float]]]
             [:shipping [:maybe [:map
                                 [:method [:enum :standard :express]]
                                 [:address :string]]]]
             [:total :float]])
(schema->malli sOrder)
(malli= mOrder (schema->malli sOrder))

;; Project with deeply nested conditionals
(def sProject {:name s/Str
               :type (s/conditional
                      #(= % :web) {:framework (s/enum :react :vue :angular)
                                   :backend (s/maybe (s/enum :node :python :java))}
                      #(= % :mobile) {:platform (s/enum :ios :android :crossplatform)
                                      :language (s/enum :swift :kotlin :dart)})
               :team #{s/Str}
               :deadline (s/maybe s/Inst)})
(def mProject [:map
               [:name :string]
               [:type [:or
                       [:map [:framework [:enum :react :vue :angular]]
                        [:backend [:maybe [:enum :node :python :java]]]]
                       [:map [:platform [:enum :ios :android :crossplatform]]
                        [:language [:enum :swift :kotlin :dart]]]]]
               [:team [:set :string]]
               [:deadline [:maybe :time/instant]]])
(schema->malli sProject)
(malli= mProject (schema->malli sProject))

;; University system with multiple nesting levels
(def sGrade (s/conditional
             number? (s/conditional #(and (>= % 0) (<= % 100)) s/Num)
             string? (s/enum "A" "B" "C" "D" "F")))
(def mGrade [:or :float [:enum "A" "B" "C" "D" "F"]])
(schema->malli sGrade)
(malli= mGrade (schema->malli sGrade))

(def sCourse {:code s/Str
              :title s/Str
              :credits s/Int
              :instructor (s/maybe s/Str)})
(def mCourse [:map
              [:code :string]
              [:title :string]
              [:credits :int]
              [:instructor [:maybe :string]]])
(schema->malli sCourse)
(malli= mCourse (schema->malli sCourse))

(def sStudent {:id s/Int
               :info {:name s/Str
                      :email #".*@.*\..*"
                      :year (s/enum 1 2 3 4)}
               :courses {s/Str sCourse}
               :grades {s/Str sGrade}
               :gpa (s/maybe s/Num)})
(def mStudent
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
   [:grades [:map-of :string mGrade]]
   [:gpa [:maybe :float]]])
(schema->malli sStudent)
(malli= mStudent (schema->malli sStudent))

;; Medium complexity examples with diverse schema types

;; E-commerce product catalog with mixed schema types
(def sProduct
  {:sku (s/eq "PROD-001")
   :name s/Str
   :category (s/enum :electronics :clothing :books :home)
   :price s/Num
   :availability (s/conditional
                  #(> % 0) {:in_stock s/Int
                           :warehouse (s/enum :east :west :central)}
                  #(= % 0) (s/eq :out_of_stock))
   :tags #{s/Keyword}
   :metadata {:created s/Inst
             :updated (s/maybe s/Inst)
             :validation_fn (s/eq pos?)
             :image_pattern #"^https://.*\.(jpg|png)$"}})

(def mProduct
  [:map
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

(schema->malli sProduct)
(malli= mProduct (schema->malli sProduct))

;; API configuration with function validators and regex patterns
(def sAPIConfig
  {:service_name (s/eq "user-service")
   :version #"v\d+\.\d+\.\d+"
   :endpoints {s/Keyword {:method (s/enum :GET :POST :PUT :DELETE)
                         :path s/Str
                         :auth_required s/Bool
                         :rate_limit (s/maybe s/Int)
                         :validator_fn (s/conditional
                                       fn? (s/eq string?)
                                       nil? (s/eq nil))}}
   :databases [(s/conditional
               #(= (:type %) :postgres) {:host s/Str
                                        :port (s/eq 5432)
                                        :ssl_mode (s/enum :require :prefer :disable)}
               #(= (:type %) :redis) {:host s/Str
                                     :port (s/eq 6379)
                                     :cluster s/Bool})]
   :features #{(s/enum :logging :metrics :tracing :caching)}
   :environment (s/eq :production)})

(def mAPIConfig
  [:map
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

(schema->malli sAPIConfig)
(malli= mAPIConfig (schema->malli sAPIConfig))

;; Social media post with rich validation
(def sPost
  {:id s/Uuid
   :author {:username #"^[a-zA-Z0-9_]{3,20}$"
           :display_name s/Str
           :verified s/Bool
           :follower_count (s/conditional pos? s/Int)}
   :content {:text s/Str
            :mentions [#"^@[a-zA-Z0-9_]+$"]
            :hashtags #{s/Keyword}
            :media (s/maybe [(s/conditional
                             #(= (:type %) :image) {:url #"^https://.*\.(jpg|png|gif)$"
                                                   :alt_text (s/maybe s/Str)
                                                   :dimensions {:width s/Int :height s/Int}}
                             #(= (:type %) :video) {:url #"^https://.*\.(mp4|webm)$"
                                                   :duration s/Num
                                                   :thumbnail #"^https://.*\.jpg$"})])}
   :engagement {:likes s/Int
               :shares s/Int
               :comments_enabled s/Bool}
   :visibility (s/enum :public :followers :private)
   :created_at s/Inst
   :expires_at (s/maybe s/Inst)})

(def mPost
  [:map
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

(schema->malli sPost)
(malli= mPost (schema->malli sPost))

;; Gaming leaderboard with complex scoring
(def sLeaderboard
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
                     #(>= % 2000) {:value s/Int
                                  :confidence s/Num
                                  :tier (s/eq :master)}
                     #(< % 2000) s/Int)
             :last_active s/Inst}]
   :metadata {:updated_at s/Inst
             :version #"^\d+\.\d+$"
             :region (s/enum :na :eu :asia :oce)
             :mode (s/enum :solo :duo :squad)}})

(def mLeaderboard
  [:map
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

(schema->malli sLeaderboard)
(malli= mLeaderboard (schema->malli sLeaderboard))

;; IoT device configuration with sensor data
(def sIoTDevice
  {:device_id s/Uuid
   :model (s/eq "SENSOR_PRO_V3")
   :firmware #"^\d+\.\d+\.\d+$"
   :location {:building s/Str
             :floor s/Int
             :coordinates {:lat s/Num :lng s/Num}
             :zone (s/enum :office :warehouse :lobby :parking)}
   :sensors {s/Keyword (s/conditional
                       #(= % :temperature) {:unit (s/eq :celsius)
                                           :range {:min (s/eq -40) :max (s/eq 85)}
                                           :precision s/Num}
                       #(= % :humidity) {:unit (s/eq :percent)
                                        :calibration_date s/Inst}
                       #(= % :motion) {:sensitivity (s/enum :low :medium :high)
                                      :detection_range s/Int})}
   :network {:protocol (s/enum :wifi :ethernet :lora)
            :security {:encryption (s/eq :aes256)
                      :certificate #"^-----BEGIN CERTIFICATE-----.*"}}
   :status (s/conditional
           #(= % :active) {:uptime s/Int
                          :last_heartbeat s/Inst}
           #(= % :maintenance) {:reason s/Str
                               :scheduled_return s/Inst}
           #(= % :offline) (s/eq :connection_lost))})

(def mIoTDevice
  [:map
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

(schema->malli sIoTDevice)
(malli= mIoTDevice (schema->malli sIoTDevice))

;; Ultra complex nested scenarios

;; Gaming system with extreme nesting
(def sGameCharacter
  {:id s/Uuid
   :profile {:username s/Str
             :level s/Int
             :class (s/enum :warrior :mage :archer :rogue)}
   :stats (s/conditional
           #(= (:class %) :mage) {:intelligence s/Int
                                  :mana s/Int
                                  :spells #{(s/enum :fireball :heal :teleport)}}
           #(= (:class %) :warrior) {:strength s/Int
                                     :armor s/Int
                                     :weapons [s/Str]})
   :inventory {s/Keyword (s/conditional
                          #(= % :weapon) {:name s/Str
                                          :damage s/Int
                                          :enchantments #{s/Keyword}}
                          #(= % :potion) (s/maybe {:effect s/Str
                                                   :duration s/Int}))}
   :guild (s/maybe {:name s/Str
                    :members {s/Str {:role (s/enum :leader :officer :member)
                                     :joined s/Inst}}})})

(def mGameCharacter
  [:map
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

(schema->malli sGameCharacter)
(malli= mGameCharacter (schema->malli sGameCharacter))

;; Enterprise system with maximum complexity
(def sCompany
  {:headquarters {:address {:street s/Str
                            :city s/Str
                            :country (s/enum "US" "UK" "DE" "JP")}
                  :contacts {(s/enum :phone :email :fax) s/Str}}
   :departments {s/Str {:manager {:id s/Uuid
                                  :profile {:name s/Str
                                            :credentials #{s/Keyword}}}
                        :employees [{:id s/Uuid
                                     :role (s/conditional
                                            #(contains? #{:dev :qa} %) {:skills #{s/Keyword}
                                                                        :projects [(s/maybe s/Str)]}
                                            #(= % :sales) {:territory (s/enum :north :south :east :west)
                                                           :clients {s/Str (s/maybe {:industry s/Str
                                                                                     :revenue s/Num})}})
                                     :compensation (s/conditional
                                                    number? s/Num
                                                    map? {:base s/Num
                                                          :bonus (s/maybe s/Num)
                                                          :equity #{s/Keyword}})}]}}
   :financial {:quarters {s/Int {:revenue s/Num
                                 :expenses {s/Keyword s/Num}
                                 :investments [(s/conditional
                                                #(= (:type %) :stock) {:symbol s/Str
                                                                       :shares s/Int}
                                                #(= (:type %) :bond) {:issuer s/Str
                                                                      :maturity s/Inst})]}}
               :audits {s/Inst (s/maybe {:firm s/Str
                                         :findings [s/Str]})}}})

(def mCompany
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

(schema->malli sCompany)
(malli= mCompany (schema->malli sCompany))

;; Scientific research platform with recursive structures
(def sExperiment
  {:id s/Str
   :metadata {:title s/Str
              :researchers [{:name s/Str
                             :institution s/Str
                             :credentials #{(s/enum :phd :masters :postdoc)}}]
              :funding (s/maybe {:source (s/enum :government :private :university)
                                 :amount s/Num})}
   :methodology {:phases [{:name s/Str
                           :duration s/Int
                           :equipment {s/Keyword (s/conditional
                                                  #(= (:category %) :measurement) {:precision s/Num
                                                                                   :calibration s/Inst}
                                                  #(= (:category %) :computation) {:specs {:cpu s/Str
                                                                                           :memory s/Int
                                                                                           :storage s/Int}})}
                           :procedures [(s/conditional
                                         string? s/Str
                                         map? {:steps [s/Str]
                                               :parameters {s/Keyword (s/conditional
                                                                       number? s/Num
                                                                       string? s/Str
                                                                       coll? [s/Num])}})]}]
                 :controls (s/maybe {s/Str {:variables #{s/Keyword}
                                            :baseline (s/maybe s/Num)}})}
   :results {s/Str {:datasets [{:format (s/enum :csv :json :xml)
                                :size s/Int
                                :analysis (s/maybe {:method s/Str
                                                    :confidence s/Num
                                                    :p_value (s/maybe s/Num)})}]
                    :visualizations (s/maybe {s/Keyword {:type (s/enum :chart :graph :heatmap)
                                                         :data_points s/Int}})}}})

(def mExperiment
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

(schema->malli sExperiment)
(malli= mExperiment (schema->malli sExperiment))
