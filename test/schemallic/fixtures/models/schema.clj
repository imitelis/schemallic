(ns schemallic.fixtures.models.schema
  (:require
   [schema.core :as s]
   [schemallic.fixtures.utils :refer [arity-1-fn? auth-valid?
                                      behavior-state-valid? custom-string-fn
                                      function-valid? input-value-valid?
                                      metadata-value-valid?
                                      params-value-valid?
                                      property-value-valid?
                                      response-validator? username-valid?
                                      valid-auth-fn? version-string?]]))

;; Primitive types
(def PrimStr s/Str)
(def PrimInt s/Int)
(def PrimNum s/Num)
(def PrimBool s/Bool)
(def PrimSymbol s/Symbol)
(def PrimKeyword s/Keyword)
(def PrimUuid s/Uuid)
(def PrimAny s/Any)

;; Basic schemas
(def EnumVal (s/enum :a :b :c))
(def EqVal (s/eq "hello"))
(def MaybeVal (s/maybe PrimStr))
(def ConditionalVal (s/conditional string? PrimStr number? PrimInt))
(def SetVal #{PrimStr})
(def VectorVal [PrimStr])
(def TupleVal [PrimStr PrimInt PrimBool])
(def MapVal {:name PrimStr :age PrimInt})
(def NestedMapVal {:user {:name PrimStr :age PrimInt} :active PrimBool})
(def MapOfVal {s/Keyword PrimStr})
(def NestedMapOfVal {s/Keyword {s/Keyword PrimStr}})
(def FnVal fn?)
(def RegexVal #"[a-z]+")

;; Function predicates
(def CustomFn custom-string-fn)
(def NumberFn pos?)
(def CollectionFn coll?)

;; Nested complex
(def PersonAge (s/conditional
                #(< % 18) (s/enum :child :teen)
                #(>= % 18) (s/enum :adult :senior)))

(def Animal {:type (s/enum :dog :cat :bird)
             :name s/Str
             :age (s/maybe s/Int)
             :owner (s/maybe {:name s/Str :phone s/Str})})

(def Employee {:id s/Uuid
               :personal {:name s/Str
                          :email s/Str
                          :address {:street s/Str
                                    :city s/Str
                                    :zipcode #"\d{5}"}}
               :role (s/enum :manager :developer :designer)
               :skills #{s/Keyword}
               :salary (s/conditional pos? s/Num)})

(def OrderItem [s/Str s/Int s/Num])

(def Order {:id s/Str
            :customer {:name s/Str :tier (s/enum :bronze :silver :gold)}
            :items [OrderItem]
            :shipping (s/maybe {:method (s/enum :standard :express)
                                :address s/Str})
            :total s/Num})

(def Project {:name s/Str
              :type (s/conditional
                     #(= % :web) {:framework (s/enum :react :vue :angular)
                                  :backend (s/maybe (s/enum :node :python :java))}
                     #(= % :mobile) {:platform (s/enum :ios :android :crossplatform)
                                     :language (s/enum :swift :kotlin :dart)})
              :team #{s/Str}
              :deadline (s/maybe s/Inst)})

(def Grade (s/conditional
            number? (s/conditional #(and (>= % 0) (<= % 100)) s/Num)
            string? (s/enum "A" "B" "C" "D" "F")))

(def Course {:code s/Str
             :title s/Str
             :credits s/Int
             :instructor (s/maybe s/Str)})

(def Student {:id s/Int
              :info {:name s/Str
                     :email #".*@.*\..*"
                     :year (s/enum 1 2 3 4)}
              :courses {s/Str Course}
              :grades {s/Str Grade}
              :gpa (s/maybe s/Num)})

;; Function complex
(def ConfigValidator
  {:service_name (s/eq 'user-service)
   :port pos-int?
   :db_config (s/maybe {:host s/Str
                        :port (s/eq 5432)
                        :ssl (s/conditional true? (s/eq :required)
                                            false? (s/eq :disabled))})
   :auth_fn (s/maybe valid-auth-fn?)
   :log_level (s/enum :debug :info :warn :error)})

(def UserProfile
  {:id s/Uuid
   :username username-valid?
   :status (s/enum 'active)
   :permissions #{(s/enum :read :write :admin)}
   :metadata (s/maybe {s/Keyword metadata-value-valid?})
   :created_at s/Inst
   :validator_fn (s/maybe fn?)})

(def APIEndpoint
  {:path s/Str
   :method (s/eq 'POST)
   :handler fn?
   :middleware [(s/maybe fn?)]
   :validation
   {:params (s/maybe {s/Keyword params-value-valid?})
    :response_validator (s/maybe response-validator?)}
   :auth auth-valid?})

(def GameEntity
  {:entity_type (s/enum 'player 'npc 'item 'terrain)
   :id s/Uuid
   :position {:x number?
              :y number?
              :z (s/maybe number?)}
   :properties {s/Keyword property-value-valid?}
   :behavior (s/maybe {:ai_fn (s/maybe fn?)
                       :trigger_condition (s/eq 'on_interaction)
                       :state behavior-state-valid?})
   :metadata (s/maybe {:creator (s/eq 'system)
                       :version version-string?
                       :tags #{s/Symbol}})})

(def WorkflowStep
  {:step_id s/Symbol
   :type (s/enum 'transform 'validate 'aggregate)
   :function function-valid?
   :inputs [(s/maybe {s/Keyword input-value-valid?})]
   :output_validator (s/maybe arity-1-fn?)
   :error_handler (s/eq 'default)})

;; Medium complex
(def Product {:sku (s/eq "PROD-001")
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

(def APIConfig {:service_name (s/eq "user-service")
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

(def Post {:id s/Uuid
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

(def Leaderboard {:game_id (s/eq "BATTLE_ROYALE_2024")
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

(def IoTDevice {:device_id s/Uuid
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

;; Ultra complex
(def GameCharacter {:id s/Uuid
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

(def Company {:headquarters {:address {:street s/Str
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

(def Experiment {:id s/Str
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