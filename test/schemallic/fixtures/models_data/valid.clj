(ns schemallic.fixtures.models-data.valid
  (:require
   [schemallic.core :as s]
   [schemallic.fixtures.helpers.models :as h]))

;; Primitive types
(def prim-str "hello world")
(def prim-int 42)
(def prim-num 3.14)
(def prim-bool true)
(def prim-keyword :my-keyword)
(def prim-symbol 'my-symbol)
(def prim-uuid (random-uuid))
;; (def prim-any "anything goes")

;; Basic predicates
(def pred-positive-int 42)
(def pred-non-empty-string "hello world")
(def pred-long-string "this is a very long string with more than 10 characters")
(def pred-even-number 24)
(def pred-valid-email "user@example.com")

;; Nested predicates
(def pred-user {:id 1 :age 25 :name "John Doe"})
(def pred-user-scores {:age 30 :scores [85 92 78]})
(def pred-coordinate {:x 10.5 :y 20.3 :z 5.0})
(def pred-vector-of-bounded-ints [10 25 50 75 99])
(def pred-product
  {:name "Widget"
   :price 29.99
   :category :electronics
   :tags #{:new :featured}})

;; Complex predicates
(def pred-user-profile
  {:user {:age 25
          :email "john@example.com"
          :scores [85 92 78 95]}
   :meta {:active true
          :created #inst "2023-06-15T14:45:30.123Z"}})

(def pred-game-character
  {:id (random-uuid)
   :stats {:level 45
           :experience 125000
           :health 85}
   :inventory {:weapon {:type :sword}
               :potion {:effect "healing"}}})

(def pred-api-endpoint
  {:path "/api/users"
   :method :get
   :handler identity
   :middleware [identity string?]
   :auth true})

(def pred-order-item
  {:product "Widget A"
   :quantity 3
   :price 29.99
   :discount 0.15})

(def pred-complex-order
  {:id "ORD-12345"
   :customer {:name "John Smith"
              :email "john@example.com"}
   :items [{:product "Item A" :quantity 2}]
   :total 59.98
   :status :processing})

;; Basic cond-pre
(def cond-pre-int-or-c 42)
(def cond-pre-a-map-or-c-map {:a 10})

;; Nested cond-pre
(def cond-pre-idk "user123")
(def cond-pre-username {:username "alice" :active true})
(def cond-pre-pet {:dog {:name "Fido" :breed "Labrador"}})
(def cond-pre-mixed {:user {:id 1 :name "Alice"}})

;; Complex cond-pre
(def cond-pre-profile
  {:guest {:nickname "visitor" :active false}})

(def cond-pre-user-settings
  {:profile {:username "alice"
             :age 25
             :emails ["alice@example.com"]}
   :preferences {:theme :dark
                 :notifications true}})

(def cond-pre-game-stats
  {:player {:id (random-uuid)
            :level 10
            :achievements ["first-blood" "sharp-shooter"]}
   :inventory {:sword {:damage 10} :shield {:defense 5}}})

(def cond-pre-api-route
  {:endpoint {:url "/api/player"
              :method :get
              :handler (fn [] "ok")}
   :security {:authenticated true
              :roles [:admin :player]}})

(def cond-pre-order-entry
  {:product {:id "prod-123" :price 19.99 :quantity 2}
   :discount 0.2
   :tags ["electronics" "sale"]})

(def cond-pre-transaction-record
  {:transaction {:id "txn-001"
                 :amount 150
                 :currency "USD"
                 :timestamp (h/instant)}
   :status :completed
   :notes ["Payment received" "Processed"]})

;; Literal schemas
(def lit-string "exact-match")
(def lit-number 42)
(def lit-boolean true)
(def lit-keyword :specific)
(def lit-symbol 'exact-symbol)
(def lit-uuid #uuid "550e8400-e29b-41d4-a716-446655440000")
(def lit-inst #inst "2024-01-15T10:30:00Z")
(def lit-inst-date #inst "2024-12-25")
(def lit-inst-date-time #inst "2023-06-15T14:45:30.123Z")
(def lit-nil nil)
(def lit-vector [1 2 3])
(def lit-set #{:a :b :c})
(def lit-map {:key "value" :num 42})
(def lit-empty-vector [])
(def lit-empty-set #{})
(def lit-empty-map {})

;; Mixed literals
(def lit-mixed-map {:name "John" :age s/Int :active true :role :admin})
(def lit-mixed-vector [1 s/Str :world true])
(def lit-mixed-set #{:admin s/Keyword :guest})
(def lit-mixed-tuple ["user" 42 s/Bool])

;; Nested literals
(def lit-config
  {:config {:env "prod" :debug false}
   :ports [8080 8443]
   :features #{:auth :logging}})

(def lit-db-connection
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

(def lit-json-like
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
(def def-user-role {:type :user :role :admin :name "bob" :active true :permissions #{:read :write :delete}})
(def def-api-config {:service "auth-service" :version "v2.1.0" :port 8080 :ssl_enabled true :endpoints "0" :timeout_ms 5000})
(def def-database-connection {:driver :postgresql :host "0.0.0.0" :port 5432 :database "xtdb" :ssl_mode :require :pool_size 10 :connection_timeout 30})
(def def-game-settings {:game_mode :battle_royale :max_players 100 :map_name "Kings Canyon" :round_time 1800 :friendly_fire false :respawn_enabled true :server_region "east-us"})
(def def-payment-method {:provider "stripe" :currency "USD" :fee_percentage 2.9 :supported_cards ["visa" "mastercard" "amex"] :webhook_url "https://payments.com/webhook" :test_mode false})

;; Definite nested
(def def-docker-config
  {:image "nginx:1.21-alpine"
   :ports ["80:8080" "443:8443"]
   :environment {:NODE_ENV "production" :API_KEY "sk-prod-abc123" :DEBUG false :MAX_CONNECTIONS 1000}
   :volumes ["/app/data:/data" "/app/logs:/var/log"]
   :networks ["backend" "frontend"]
   :restart_policy "unless-stopped"
   :healthcheck {:test ["CMD" "curl" "-f" "http://localhost/health"] :interval 30 :timeout 10 :retries 3}})

(def def-cloud-function
  {:name "process-orders"
   :runtime "nodejs18"
   :memory 512
   :timeout 300
   :triggers {:http {:methods ["POST" "PUT"] :cors true :auth_required false}
              :pubsub {:topic "order-events" :filter "eventType = 'ORDER_CREATED'"}}
   :env_vars {:DATABASE_URL "postgres://prod.db:5432/orders" :REDIS_HOST "cache.prod" :LOG_LEVEL "info"}
   :vpc_config {:subnet_ids ["subnet-abc123" "subnet-def456"] :security_group_ids ["sg-789xyz"]}})

(def def-kubernetes-deployment
  {:apiVersion "apps/v1"
   :kind "Deployment"
   :metadata {:name "user-api" :namespace "production" :labels {:app "user-api" :version "v2.1.0" :tier "backend"}}
   :spec {:replicas 3
          :selector {:matchLabels {:app "user-api"}}
          :template {:metadata {:labels {:app "user-api"}}
                     :spec {:containers [{:name "api" :image "user-api:2.1.0" :ports [{:containerPort 8080}]
                                          :env [{:name "DB_HOST" :value "postgres.prod"} {:name "DB_PORT" :value "5432"}]}]
                            :imagePullSecrets [{:name "registry-secret"}]}}}})

;; Function predicates
(def fn-custom "custom123")
(def fn-number 3.14)
(def fn-collection [1 0])

;; Basic constrained
(def const-positive-int 42)
(def const-non-empty-string "hello")
(def const-long-string "this is a very long string with more than 10 characters")
(def const-maybe-string "valid")

;; Nested constrained
(def const-vector-of-pos-ints [1 2 3 4 5])
(def const-strict-increasing-vector [1 3 7 15 28])
(def const-coordinate {:x 5 :y 10})
(def const-user-with-min-age {:age 25 :name "John Doe"})
(def const-coordinate-container {:coords {:x 5 :y 10} :label "Main Office"})
(def const-user-scores {:user {:age 25 :scores [85 92 78 95]} :meta {:active true}})
(def const-user-nickname {:name "Alice" :nickname "SuperUser"})
(def const-vector-of-bounded-ints [10 25 50 75 100])
(def const-optional-profile {:user {:age 25 :scores [85 92]} :meta {:active true}})
(def const-profile-with-tuples {:user {:age 30 :scores [45 67 89 23]} :meta {:active true}})

;; Basic schemas
(def pred-val 2)
(def cond-pre-val 10)
(def constrained-val 10)
(def eq-val "hello")
(def enum-val :a)
(def maybe-val "some string")
(def conditional-val "string value")
(def fn-val #(println "hello"))
(def regex-val "abc")
(def set-val #{"string1" "string2" "string3"})
(def nested-set-val #{[1 true] [42 false]})
(def vector-val ["item1" "item2" "item3"])
(def nested-vector-val [[false "a"] [true "b"]])
(def tuple-val ["string" 123 true])
(def nested-tuple-val [["a" 1] [true "b" 2]])
(def map-of-val {:key1 "value1" :key2 "value2"})
(def nested-map-of-val {:group1 {:k1 "v1"} :group2 {:k2 "v2"}})
(def map-val {:name "John" :age 30})
(def nested-map-val {:user {:name "Alice" :age 25} :active true})

;; Nested schemas
(def person-age :adult)

(def animal
  {:type :dog
   :name "Buddy"
   :age 5
   :owner {:name "John Smith" :phone "555-1234"}})

(def employee
  {:id (random-uuid)
   :personal {:name "Jane Doe"
              :email "jane@company.com"
              :address {:street "123 Main St"
                        :city "Anytown"
                        :zipcode "12345"}}
   :role :developer
   :skills #{:clojure :javascript :sql}
   :salary 75000.0})

(def order-item ["Widget A" 3 29.99])

(def order
  {:id "ORD-001"
   :customer {:name "Customer Name" :tier :silver}
   :items [["Product A" 2 19.99] ["Product B" 1 39.99]]
   :shipping {:method :express :address "456 Oak Ave"}
   :total 79.97})

(def project
  {:name "E-commerce Platform"
   :type {:framework :react :backend :node}
   :team #{"alice" "bob" "charlie"}
   :deadline (h/instant)})

(def grade 85.5)

(def course
  {:code "CS101"
   :title "Introduction to Computer Science"
   :credits 3
   :instructor "Dr. Smith"})

(def student
  {:id 12345
   :info {:name "Student Name"
          :email "student@university.edu"
          :year 2}
   :courses {"CS101" {:code "CS101"
                      :title "Intro to CS"
                      :credits 3
                      :instructor "Dr. Smith"}
             "MATH200" {:code "MATH200"
                        :title "Calculus"
                        :credits 4
                        :instructor nil}}
   :grades {"CS101" 92.0 "MATH200" "A"}
   :gpa 3.8})

;; Function complex
(def config-validator
  {:service_name 'user-service
   :port 8080
   :db_config {:host "localhost"
               :port 5432
               :ssl :required}
   :auth_fn (with-meta
              (fn [_req _ctx] true)
              {:arglists '([a b])})
   :log_level :info})

(def user-profile
  {:id (random-uuid)
   :username "john_doe_123"
   :status 'active
   :permissions #{:read :write}
   :metadata {:description "User description"
              :score 95
              :flag 'valid}
   :created_at (h/instant)
   :validator_fn string?})

(def api-endpoint
  {:path "/api/users"
   :method 'POST
   :handler (fn [_req] {:status 200})
   :middleware [(fn [handler] handler)]
   :validation {:params {:name :required
                         :email identity
                         :validator string?}
                :response_validator (with-meta
                                      (fn [resp] (contains? resp :status))
                                      {:schema true})}
   :auth {:type :bearer
          :validator (fn [token] (seq token))}})

(def game-entity
  {:entity_type 'player
   :id (random-uuid)
   :position {:x 10.5 :y 20.3 :z 5.0}
   :properties {:health 100
                :name "Player One"
                :alive true
                :state 'active}
   :behavior {:ai_fn (fn [] :move-forward)
              :trigger_condition 'on_interaction
              :state {:mode :combat}}
   :metadata {:creator 'system
              :version "1.0"
              :tags #{'player 'combat 'main}}})

(def workflow-step
  {:step_id 'transform_data
   :type 'transform
   :function (with-meta
               (fn [x y] (+ x y))
               {:arglists '([x y])})
   :inputs [{:input_key "some value"
             :mode 'auto
             :validator string?}]
   :output_validator (fn [x] (string? x))
   :error_handler 'default})

;; Medium complex
(def product
  {:sku "PROD-001"
   :name "Awesome Widget"
   :category :electronics
   :price 199.99
   :availability {:in_stock 50 :warehouse :east}
   :tags #{:new :featured :bestseller}
   :metadata {:created (h/instant)
              :updated nil
              :image_pattern "https://example.com/image.jpg"}})

(def api-config
  {:service_name "user-service"
   :version "v1.2.3"
   :endpoints {:users {:method :GET
                       :path "/users"
                       :auth_required true
                       :rate_limit 100
                       :validator_fn (fn [] ())}
               :login {:method :POST
                       :path "/login"
                       :auth_required false
                       :rate_limit nil
                       :validator_fn nil}}
   :databases [{:host "db1.example.com"
                :port 5432
                :ssl_mode :require}
               {:host "redis.example.com"
                :port 6379
                :cluster true}]
   :features #{:logging :metrics :tracing}
   :environment :production})

(def post
  {:id (random-uuid)
   :author {:username "user_123"
            :display_name "John Doe"
            :verified true
            :follower_count 1500}
   :content {:text "This is a great post!"
             :mentions ["@alice_smith" "@bob_jones"]
             :hashtags #{:tech :programming :clojure}
             :media [{:url "https://example.com/image.jpg"
                      :alt_text "A screenshot"
                      :dimensions {:width 800 :height 600}}
                     {:url "https://example.com/video.mp4"
                      :duration 45.5
                      :thumbnail "https://example.com/thumb.jpg"}]}
   :engagement {:likes 42
                :shares 7
                :comments_enabled true}
   :visibility :public
   :created_at (h/instant)
   :expires_at nil})

(def leaderboard
  {:game_id "BATTLE_ROYALE_2024"
   :season 5
   :entries [{:player {:id (random-uuid)
                       :username "Pro_Player_1"
                       :rank_tier :diamond}
              :stats {:matches_played 150
                      :wins 45
                      :kills 320
                      :score_breakdown {:placement 1500
                                        :eliminations 3200
                                        :survival_time 800}}
              :achievements #{:first_win :hundred_kills :champion}
              :rating {:value 2150
                       :confidence 0.95
                       :tier :master}
              :last_active (h/instant)}]
   :metadata {:updated_at (h/instant)
              :version "1.0"
              :region :na
              :mode :solo}})

(def iot-device
  {:device_id (random-uuid)
   :model "SENSOR_PRO_V3"
   :firmware "2.1.0"
   :location {:building "Main Office"
              :floor 3
              :coordinates {:lat 40.7128 :lng -74.0060}
              :zone :office}
   :sensors {:temperature {:unit :celsius
                           :range {:min -40 :max 85}
                           :precision 0.1}
             :humidity {:unit :percent
                        :calibration_date (h/instant)}
             :motion {:sensitivity :medium
                      :detection_range 10}}
   :network {:protocol :wifi
             :security {:encryption :aes256
                        :certificate "-----BEGIN CERTIFICATE-----\nMIIC..."}}
   :status {:uptime 86400
            :last_heartbeat (h/instant)}})

;; Ultra complex
(def game-character
  {:id (random-uuid)
   :profile {:username "WarriorKing"
             :level 45
             :class :warrior}
   :stats {:strength 95
           :armor 80
           :weapons ["Excalibur" "Shield of Light"]}
   :inventory {:weapon {:name "Legendary Sword"
                        :damage 150
                        :enchantments #{:fire :sharpness}}
               :potion {:effect "Healing"
                        :duration 30}}
   :guild {:name "Knights of Honor"
           :members {"alice" {:role :leader :joined (h/instant)}
                     "bob" {:role :officer :joined (h/instant)}}}})

(def company
  {:headquarters {:address {:street "1 Corporate Blvd"
                            :city "New York"
                            :country "US"}
                  :contacts {:phone "555-0123"
                             :email "info@company.com"}}
   :departments {"Engineering" {:manager {:id (random-uuid)
                                          :profile {:name "Tech Lead"
                                                    :credentials #{:architect :senior}}}
                                :employees [{:id (random-uuid)
                                             :role {:type :engineer
                                                    :skills #{:clojure :python}
                                                    :projects ["Project A" nil]}
                                             :compensation {:base 120000.0
                                                            :bonus 15000.0
                                                            :equity #{:stocks}}}]}
                 "Sales" {:manager {:id (random-uuid)
                                    :profile {:name "Sales Manager"
                                              :credentials #{:leadership}}}
                          :employees [{:id (random-uuid)
                                       :role {:territory :north
                                              :clients {"ClientA" {:industry "Tech"
                                                                   :revenue 500000.0}}}
                                       :compensation 85000.0}]}}
   :financial {:quarters {2023 {:revenue 2000000.0
                                :expenses {:salaries 800000.0 :office 200000.0}
                                :investments [{:type :stock :symbol "AAPL" :shares 100}
                                              {:issuer "US Treasury" :maturity (h/instant)}]}}
               :audits {(h/instant) {:firm "Big4 Auditors"
                                     :findings ["No major issues"]}}}})

(def experiment
  {:id "EXP-2024-001"
   :metadata {:title "Climate Change Study"
              :researchers [{:name "Dr. Smith"
                             :institution "University of Science"
                             :credentials #{:phd}}]
              :funding {:source :government
                        :amount 500000.0}}
   :methodology {:phases [{:name "Data Collection"
                           :duration 90
                           :equipment {:sensor1 {:category :measurement
                                                 :precision 0.01
                                                 :calibration #inst "2024-01-01T00:00:00Z"}
                                       :computer1 {:category :computation
                                                   :specs {:cpu "Intel i7"
                                                           :memory 32
                                                           :storage 1000}}}
                           :procedures ["Collect samples"
                                        {:steps ["Step 1" "Step 2"]
                                         :parameters {:temp 25.0
                                                      :humidity "60%"
                                                      :readings [1.0 2.0 3.0]}}]}]
                 :controls {"Control Group A" {:variables #{:temperature :pressure}}}}
   :results {"Dataset1" {:datasets [{:format :csv
                                     :size 1000000
                                     :analysis {:method "Statistical Analysis"
                                                :confidence 0.95
                                                :p_value 0.03}}]
                         :visualizations {:chart1 {:type :graph
                                                   :data_points 1000}}}}})

;; Basic optional-key
(def opt-user {:name "Alice"})

(def opt-user-full {:name "Alice"
                    :age 30
                    :email "alice@example.com"})

(def opt-product {:id 1 :name "Widget"})

(def opt-product-full {:id 1
                       :name "Widget"
                       :description "A fine widget"
                       :price 29.99
                       :tags #{:new :featured}})

;; Nested optional-key
(def opt-user-profile {:username "alice"})

(def opt-user-profile-full {:username "alice"
                            :age 25
                            :email "alice@example.com"
                            :address {:street "123 Main St"
                                      :city "Springfield"
                                      :zip 12345}})

(def opt-api-endpoint {:path "/api/users"
                       :method :get
                       :handler identity})

(def opt-api-endpoint-full {:path "/api/users"
                            :method :get
                            :handler identity
                            :middleware [identity]
                            :auth true})

(def opt-game-character {:id (random-uuid)
                         :stats {:level 1
                                 :experience 0
                                 :health 100}})

(def opt-game-character-full {:id (random-uuid)
                              :stats {:level 45
                                      :experience 125000
                                      :health 85}
                              :inventory {:weapon {:damage 10}
                                          :potion {:effect "healing"}}})

(def opt-order-item {:product "Widget A"
                     :quantity 3
                     :price 29.99})

(def opt-order-item-full {:product "Widget A"
                          :quantity 3
                          :price 29.99
                          :discount 0.15
                          :tags ["electronics" "sale"]
                          :metadata {:created_at (h/instant)
                                     :updated_at (h/instant)
                                     :notes ["First order" "Priority"]}})

;; Complex optional-key
(def opt-user-settings {:username "alice"})

(def opt-user-settings-full {:username "alice"
                             :age 25
                             :email "alice@example.com"
                             :phone "555-1234"
                             :roles [:admin :user]
                             :preferences {:theme :dark
                                           :notifications true
                                           :languages ["en" "es"]
                                           :privacy {:share-email true
                                                     :share-phone false}}
                             :friends [{:username "bob"
                                        :age 30
                                        :email "bob@example.com"
                                        :address {:street "456 Oak Ave"
                                                  :city "Portland"
                                                  :zip 97201}}]
                             :history [{:login-at (h/instant)
                                        :ip "192.168.1.1"
                                        :actions ["login" "view-profile"]}]
                             :metadata {:created-at (h/instant)
                                        :updated-at (h/instant)}})

(def opt-api-route {:endpoint {:url "/api/users"
                               :method :get
                               :handler identity}})

(def opt-api-route-full {:endpoint {:url "/api/users"
                                    :method :get
                                    :handler identity}
                         :security {:authenticated true
                                    :roles [:admin :user]
                                    :oauth {:provider "google"
                                            :token "abc123"}}
                         :rate-limit {:requests 100
                                      :per-seconds 60
                                      :burst 20
                                      :whitelist [:admin :service]}
                         :tags ["v1" "public"]})

(def opt-game-character-settings {:id (random-uuid)
                                  :stats {:level 10
                                          :experience 5000
                                          :health 100}})

(def opt-game-character-settings-full {:id (random-uuid)
                                       :stats {:level 45
                                               :experience 125000
                                               :health 85
                                               :mana 200
                                               :stamina 150
                                               :buffs ['strength 'speed]}
                                       :inventory {:weapon {:type :sword}
                                                   :armor {:type :plate}}
                                       :skills {:fireball {:level 5
                                                           :cooldown 3.0}
                                                :heal {:level 3
                                                       :cooldown 5.0}}
                                       :status-effects [:poisoned :haste]
                                       :party [:ally :neutral]
                                       :alignment :good
                                       :achievements [{:title "First Blood"
                                                       :date (h/instant)
                                                       :rewards ["gold" "xp"]}]})

(def opt-order-entry {:product {:id "P1"
                                :price 9.99
                                :quantity 1}})

(def opt-order-entry-full {:product {:id "P1"
                                     :price 9.99
                                     :quantity 1
                                     :variant "Deluxe"
                                     :total-units 5}
                           :discount 0.2
                           :tags ["electronics" "sale"]
                           :promotion {:code "SUMMER2024"
                                       :expires (h/instant)
                                       :type :seasonal}
                           :metadata {:created_at (h/instant)
                                      :updated_at (h/instant)
                                      :notes ["Promo applied" "Bulk discount"]
                                      :extra {:gift-wrapped true
                                              :coupon "SAVE10"
                                              :promos [:summer :clearance]}}})

;; Recursive schemas
(def recursive-tree
  {:value 1
   :children [{:value 2 :children []}
              {:value 3 :children [{:value 4 :children []}]}]})

(def recursive-list
  {:value 1 :next {:value 2 :next {:value 3 :next nil}}})

(def recursive-binary-tree
  {:value 1
   :left {:value 2
          :left {:value 4 :left nil :right nil}
          :right nil}
   :right {:value 3 :left nil :right nil}})
