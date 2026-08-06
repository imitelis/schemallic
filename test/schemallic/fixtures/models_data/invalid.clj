(ns schemallic.fixtures.models-data.invalid
  (:require
   [schemallic.core :as s]))

;; Primitive types
(def prim-str 123)
(def prim-int "not-an-int")
(def prim-num "not-a-num")
(def prim-bool "true")
(def prim-keyword "keyword")
(def prim-symbol "sym")
(def prim-uuid "not-a-uuid")
;; (def prim-any nil)

;; Basic predicates
(def pred-positive-int -5)
(def pred-non-empty-string "")
(def pred-long-string "short")
(def pred-even-number 23)
(def pred-valid-email "not-an-email")

;; Nested predicates  
(def pred-user {:id "not-int" :age -5 :name ""})
(def pred-user-scores {:age -1 :scores [-10 20]})
(def pred-coordinate {:x "not-number" :y 20.3 :z -5})
(def pred-vector-of-bounded-ints [150 25 200])
(def pred-product
  {:name 123
   :price -10
   :category "not-keyword"
   :tags "not-set"})

;; Complex predicates
(def pred-user-profile
  {:user {:age 16
          :email "invalid-email"
          :scores [150 -5]}
   :meta {:active "not-boolean"
          :created "not-date"}})

(def pred-game-character
  {:id "not-uuid"
   :stats {:level -5
           :experience -100
           :health 150}
   :inventory "not-map"})

(def pred-api-endpoint
  {:path 123
   :method :invalid
   :handler "not-function"
   :middleware "not-vector"
   :auth "not-boolean"})

(def pred-order-item
  {:product 123
   :quantity -1
   :price -10
   :discount 1.5})

(def pred-complex-order
  {:id 123
   :customer {:name ""
              :email "bad-email"}
   :items "not-vector"
   :total -50
   :status :invalid-status})

;; Basic cond-pre
(def cond-pre-int-or-c "not-an-int")
(def cond-pre-a-map-or-c-map {:a "wrong-type"})

;; Nested cond-pre
(def cond-pre-idk [])
(def cond-pre-username {:username 123 :active "yes"})
(def cond-pre-pet {:dog {:name 123 :breed 456}})
(def cond-pre-mixed {:user {:id "wrong" :name 42}})

;; Complex cond-pre
(def cond-pre-profile
  {:guest {:nickname 123 :active "no"}})

(def cond-pre-user-settings
  {:profile {:username 1
             :age "young"
             :emails [123 "invalid-email"]}
   :preferences {:theme "dark"
                 :notifications "yes"}})

(def cond-pre-game-stats
  {:player {:id "not-a-uuid"
            :level -5
            :achievements [true 123]}
   :inventory {:sword "broken" :shield nil}})

(def cond-pre-api-route
  {:endpoint {:url 123
              :method :patch
              :handler "not-a-fn"}
   :security {:authenticated "yes"
              :roles ["admin" 42]}})

(def cond-pre-order-entry
  {:product {:id 123 :price -19.99 :quantity "two"}
   :discount 0.9
   :tags [123 false]})

(def cond-pre-transaction-record
  {:transaction {:id 999
                 :amount -150
                 :currency "usd"
                 :timestamp "not-a-date"}
   :status :unknown
   :notes [123 true]})

;; Literal schemas
(def lit-string "wrong-match")
(def lit-number 99)
(def lit-boolean false)
(def lit-keyword :different)
(def lit-symbol 'wrong-symbol)
(def lit-uuid #uuid "123e4567-e89b-12d3-a456-426614174000")
(def lit-inst #inst "2023-01-01T00:00:00Z")
(def lit-inst-date #inst "2023-12-31")
(def lit-inst-date-time #inst "2024-07-20T09:15:45.678Z")
(def lit-nil "not-nil")
(def lit-vector [4 5 6])
(def lit-set #{:x :y :z})
(def lit-map {:key "different" :num 99})
(def lit-empty-vector [1])
(def lit-empty-set #{:not-empty})
(def lit-empty-map {:not "empty"})

;; Mixed literals
(def lit-mixed-map {:name "Jane" :age s/Int :active true :role :admin})
(def lit-mixed-vector [2 s/Str :world true])
(def lit-mixed-set #{:admin s/Keyword :moderator})
(def lit-mixed-tuple ["admin" 42 s/Bool])

;; Nested literals
(def lit-config
  {:config {:env "dev" :debug true}
   :ports [9000 9443]
   :features #{:monitoring :alerts}})

(def lit-db-connection
  {:driver "mysql"
   :config {:host "remote-host"
            :port 3306
            :ssl_mode "disable"
            :pool_settings {:min_size 1
                            :max_size 5
                            :timeout 15}}
   :credentials {:username "different_user"
                 :password_env "WRONG_PASSWORD"
                 :cert_path "/wrong/path/client.pem"}
   :features ["basic_connection" "no_ssl"]})

(def lit-json-like
  {:$schema "https://json-schema.org/draft/2019-09/schema"
   :$id #uuid "34432ab1-37d7-44e3-a2e6-1d3664d795ec"
   :$date #inst "2023-01-02"
   :type "array"
   :required ["different" "fields"]
   :properties {"different" {:type "number"
                             :minLength 10
                             :pattern "^[0-9]+$"}
                "fields" {:type "boolean"
                          :minLength 5
                          :pattern "true|false"}}
   :additionalProperties true})

;; Definite basic
(def def-user-role {:type :admin :role :admin :name "bob" :active true :permissions #{:read :write :delete}})
(def def-api-config {:service "payment-service" :version "v2.1.0" :port 8080 :ssl_enabled true :endpoints "0" :timeout_ms 5000})
(def def-database-connection {:driver :mysql :host "0.0.0.0" :port 5432 :database "xtdb" :ssl_mode :require :pool_size 10 :connection_timeout 30})
(def def-game-settings {:game_mode :deathmatch :max_players 100 :map_name "Kings Canyon" :round_time 1800 :friendly_fire false :respawn_enabled true :server_region "east-us"})
(def def-payment-method {:provider "paypal" :currency "USD" :fee_percentage 2.9 :supported_cards ["visa" "mastercard" "amex"] :webhook_url "https://payments.com/webhook" :test_mode false})

;; Definite nested
(def def-docker-config
  {:image "apache:2.4"
   :ports ["80:8080" "443:8443"]
   :environment {:NODE_ENV "production" :API_KEY "sk-prod-abc123" :DEBUG false :MAX_CONNECTIONS 1000}
   :volumes ["/app/data:/data" "/app/logs:/var/log"]
   :networks ["backend" "frontend"]
   :restart_policy "unless-stopped"
   :healthcheck {:test ["CMD" "curl" "-f" "http://localhost/health"] :interval 30 :timeout 10 :retries 3}})

(def def-cloud-function
  {:name "process-payments"
   :runtime "nodejs18"
   :memory 512
   :timeout 300
   :triggers {:http {:methods ["POST" "PUT"] :cors true :auth_required false}
              :pubsub {:topic "order-events" :filter "eventType = 'ORDER_CREATED'"}}
   :env_vars {:DATABASE_URL "postgres://prod.db:5432/orders" :REDIS_HOST "cache.prod" :LOG_LEVEL "info"}
   :vpc_config {:subnet_ids ["subnet-abc123" "subnet-def456"] :security_group_ids ["sg-789xyz"]}})

(def def-kubernetes-deployment
  {:apiVersion "apps/v2"
   :kind "Deployment"
   :metadata {:name "user-api" :namespace "production" :labels {:app "user-api" :version "v2.1.0" :tier "backend"}}
   :spec {:replicas 3
          :selector {:matchLabels {:app "user-api"}}
          :template {:metadata {:labels {:app "user-api"}}
                     :spec {:containers [{:name "api" :image "user-api:2.1.0" :ports [{:containerPort 8080}]
                                          :env [{:name "DB_HOST" :value "postgres.prod"} {:name "DB_PORT" :value "5432"}]}]
                            :imagePullSecrets [{:name "registry-secret"}]}}}})

;; Function predicates

(def fn-custom [123 nil true {} []])
(def fn-number [-1 0 -3.5 nil "42"])
(def fn-collection 42)

;; Basic constrained
(def const-positive-int -5)
(def const-non-empty-string "")
(def const-long-string "short")
(def const-maybe-string "hi")

;; Nested constrained
(def const-vector-of-pos-ints [1 -2 3])
(def const-strict-increasing-vector [5 3 1])
(def const-coordinate {:x 10 :y 5})
(def const-user-with-min-age {:age 16 :name "Too Young"})
(def const-coordinate-container {:coords {:x 10 :y 5} :label "Bad Coords"})
(def const-user-scores {:user {:age 16 :scores [85 92]} :meta {:active true}})
(def const-user-nickname {:name 123 :nickname "hi"})
(def const-vector-of-bounded-ints [10 150 75])
(def const-optional-profile {:user {:age 25 :scores []} :meta {:active true}})
(def const-profile-with-tuples {:user {:age 30 :scores [45 150 89]} :meta {:active true}})

;; Basic schemas
(def pred-val -1)
(def cond-pre-val :no)
(def constrained-val 11)
(def eq-val "goodbye")
(def enum-val :z)
(def maybe-val 12345)
(def conditional-val 3.14)
(def fn-val "not-a-fn")
(def regex-val "123")
(def set-val #{1 2 3})
(def nested-set-val #{#{1} #{2 3}})
(def vector-val [1 2 3])
(def nested-vector-val [[1 "a"] ["b" 2]])
(def tuple-val [123 "string" false])
(def nested-tuple-val [[true "x"] ["y" false 3]])
(def map-of-val {:key1 1 :key2 2})
(def nested-map-of-val {:group1 {:k1 123} :group2 {:k2 true}})
(def map-val {:name 123 :age "30"})
(def nested-map-val {:user {:name 42 :age "25"} :active "yes"})

;; Nested schemas
(def person-age :infant)

(def animal
  {:type :dragon
   :name 123
   :age "five"
   :owner {:name 42 :phone 555}})

(def employee
  {:id "not-a-uuid"
   :personal {:name 123
              :email :email
              :address {:street nil
                        :city 42
                        :zipcode "abcde"}}
   :role :janitor
   :skills [:clojure :react]
   :salary "high"})

(def order-item ["Widget" "three" "19.99"])

(def order
  {:id 1001
   :customer {:name 42 :tier :platinum}
   :items [["Widget" "2" "19.99"]]
   :shipping {:method :overnight :address 123}
   :total "89.93"})

(def project
  {:name 123
   :type {:framework :ember
          :backend "node"}
   :team ["Alice" "Bob"]
   :deadline "2025-12-31"})

(def grade "E")

(def course
  {:code 101
   :title nil
   :credits "four"
   :instructor 123})

(def student
  {:id "123"
   :info {:name nil
          :email "invalid-email"
          :year 5}
   :courses {"CS101" {:code 101 :title nil :credits "four" :instructor 123}}
   :grades {"CS101" "E"}
   :gpa "3.75"})

;; Function complex
(def config-validator
  {:service-name 'admin-service
   :port -1
   :db-config {:host 123
               :port 3306
               :ssl :enabled}
   :auth-fn "not-a-fn"
   :log-level :verbose})

(def user-profile
  {:id "not-a-uuid"
   :username 123
   :status 'inactive
   :permissions #{:delete}
   :metadata {:key1 42}
   :created-at "2025-01-01T00:00:00Z"
   :validator-fn "not-a-fn"})

(def api-endpoint
  {:path 123
   :method 'GET
   :handler "not-a-fn"
   :middleware [42 "invalid"]
   :validation {:params {:param1 "bad-value"}
                :response-validator "not-a-fn"}
   :auth "no-auth"})

(def game-entity
  {:entity-type :alien
   :id "not-a-uuid"
   :position {:x "left" :y nil :z "high"}
   :properties {:health "high" :speed "fast"}
   :behavior {:ai-fn "not-a-fn"
              :trigger-condition :on_spawn
              :state "invalid-state"}
   :metadata {:creator 'user
              :version 1.0
              :tags ["not-symbol"]}})

(def workflow-step
  {:step-id "step1"
   :type :compute
   :function "not-a-fn"
   :inputs [{:input1 "bad"}]
   :output-validator "not-a-fn"
   :error-handler :custom})

;; Medium complex
(def product
  {:sku "WRONG-SKU"
   :name 123
   :category :food
   :price "free"
   :availability {:in-stock "many"
                  :warehouse :north}
   :tags ["electronics" 42]
   :metadata {:created "not-a-time"
              :updated "yesterday"
              :validation-fn "not-a-fn"
              :image-pattern "ftp://image.png"}})

(def api-config
  {:service-name "other-service"
   :version "version-1"
   :endpoints {:endpoint1 {:method :PATCH
                           :path 42
                           :auth-required "yes"
                           :rate-limit "none"
                           :validator-fn 123}}
   :databases [{:host 123
                :port 1234
                :ssl-mode :maybe}
               {:host "redis.local"
                :port 6378
                :cluster "unknown"}]
   :features #{:monitoring :backup}
   :environment :staging})

(def post
  {:id "not-a-uuid"
   :author {:username "!!invalid!!"
            :display-name 123
            :verified "maybe"
            :follower-count "a lot"}
   :content {:text 42
             :mentions ["invalid"]
             :hashtags [:notkeyword]
             :media [{:url "ftp://file.gif"
                      :alt-text 123
                      :dimensions {:width "wide" :height "tall"}}]}
   :engagement {:likes "many" :shares nil :comments-enabled "yes"}
   :visibility :friends-only
   :created-at "today"
   :expires-at "never"})

(def leaderboard
  {:game-id "UNKNOWN_GAME"
   :season "current"
   :entries [{:player {:id "not-uuid"
                       :username "!!!"
                       :rank-tier :legendary}
              :stats {:matches-played "many"
                      :wins -1
                      :kills "a lot"
                      :score-breakdown {:placement "first"
                                        :eliminations nil
                                        :survival-time "long"}}
              :achievements #{:winner}
              :rating "high"
              :last-active "yesterday"}]
   :metadata {:updated-at "now"
              :version "one.two"
              :region :antarctica
              :mode :team}})

(def iot-device
  {:device-id "not-uuid"
   :model "WRONG_MODEL"
   :firmware "vX.Y.Z"
   :location {:building 123
              :floor "top"
              :coordinates {:lat "north" :lng "east"}
              :zone :garden}
   :sensors {:temp {:unit :fahrenheit
                    :range {:min "low" :max "high"}
                    :precision "precise"}
             :humidity {:unit :percentage
                        :calibration-date "today"}
             :motion {:sensitivity :extreme
                      :detection-range "far"}}
   :network {:protocol :bluetooth
             :security {:encryption :none
                        :certificate "invalid-cert"}}
   :status {:uptime "a lot"
            :last-heartbeat "never"}})

;; Ultra complex
(def game-character
  {:id "not-a-uuid"
   :profile {:username 123
             :level "high"
             :class :paladin}
   :stats {:intelligence "low"
           :mana "full"
           :spells #{:lightning :freeze}}
   :inventory {:sword {:name 42
                       :damage "a lot"
                       :enchantments [:fire :ice]}}
   :guild {:name 123
           :members {"alice" {:role :king
                              :joined "yesterday"}}}})

(def company
  {:headquarters {:address {:street 123
                            :city :unknown
                            :country :FR}
                  :contacts {:phone 12345
                             :email :none
                             :fax nil}}
   :departments {"sales" {:manager {:id "uuid"
                                    :profile {:name 123
                                              :credentials [:diploma]}}
                          :employees [{:id "uuid"
                                       :role {:type 123
                                              :skills "none"
                                              :projects [123]}
                                       :compensation "lot"}]}}
   :financial {:quarters {0 {:revenue "high"
                             :expenses {:rent "expensive"}
                             :investments [{:type 123 :symbol 123 :shares "many"}
                                           {:issuer 123 :maturity "soon"}]}}
               :audits {"today" {:firm 123
                                 :findings 123}}}})

(def experiment
  {:id 123
   :metadata {:title 123
              :researchers [{:name 42
                             :institution :unknown
                             :credentials #{:bachelor}}]
              :funding {:source :corporate
                        :amount "a lot"}}
   :methodology {:phases [{:name 123
                           :duration "long"
                           :equipment {:microscope {:precision "high"
                                                    :calibration "yesterday"}}
                           :procedures [123 {:steps "step1" :parameters {:param1 "wrong"}}]}]
                 :controls {"baseline" {:variables [:unknown]
                                        :baseline "high"}}}
   :results {"dataset1" {:datasets [{:format :txt
                                     :size "big"
                                     :analysis {:method 42 :confidence "low" :p_value "none"}}]
                         :visualizations {:chart1 {:type :map
                                                   :data-points "many"}}}}})

;; Basic optional-key
(def opt-user {:name 123})

(def opt-user-full {:name "Alice"
                    :age "not-an-int"
                    :email 42})

(def opt-product {:id "not-int" :name 123})

(def opt-product-full {:id 1
                       :name "Widget"
                       :description 42
                       :price "not-num"
                       :tags "not-set"})

;; Nested optional-key
(def opt-user-profile {:username 123})

(def opt-user-profile-full {:username "alice"
                            :age "not-int"
                            :email 42
                            :address {:street 123
                                      :city 456
                                      :zip "not-int"}})

(def opt-api-endpoint {:path 123
                       :method "not-keyword"
                       :handler "not-fn"})

(def opt-api-endpoint-full {:path "/api/users"
                            :method :get
                            :handler identity
                            :middleware "not-vector"
                            :auth "not-bool"})

(def opt-game-character {:id "not-uuid"
                         :stats {:level "not-int"
                                 :experience "not-int"
                                 :health "not-int"}})

(def opt-game-character-full {:id (random-uuid)
                              :stats {:level 1
                                      :experience 0
                                      :health 100}
                              :inventory "not-map"})

(def opt-order-item {:product 123
                     :quantity "not-int"
                     :price "not-num"})

(def opt-order-item-full {:product "Widget"
                          :quantity 3
                          :price 29.99
                          :discount "not-num"
                          :tags "not-vector"
                          :metadata {:created_at "not-inst"
                                     :updated_at "not-inst"
                                     :notes 42}})

;; Complex optional-key
(def opt-user-settings {:username 123})

(def opt-user-settings-full {:username "alice"
                             :age "not-int"
                             :email 42
                             :phone 999
                             :roles "not-vector"
                             :preferences {:theme :invalid
                                           :notifications "not-bool"
                                           :languages 42
                                           :privacy {:share-email "not-bool"
                                                     :share-phone 42}}
                             :friends "not-vector"
                             :history "not-vector"
                             :metadata {:created-at "not-inst"
                                        :updated-at "not-inst"}})

(def opt-api-route {:endpoint "not-map"})

(def opt-api-route-full {:endpoint {:url 123
                                    :method :invalid
                                    :handler "not-fn"}
                         :security {:authenticated "not-bool"
                                    :roles "not-vector"
                                    :oauth {:provider 123
                                            :token 42}}
                         :rate-limit {:requests "not-int"
                                      :per-seconds "not-int"
                                      :burst "not-int"
                                      :whitelist "not-vector"}
                         :tags "not-vector"})

(def opt-game-character-settings {:id "not-fn"
                                  :stats {:level "not-int"
                                          :experience "not-int"
                                          :health "not-int"}})

(def opt-game-character-settings-full {:id (random-uuid)
                                       :stats {:level "not-int"
                                               :experience "not-int"
                                               :health "not-int"
                                               :mana "not-int"
                                               :stamina "not-int"
                                               :buffs 42}
                                       :inventory "not-map"
                                       :skills "not-map"
                                       :status-effects "not-vector"
                                       :party "not-vector"
                                       :alignment :invalid
                                       :achievements "not-vector"})

(def opt-order-entry {:product "not-map"})

(def opt-order-entry-full {:product {:id 123
                                     :price "not-num"
                                     :quantity "not-int"
                                     :variant 42
                                     :total-units "not-int"}
                           :discount "not-num"
                           :tags "not-vector"
                           :promotion {:code 42
                                       :expires "not-inst"
                                       :type :invalid}
                           :metadata {:created_at "not-inst"
                                      :updated_at "not-inst"
                                      :notes 42
                                      :extra {:gift-wrapped "not-bool"
                                              :coupon 42
                                              :promos "not-vector"}}})

;; Recursive schemas
(def recursive-tree {:value "not-an-int" :children []})

(def recursive-list {:value "not-an-int" :next nil})

(def recursive-binary-tree {:value "not-an-int" :left nil :right nil})
