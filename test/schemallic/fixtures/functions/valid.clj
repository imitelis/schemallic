(ns schemallic.fixtures.functions.valid
  (:require
   [schemallic.core :as s]
   [schemallic.fixtures.helpers.models :as h]
   [schemallic.fixtures.models.schema :as m]))

;; Primitive types
(s/defn bool-to-string :- s/Str
  [b :- s/Bool]
  (str b))

(s/defn bool-to-number :- s/Num
  [b :- s/Bool]
  (if b 1.0 0.0))

(s/defn string-to-integer :- s/Int
  [s :- s/Str]
  (count s))

(s/defn string-to-bool :- s/Bool
  [s :- s/Str]
  (not (empty? s)))

(s/defn int-to-string :- s/Str
  [i :- s/Int]
  (str i))

(s/defn int-to-bool :- s/Bool
  [i :- s/Int]
  (pos? i))

(s/defn number-to-string :- s/Str
  [n :- s/Num]
  (str n))

(s/defn keyword-to-string :- s/Str
  [k :- s/Keyword]
  (name k))

(s/defn symbol-to-string :- s/Str
  [sym :- s/Symbol]
  (name sym))

(s/defn uuid-to-string :- s/Str
  [u :- s/Uuid]
  (str u))

(s/defn inst-to-string :- s/Str
  [i :- s/Inst]
  "inst")

;; Basic predicates
(s/defn number-to-positive :- (s/pred pos?)
  [n :- s/Num]
  (if (pos? n) n 42))

(s/defn string-to-non-empty :- (s/pred #(and (string? %) (not (empty? %))))
  [s :- s/Str]
  (if (empty? s) "not empty" s))

(s/defn int-to-even :- (s/pred even?)
  [n :- s/Int]
  (if (even? n) n 14))

(s/defn string-to-email-format :- (s/pred #(re-matches #".+@.+\..+" %))
  [email :- s/Str]
  (if (re-matches #".+@.+\..+" email) email "user@example.com"))

(s/defn age-to-adult :- (s/pred #(>= % 18))
  [age :- s/Int]
  (if (>= age 18) age 25))

;; Nested predicates
(s/defn generate-pred-user :- m/PredUser
  [id :- s/Int user-name :- s/Str user-age :- s/Int]
  {:id id :name user-name :age user-age})

(s/defn generate-pred-user-scores :- m/PredUserScores
  [age :- s/Int scores :- [s/Int]]
  {:age age :scores scores})

(s/defn generate-pred-coordinate :- m/PredCoordinate
  [x :- s/Num y :- s/Num z :- s/Num]
  {:x x :y y :z z})

(s/defn generate-pred-vector-bounded-ints :- m/PredVectorOfBoundedInts
  [nums :- [s/Int]]
  [(first nums) 12])

(s/defn generate-pred-product :- m/PredProduct
  [[product-name price category tags] :- [s/Str s/Num s/Keyword [s/Keyword]]]
  {:name product-name :price price :category category :tags (set tags)})

;; Complex predicates
(s/defn password-to-strong :- (s/pred #(and (string? %)
                                            (>= (count %) 8)
                                            (re-find #"[A-Z]" %)
                                            (re-find #"[0-9]" %)))
  [pwd :- s/Str]
  (if (and (string? pwd)
           (>= (count pwd) 8)
           (re-find #"[A-Z]" pwd)
           (re-find #"[0-9]" pwd))
    pwd
    "StrongPass1"))

(s/defn create-pred-user-profile :- m/PredUserProfile
  [value :- m/PredUserProfile]
  value)

(s/defn create-pred-game-character :- m/PredGameCharacter
  [value :- m/PredGameCharacter]
  value)

(s/defn create-pred-api-endpoint :- m/PredApiEndpoint
  [value :- m/PredApiEndpoint]
  value)

(s/defn create-pred-order-item :- m/PredOrderItem
  [value :- m/PredOrderItem]
  value)

(s/defn create-pred-complex-order :- m/PredComplexOrder
  [value :- m/PredComplexOrder]
  value)

;; Basic cond-pre
(s/defn create-cond-pre-int-or-c :- m/CondPreIntOrC
  [choice :- s/Keyword]
  (if (= choice :int) 42 {:type :c :data "valid"}))

(s/defn create-cond-pre-a-map-or-c-map :- m/CondPreAMapOrCMap
  [choice :- s/Keyword]
  (if (= choice :a)
    {:a 42}
    {:c true}))

;; Nested cond-pre
(s/defn create-cond-pre-idk :- m/CondPreIdk
  [cond-type :- s/Keyword]
  (str cond-type))

(s/defn create-cond-pre-username :- m/CondPreUsername
  [username :- s/Str active :- s/Bool]
  {:username username :active active})

(s/defn create-cond-pre-pet :- m/CondPrePet
  [pet-type :- s/Keyword
   pet-name :- s/Str
   info :- (s/conditional int? s/Int
                          string? s/Str)]
  (case pet-type
    :cat  {:cat  {:name pet-name :age info}}
    :dog  {:dog  {:name pet-name :breed info}}
    :bird {:bird {:species pet-name}}))

(s/defn create-cond-pre-mixed :- m/CondPreMixed
  [category :- s/Keyword
   value :- (s/conditional int? s/Int
                           map? m/CondPreMixed)]
  (case category
    :int     value
    :user    {:user {:id value :name (str value)}}
    :config  {:config {:enabled true :level value}}
    (throw (ex-info "Invalid category" {:category category}))))

(s/defn create-cond-pre-profile :- m/CondPreProfile
  [prof-type :- s/Keyword
   prof-name :- s/Str
   active :- s/Bool]
  (case prof-type
    :user  {:username prof-name :active active}
    :guest {:guest {:nickname prof-name :active active}}
    :string prof-name))

;; Complex cond-pre
(s/defn create-cond-pre-user-settings :- m/CondPreUserSettings
  [username :- s/Str
   age :- s/Int
   emails :- [s/Str]
   theme :- s/Keyword
   notifications :- s/Bool]
  {:profile {:username username
             :age age
             :emails emails}
   :preferences {:theme theme
                 :notifications notifications}})

(s/defn create-cond-pre-game-stats :- m/CondPreGameStats
  [player-id :- s/Uuid
   level :- s/Int
   achievements :- [s/Str]
   inventory :- {s/Keyword s/Any}]
  {:player {:id player-id
            :level level
            :achievements achievements}
   :inventory inventory})

(s/defn create-cond-pre-api-route :- m/CondPreApiRoute
  [url :- s/Str
   method :- s/Keyword
   handler :- (s/pred fn?)
   authenticated :- s/Bool
   roles :- [s/Keyword]]
  {:endpoint {:url url
              :method method
              :handler handler}
   :security {:authenticated authenticated
              :roles roles}})

(s/defn create-cond-pre-order-entry :- m/CondPreOrderEntry
  [product-id :- s/Str
   price :- s/Num
   quantity :- s/Int
   discount :- s/Num
   tags :- [s/Str]]
  {:product {:id product-id
             :price price
             :quantity quantity}
   :discount discount
   :tags tags})

(s/defn create-cond-pre-transaction-record :- m/CondPreTransactionRecord
  [transaction-id :- s/Str
   amount :- s/Num
   currency :- s/Str
   timestamp :- inst?
   status :- s/Keyword
   notes :- [s/Str]]
  {:transaction {:id transaction-id
                 :amount amount
                 :currency currency
                 :timestamp timestamp}
   :status status
   :notes notes})

;; Optional-key schemas
(s/defn create-opt-user :- m/OptUser
  [value :- m/OptUser]
  value)

(s/defn create-opt-product :- m/OptProduct
  [value :- m/OptProduct]
  value)

(s/defn create-opt-user-profile :- m/OptUserProfile
  [value :- m/OptUserProfile]
  value)

(s/defn create-opt-api-endpoint :- m/OptApiEndpoint
  [value :- m/OptApiEndpoint]
  value)

(s/defn create-opt-game-character :- m/OptGameCharacter
  [value :- m/OptGameCharacter]
  value)

(s/defn create-opt-order-item :- m/OptOrderItem
  [value :- m/OptOrderItem]
  value)

(s/defn create-opt-user-settings :- m/OptUserSettings
  [value :- m/OptUserSettings]
  value)

(s/defn create-opt-api-route :- m/OptApiRoute
  [value :- m/OptApiRoute]
  value)

(s/defn create-opt-game-character-settings :- m/OptGameCharacterSettings
  [value :- m/OptGameCharacterSettings]
  value)

(s/defn create-opt-order-entry :- m/OptOrderEntry
  [value :- m/OptOrderEntry]
  value)

;; Literal schemas
(s/defn create-literal-string :- m/LitString
  [input :- s/Str]
  (str input))

(s/defn create-literal-number :- m/LitNumber
  [input :- s/Any]
  (num input))

(s/defn create-literal-boolean :- m/LitBoolean
  [input :- s/Bool]
  (= input input))

(s/defn create-literal-keyword :- m/LitKeyword
  [input :- s/Keyword]
  (keyword (name input)))

(s/defn create-literal-vector :- m/LitVector
  [input :- [s/Int]]
  (first [input]))

(s/defn create-literal-map :- m/LitMap
  [input :- s/Any]
  {:key input :num 42})

(s/defn create-literal-symbol :- m/LitSymbol
  [value :- m/LitSymbol]
  value)

(s/defn create-literal-uuid :- m/LitUuid
  [value :- m/LitUuid]
  value)

(s/defn create-literal-instant :- m/LitInst
  [value :- m/LitInst]
  value)

(s/defn create-literal-date :- m/LitInstDate
  [value :- m/LitInstDate]
  value)

(s/defn create-literal-date-time :- m/LitInstDateTime
  [value :- m/LitInstDateTime]
  value)

(s/defn create-literal-nil :- m/LitNil
  [value :- m/LitNil]
  value)

(s/defn create-literal-set :- m/LitSet
  [value :- m/LitSet]
  value)

(s/defn create-literal-empty-vector :- m/LitEmptyVector
  [value :- m/LitEmptyVector]
  value)

(s/defn create-literal-empty-set :- m/LitEmptySet
  [value :- m/LitEmptySet]
  value)

(s/defn create-literal-empty-map :- m/LitEmptyMap
  [value :- m/LitEmptyMap]
  value)

;; Mixed literals
(s/defn create-literal-mixed-map :- m/LitMixedMap
  [user-name :- s/Str active :- s/Bool role :- s/Keyword]
  (let [age s/Int]
    {:name user-name :age age :active active :role role}))

(s/defn create-literal-mixed-vector :- m/LitMixedVector
  [items :- [s/Int]]
  [(count items) s/Str :world true])

(s/defn create-literal-mixed-set :- m/LitMixedSet
  [base-key :- s/Keyword]
  #{:admin s/Keyword base-key})

(s/defn create-literal-mixed-tuple :- m/LitMixedTuple
  [prefix :- s/Str multiplier :- s/Int]
  [prefix multiplier s/Bool])

(s/defn create-literal-mixed-nested :- m/LitMixedNested
  [value :- m/LitMixedNested]
  value)

;; Nested literals
(s/defn create-literal-config :- m/LitConfig
  [env :- s/Str debug :- s/Bool ports :- [s/Int] features :- [s/Keyword]]
  {:config {:env env :debug debug} :ports ports :features (set features)})

(s/defn create-literal-db-connection :- m/LitDbConnection
  [driver        :- s/Str
   host          :- s/Str
   port          :- s/Int
   ssl_mode      :- s/Str
   pool_settings :- {s/Keyword s/Int}
   username      :- s/Str
   password_env  :- s/Str
   cert_path     :- s/Str
   features      :- [s/Str]]
  {:driver driver
   :config {:host host
            :port port
            :ssl_mode ssl_mode
            :pool_settings pool_settings}
   :credentials {:username username
                 :password_env password_env
                 :cert_path cert_path}
   :features features})

(s/defn create-literal-json-like :- m/LitJsonLike
  [schema-url     :- s/Str
   id-uuid        :- s/Uuid
   date-inst      :- inst?
   type-str       :- s/Str
   required-keys  :- [s/Str]
   properties-map :- {s/Str {s/Str s/Any}}
   additional     :- s/Bool]
  {:$schema schema-url
   :$id id-uuid
   :$date date-inst
   :type type-str
   :required required-keys
   :properties properties-map
   :additionalProperties additional})

;; Definite basic
(s/defn create-user-role :- m/DefUserRole
  [user-type   :- s/Keyword
   role        :- s/Keyword
   user-name   :- s/Str
   active      :- s/Bool
   permissions :- #{s/Keyword}]
  {:type user-type
   :role role
   :name user-name
   :active active
   :permissions permissions})

(s/defn create-api-config :- m/DefApiConfig
  [service     :- s/Str
   version     :- s/Str
   port        :- s/Int
   ssl-enabled :- s/Bool
   endpoints   :- s/Str
   timeout-ms  :- s/Int]
  {:service service
   :version version
   :port port
   :ssl_enabled ssl-enabled
   :endpoints endpoints
   :timeout_ms timeout-ms})

(s/defn create-database-connection :- m/DefDatabaseConnection
  [value :- m/DefDatabaseConnection]
  value)

(s/defn create-game-settings :- m/DefGameSettings
  [value :- m/DefGameSettings]
  value)

(s/defn create-payment-method :- m/DefPaymentMethod
  [value :- m/DefPaymentMethod]
  value)

;; Definite nested
(s/defn create-docker-config :- m/DefDockerConfig
  [image          :- s/Str
   ports          :- [s/Str]
   environment    :- {s/Keyword s/Any}
   volumes        :- [s/Str]
   networks       :- [s/Str]
   restart-policy :- s/Str
   healthcheck    :- {s/Keyword s/Any}]
  {:image image
   :ports ports
   :environment environment
   :volumes volumes
   :networks networks
   :restart_policy restart-policy
   :healthcheck healthcheck})

(s/defn create-cloud-function :- m/DefCloudFunction
  [fn-name    :- s/Str
   runtime    :- s/Str
   memory     :- s/Int
   timeout    :- s/Int
   triggers   :- {s/Keyword {s/Keyword s/Any}}
   env-vars   :- {s/Keyword s/Str}
   vpc-config :- {s/Keyword [s/Str]}]
  {:name fn-name
   :runtime runtime
   :memory memory
   :timeout timeout
   :triggers triggers
   :env_vars env-vars
   :vpc_config vpc-config})

(s/defn create-kubernetes-deployment :- m/DefKubernetesDeployment
  [app-name           :- s/Str
   api-version        :- s/Str
   kind               :- s/Str
   app-meta           :- s/Str
   labels             :- {s/Keyword s/Any}
   replicas           :- s/Int
   selector           :- {s/Keyword s/Any}
   template-labels    :- {s/Keyword s/Any}
   containers         :- [s/Any]
   image-pull-secrets :- [s/Any]]
  {:apiVersion api-version
   :kind kind
   :metadata {:name app-name
              :namespace app-meta
              :labels labels}
   :spec {:replicas replicas
          :selector selector
          :template {:metadata template-labels
                     :spec {:containers containers
                            :imagePullSecrets image-pull-secrets}}}})

;; Function predicates
#_{:clj-kondo/ignore [:unused-value]}
(s/defn create-custom-function-predicate :- m/FnCustom
  [input :- s/Str]
  (str input)
  "passes custom function")

#_{:clj-kondo/ignore [:unused-value]}
(s/defn create-function-number :- m/FnNumber
  [number :- s/Int]
  (str number)
  42)

#_{:clj-kondo/ignore [:unused-value]}
(s/defn create-function-collection :- m/FnCollection
  [items :- [s/Int]]
  (count items)
  [1 2 3])

;; Basic constrained
(s/defn create-constrained-user :- (s/constrained
                                    {:id s/Int :name s/Str :email s/Str}
                                    #(pos? (:id %)))
  [id :- s/Int first-name :- s/Str email :- s/Str]
  {:id id :name first-name :email email})

(s/defn create-constrained-product-positive-price :- (s/constrained
                                                      {:name s/Str :price s/Num}
                                                      #(> (:price %) 0))
  [prod-name :- s/Str price :- s/Num]
  {:name prod-name :price price})

(s/defn create-long-string :- m/ConstLongString
  [value :- m/ConstLongString]
  value)

(s/defn create-constrained-maybe-string :- m/ConstMaybeString
  [value :- m/ConstMaybeString]
  value)

;; Nested constrained
#_{:clj-kondo/ignore [:unused-value]}
(s/defn create-constrained-vector-positive-ints :- m/ConstVectorOfPosInts
  [nums :- [s/Int]]
  (count nums)
  [1 2 3 4])

#_{:clj-kondo/ignore [:unused-value]}
(s/defn create-constrained-strict-increasing :- m/ConstStrictIncreasingVector
  [nums :- [s/Int]]
  (count nums)
  [1 2 3 4])

(s/defn create-constrained-coordinate :- m/ConstCoordinate
  [x :- s/Int y :- s/Int]
  {:x x :y y})

(s/defn create-constrained-user-min-age :- m/ConstUserWithMinAge
  [first-name :- s/Str age :- s/Int]
  {:name first-name :age age})

(s/defn create-constrained-coordinate-container :- m/ConstCoordinateContainer
  [coords :- [m/ConstCoordinate]]
  (let [sum {:x (reduce + (map :x coords))
             :y (reduce + (map :y coords))}]
    {:coords sum
     :label (str (count coords))}))

(s/defn create-constrained-user-scores :- m/ConstUserScores
  [age :- s/Int scores :- [s/Int] active :- s/Bool]
  {:user {:age age
          :scores scores}
   :meta {:active active}})

(s/defn create-constrained-user-nickname :- m/ConstUserNickname
  [first-name :- s/Str nickname :- s/Str]
  {:name first-name :nickname nickname})

#_{:clj-kondo/ignore [:unused-value]}
(s/defn create-constrained-vector-bounded-ints :- m/ConstVectorOfBoundedInts
  [nums :- [s/Int]]
  (count nums)
  [10 50 75 90])

(s/defn create-constrained-optional-profile :- m/ConstOptionalProfile
  [age :- s/Int scores :- [s/Int] active :- s/Bool]
  {:user (when (seq scores)
           {:age age
            :scores scores})
   :meta {:active active}})

(s/defn create-constrained-profile-tuples :- m/ConstProfileWithTuples
  [age :- s/Int scores :- [s/Int] active :- s/Bool]
  {:user (when (seq scores)
           {:age age
            :scores scores})
   :meta {:active active}})

;; Basic schemas
(s/defn create-regex-pattern-match :- #"[a-z]+@[a-z]+\.[a-z]+"
  [domain :- s/Str]
  (str "user@" domain ".com"))

(s/defn create-version-exact-value :- (s/eq "1.0.0")
  [input :- s/Str]
  (str input))

(s/defn create-api-version-number :- (s/eq 2.1)
  [input :- s/Num]
  (num input))

(s/defn create-feature-flag-boolean :- (s/eq true)
  [input :- s/Bool]
  (= input input))

(s/defn create-status-enum :- (s/enum :active :inactive :pending)
  [preference :- s/Keyword]
  (if (#{:active :inactive :pending} preference)
    preference
    :active))

(s/defn create-priority-enum :- (s/enum :high :medium :low)
  [level :- s/Keyword]
  (if (#{:high :medium :low} level)
    level
    :high))

(s/defn create-color-enum :- (s/enum :red :green :blue)
  [choice :- s/Keyword]
  (if (#{:red :green :blue} choice)
    choice
    :red))

#_{:clj-kondo/ignore [:unused-value]}
(s/defn create-maybe-string :- (s/maybe s/Str)
  [input :- s/Str]
  (str input)
  "valid string")

(s/defn create-maybe-user-map :- (s/maybe {:id s/Int :name s/Str})
  [id :- s/Int user-name :- s/Str]
  {:id id :name user-name})

(s/defn create-conditional-user-type :- (s/conditional
                                         #(= (:type %) :admin) {:type (s/eq :admin) :permissions [s/Str]}
                                         #(= (:type %) :user) {:type (s/eq :user) :name s/Str})
  [user-type :- s/Keyword user-name :- s/Str permissions :- [s/Str]]
  (if (= user-type :admin)
    {:type :admin :permissions permissions}
    {:type :user :name user-name}))

(s/defn create-conditional-shape :- (s/conditional
                                     #(= (:shape %) :circle) {:shape (s/eq :circle) :radius s/Num}
                                     #(= (:shape %) :rectangle) {:shape (s/eq :rectangle) :width s/Num :height s/Num})
  [shape-type :- s/Keyword size1 :- s/Num size2 :- s/Num]
  (if (= shape-type :circle)
    {:shape :circle :radius size1}
    {:shape :rectangle :width size1 :height size2}))

(s/defn create-set-of-keywords :- #{:red :green :blue}
  [keywords :- [s/Keyword]]
  (into #{:red :green :blue} (take 0 keywords)))

(s/defn create-vector-of-ints :- [s/Int]
  [numbers :- [s/Int]]
  numbers)

(s/defn create-string-to-int-map :- {s/Str s/Int}
  [map-keys :- [s/Str] map-values :- [s/Int]]
  (zipmap map-keys map-values))

;; Custom primitives
(s/defn create-primitive-string :- m/PrimStr
  [input :- s/Str]
  input)

(s/defn create-primitive-int :- m/PrimInt
  [input :- s/Int]
  input)

(s/defn create-primitive-bool :- m/PrimBool
  [input :- s/Bool]
  input)

;; Nested schemas
(s/defn create-product :- m/Product
  [sku :- (s/eq "PROD-001")
   prod-name :- s/Str
   category :- (s/enum :electronics :clothing :books :home)
   price :- s/Num
   availability :- (s/conditional
                    #(map? %) {:in_stock s/Int
                               :warehouse (s/enum :east :west :central)}
                    #(= % :out_of_stock) (s/eq :out_of_stock))
   tags :- #{s/Keyword}
   created :- s/Inst
   updated :- (s/maybe s/Inst)
   validation-fn :- fn?
   image-pattern :- #"^https://.*\.(jpg|png)$"]
  {:sku sku
   :name prod-name
   :category category
   :price price
   :availability availability
   :tags tags
   :metadata {:created created
              :updated updated
              :validation_fn validation-fn
              :image_pattern image-pattern}})

(s/defn create-employee :- m/Employee
  [id :- s/Uuid
   legal-name :- s/Str
   email :- s/Str
   street :- s/Str
   city :- s/Str
   zipcode :- s/Str
   role :- (s/pred #{:manager :developer :designer})
   skills :- #{s/Keyword}
   salary :- s/Num]
  {:id id
   :personal {:name legal-name
              :email email
              :address {:street street
                        :city city
                        :zipcode zipcode}}
   :role role
   :skills skills
   :salary salary})

(s/defn create-order :- m/Order
  [id :- s/Str
   customer-name :- s/Str
   customer-tier :- (s/pred #{:bronze :silver :gold})
   items :- [[s/Str s/Int s/Num]]
   shipping-method :- (s/maybe (s/pred #{:standard :express}))
   shipping-address :- (s/maybe s/Str)
   total :- s/Num]
  {:id id
   :customer {:name customer-name
              :tier customer-tier}
   :items items
   :shipping (when shipping-method
               {:method shipping-method
                :address shipping-address})
   :total total})

(s/defn create-animal :- m/Animal
  [animal-type :- s/Keyword
   animal-name :- s/Str
   age :- (s/maybe s/Int)
   owner-name :- (s/maybe s/Str)
   owner-phone :- (s/maybe s/Str)]
  {:type animal-type
   :name animal-name
   :age age
   :owner (when (and owner-name owner-phone)
            {:name owner-name
             :phone owner-phone})})

(s/defn create-student :- m/Student
  [id :- s/Int
   legal-name :- s/Str
   email :- s/Str
   year :- s/Int
   courses :- {s/Str m/Course}
   grades :- {s/Str s/Any}
   gpa :- (s/maybe s/Num)]
  {:id id
   :info {:name legal-name
          :email email
          :year year}
   :courses courses
   :grades grades
   :gpa gpa})

(s/defn create-course :- m/Course
  [code :- s/Str
   title :- s/Str
   credits :- s/Int
   instructor :- (s/maybe s/Str)]
  {:code code
   :title title
   :credits credits
   :instructor instructor})

(s/defn create-person-age :- m/PersonAge
  [value :- m/PersonAge]
  value)

(s/defn create-order-item :- m/OrderItem
  [value :- m/OrderItem]
  value)

(s/defn create-project :- m/Project
  [value :- m/Project]
  value)

(s/defn create-grade :- m/Grade
  [value :- m/Grade]
  value)

;; Function complex
(s/defn create-config-validator :- m/ConfigValidator
  [port :- pos-int?
   db-config :- (s/maybe {:host s/Str
                          :port (s/eq 5432)
                          :ssl (s/conditional #(= % :required) (s/eq :required)
                                              #(= % :disabled) (s/eq :disabled))})
   auth-fn :- (s/maybe h/valid-auth-fn?)
   log-level :- (s/enum :debug :info :warn :error)]
  {:service_name 'user-service
   :port port
   :db_config db-config
   :auth_fn auth-fn
   :log_level log-level})

(s/defn create-user-profile :- m/UserProfile
  [id :- s/Uuid
   username :- h/username-valid?
   permissions :- #{(s/enum :read :write :admin)}
   metadata :- (s/maybe {s/Keyword h/metadata-value-valid?})
   created-at :- s/Inst
   validator-fn :- (s/maybe fn?)]
  {:id id
   :username username
   :status 'active
   :permissions permissions
   :metadata metadata
   :created_at created-at
   :validator_fn validator-fn})

(s/defn create-api-endpoint :- m/APIEndpoint
  [path :- s/Str
   handler :- fn?
   middleware :- [(s/maybe fn?)]
   params :- (s/maybe {s/Keyword h/params-value-valid?})
   response-validator :- (s/maybe h/response-validator?)
   auth :- h/auth-valid?]
  {:path path
   :method 'POST
   :handler handler
   :middleware middleware
   :validation {:params params
                :response_validator response-validator}
   :auth auth})

(s/defn create-game-entity :- m/GameEntity
  [entity-type :- (s/enum 'player 'npc 'item 'terrain)
   id :- s/Uuid
   x :- number? y :- number? z :- (s/maybe number?)
   properties :- {s/Keyword h/property-value-valid?}
   behavior :- (s/maybe {:ai_fn (s/maybe fn?)
                         :trigger_condition (s/eq 'on_interaction)
                         :state h/behavior-state-valid?})
   metadata :- (s/maybe {:creator (s/eq 'system)
                         :version h/version-string?
                         :tags #{s/Symbol}})]
  {:entity_type entity-type
   :id id
   :position {:x x :y y :z z}
   :properties properties
   :behavior behavior
   :metadata metadata})

(s/defn create-workflow-step :- m/WorkflowStep
  [step-id :- s/Symbol
   step-type :- (s/enum 'transform 'validate 'aggregate)
   function :- h/function-valid?
   inputs :- [(s/maybe {s/Keyword h/input-value-valid?})]
   output-validator :- (s/maybe h/arity-1-fn?)]
  {:step_id step-id
   :type step-type
   :function function
   :inputs inputs
   :output_validator output-validator
   :error_handler 'default})

;; Medium complex
(s/defn create-company :- m/Company
  [headquarters :- m/CompanyHeadquarters
   departments  :- m/CompanyDepartments
   financial    :- m/CompanyFinancials]
  {:headquarters headquarters
   :departments  departments
   :financial    financial})

(s/defn create-post :- m/Post
  [uuid :- s/Uuid
   content :- s/Str
   author-username :- s/Str
   author-display-name :- s/Str
   created-at :- s/Inst]
  {:id uuid
   :author {:username author-username
            :display_name author-display-name
            :verified false
            :follower_count 0}
   :content {:text content
             :mentions []
             :hashtags #{}
             :media nil}
   :engagement {:likes 0
                :shares 0
                :comments_enabled true}
   :visibility :public
   :created_at created-at
   :expires_at nil})

(s/defn create-leaderboard :- m/Leaderboard
  [season :- s/Int
   entries :- [{:player {:id s/Uuid
                         :username s/Str
                         :rank_tier (s/enum :bronze :silver :gold :platinum :diamond)}
                :stats {:matches_played s/Int
                        :wins s/Int
                        :kills s/Int
                        :score_breakdown {(s/enum :placement
                                                  :eliminations
                                                  :survival_time) s/Int}}
                :achievements #{(s/enum :first_win
                                        :hundred_kills
                                        :survivor
                                        :champion)}
                :rating s/Int
                :last_active s/Inst}]
   region :- (s/enum :na :eu :asia :oce)
   mode :- (s/enum :solo :duo :squad)
   updated-at :- s/Inst
   version :- s/Str]
  {:game_id "BATTLE_ROYALE_2024"
   :season season
   :entries (mapv
             (fn [{:keys [rating] :as entry}]
               (assoc entry
                      :rating
                      (if (>= rating 2000)
                        {:value rating
                         :confidence 0.95
                         :tier :master}
                        rating)))
             entries)
   :metadata {:updated_at updated-at
              :version version
              :region region
              :mode mode}})

(s/defn create-api-config-complex :- m/APIConfig
  [value :- m/APIConfig]
  value)

;; Ultra complex
(s/defn create-game-character :- m/GameCharacter
  [id :- s/Uuid
   username :- s/Str
   level :- s/Int
   char-class :- (s/enum :warrior :mage)
   inventory :- m/InventorySpec
   guild :- (s/maybe m/GuildSpec)]
  {:id id
   :profile {:username username
             :level level
             :class char-class}
   :stats (case char-class
            :mage {:intelligence 10
                   :mana 50
                   :spells #{:fireball :heal}}
            :warrior {:strength 15
                      :armor 20
                      :weapons ["sword" "shield"]})
   :inventory inventory
   :guild guild})

(s/defn create-experiment :- m/Experiment
  [id :- s/Str
   metadata :- m/ExperimentMetadata
   methodology :- m/MethodologySpec
   results :- m/ResultsSpec]
  {:id id
   :metadata metadata
   :methodology methodology
   :results results})

(s/defn create-iot-device :- m/IoTDevice
  [device-id :- s/Uuid
   model :- (s/eq "SENSOR_PRO_V3")
   firmware :- s/Str
   building :- s/Str
   floor :- s/Int
   lat :- s/Num
   lng :- s/Num
   zone :- (s/enum :office :warehouse :lobby :parking)
   humidity-calibration-date :- s/Inst
   motion-sensor :- (s/maybe {:sensitivity (s/enum :low :medium :high)
                              :detection_range s/Int})
   network-protocol :- (s/enum :wifi :ethernet :lora)
   certificate :- s/Str
   status :- (s/enum :active :maintenance :offline)
   uptime :- (s/maybe s/Int)
   last-heartbeat :- (s/maybe s/Inst)
   maintenance-reason :- (s/maybe s/Str)
   scheduled-return :- (s/maybe s/Inst)]
  {:device_id device-id
   :model model
   :firmware firmware
   :location {:building building
              :floor floor
              :coordinates {:lat lat :lng lng}
              :zone zone}
   :sensors (cond-> {:temperature {:unit :celsius
                                   :range {:min -40 :max 85}
                                   :precision 0.1}
                     :humidity {:unit :percent
                                :calibration_date humidity-calibration-date}}
              motion-sensor (assoc :motion motion-sensor))
   :network {:protocol network-protocol
             :security {:encryption :aes256
                        :certificate certificate}}
   :status (case status
             :active {:uptime uptime
                      :last_heartbeat last-heartbeat}
             :maintenance {:reason maintenance-reason
                           :scheduled_return scheduled-return}
             :offline :connection_lost)})

;; Parameter types
(s/defn int-param-to-string :- s/Str
  [x :- s/Int]
  (str x))

(s/defn string-param-to-bool :- s/Bool
  [str-name :- s/Str]
  (not (empty? str-name)))

(s/defn bool-param-to-int :- s/Int
  [active :- s/Bool]
  (if active 1 0))

(s/defn multi-param-create-product :- m/Product
  [sku :- s/Str
   prod-name :- s/Str
   category :- (s/enum :electronics :clothing :books :home)
   price :- s/Num
   in-stock :- s/Int
   tags :- #{s/Keyword}
   created :- s/Inst
   image-url :- s/Str]
  {:sku sku
   :name prod-name
   :category category
   :price price
   :availability (if (> in-stock 0)
                   {:in_stock in-stock
                    :warehouse :central}
                   :out_of_stock)
   :tags tags
   :metadata {:created created
              :updated nil
              :image_pattern image-url}})

(s/defn complex-param-create-game-entity :- m/GameEntity
  [entity-type :- (s/enum 'player 'npc 'item 'terrain)
   id :- s/Uuid
   x :- number?
   y :- number?
   z :- (s/maybe number?)
   properties :- {s/Keyword h/property-value-valid?}
   ai-fn :- (s/maybe fn?)
   behavior-state :- (s/maybe h/behavior-state-valid?)
   metadata-creator :- (s/maybe (s/eq 'system))
   metadata-version :- (s/maybe h/version-string?)
   metadata-tags :- (s/maybe #{s/Symbol})]
  {:entity_type entity-type
   :id id
   :position {:x x
              :y y
              :z z}
   :properties properties
   :behavior (when (or ai-fn behavior-state)
               {:ai_fn ai-fn
                :trigger_condition 'on_interaction
                :state behavior-state})
   :metadata (when (or metadata-creator metadata-version metadata-tags)
               {:creator metadata-creator
                :version metadata-version
                :tags metadata-tags})})

;; Collection types
(s/defn create-map-value :- m/MapVal
  [users :- [{:age s/Int :name s/Str}]]
  (first users))

(s/defn create-vector-value :- m/VectorVal
  [numbers :- s/Int]
  [(str numbers)])

(s/defn create-set-value :- m/SetVal
  [items :- {:id s/Int :name s/Str}]
  #{(:name items)})

;; Multi-arity simple
(s/defn multi-print-greet :- s/Str
  ([first-name :- s/Str]
   (multi-print-greet first-name "Hello"))

  ([first-name :- s/Str greeting :- s/Str]
   (str greeting ", " first-name)))

(s/defn multi-print-bool :- s/Str
  ([b :- s/Bool]
   (if b "true" "false"))

  ([b :- s/Bool prefix :- s/Str]
   (str prefix (if b "true" "false"))))

(s/defn multi-in-between :- s/Bool
  ([x :- s/Int min-val :- s/Int max-val :- s/Int]
   (<= min-val x max-val))

  ([x :- s/Int max-val :- s/Int]
   (multi-in-between x 0 max-val)))

(s/defn multi-log-message :- s/Str
  ([msg :- s/Str]
   (str "[INFO] " msg))

  ([level :- s/Str msg :- s/Str]
   (str "[" level "] " msg))

  ([level :- s/Str msg :- s/Str context :- {s/Keyword s/Any}]
   (str "[" level "] " msg " | context: " context))

  ([level :- s/Str msg :- s/Str context :- {s/Keyword s/Any} & tags :- [s/Keyword]]
   (str "[" level "] " msg " | context: " context " | tags: " (vec tags))))

(s/defn multi-duration-in-seconds :- s/Int
  ([seconds :- s/Int]
   seconds)

  ([minutes :- s/Int seconds :- s/Int]
   (+ (* 60 minutes) seconds))

  ([hours :- s/Int minutes :- s/Int seconds :- s/Int]
   (+ (* 3600 hours) (* 60 minutes) seconds)))

;; Multi-arity nested
(s/defn  multi-validate-conforms :- s/Bool
  ([value :- s/Int]
   (int? value))

  ([value :- s/Str min-length :- s/Int]
   (and (string? value) (>= (count value) min-length))))

(s/defn multi-prepare-course :- m/Course
  ([course :- m/Course]
   (-> course
       (update :credits #(if (int? %) % 3))
       (update :instructor #(or % "TBA"))))

  ([course :- m/Course instructor :- s/Str]
   (-> course
       (assoc :instructor instructor)
       multi-prepare-course))

  ([course :- m/Course instructor :- s/Str credits :- s/Int]
   (-> course
       (assoc :instructor instructor
              :credits credits)
       multi-prepare-course)))

(s/defn multi-handle-animal :- s/Str
  ([animal :- m/Animal]
   (str "Handling " (:type animal) " named " (:name animal)))

  ([animal :- m/Animal action :- s/Keyword]
   (str "Performing " (name action) " on " (:type animal) " " (:name animal)))

  ([animal :- m/Animal action :- s/Keyword duration :- s/Int]
   (str "Performing " (name action) " on " (:type animal) " " (:name animal)
        " for " duration " minutes")))

;; Docstring simple
(s/defn doc-add :- s/Int
  "Adds two numbers together"
  [x :- s/Int y :- s/Int]
  (+ x y))

(s/defn doc-greet :- s/Str
  "Greets a person with optional formatting"
  ([first-name :- s/Str]
   (str "Hello " first-name))
  ([first-name :- s/Str last-name :- s/Str]
   (str "Hello " first-name " " last-name)))

(s/defn doc-format-name :- s/Str
  "Formats a person's name in various ways"
  ([first-name :- s/Str]
   first-name)
  ([first-name :- s/Str last-name :- s/Str]
   (str first-name " " last-name))
  ([first-name :- s/Str middle-name :- s/Str last-name :- s/Str]
   (str first-name " " middle-name " " last-name)))

(s/defn doc-calculate-total :- s/Num
  "Calculates total with optional tax and discount"
  ([price :- s/Num]
   price)
  ([price :- s/Num tax-rate :- s/Num]
   (* price (+ 1 tax-rate)))
  ([price :- s/Num tax-rate :- s/Num discount :- s/Num]
   (* (- price discount) (+ 1 tax-rate))))

;; Docstring nested
(s/defn doc-create-animal :- m/Animal
  "Creates an animal with flexible parameters"
  ([animal-type :- (s/enum :dog :cat :bird) animal-name :- s/Str]
   {:type animal-type :name animal-name :age nil :owner nil})

  ([animal-type :- (s/enum :dog :cat :bird) animal-name :- s/Str age :- s/Int]
   {:type animal-type :name animal-name :age age :owner nil})

  ([animal-type :- (s/enum :dog :cat :bird) animal-name :- s/Str age :- s/Int owner-name :- s/Str owner-phone :- s/Str]
   {:type animal-type
    :name animal-name
    :age age
    :owner {:name owner-name :phone owner-phone}}))

(s/defn doc-create-pred-user-profile :- m/PredUserProfile
  "Creates a validated user profile with flexible parameters"
  ([age :- s/Int email :- s/Str created :- s/Inst]
   {:user {:age age
           :email email
           :scores [85]}
    :meta {:active true
           :created created}})

  ([age :- s/Int email :- s/Str scores :- [s/Int] created :- s/Inst]
   {:user {:age age
           :email email
           :scores scores}
    :meta {:active true
           :created created}})

  ([age :- s/Int email :- s/Str scores :- [s/Int] active :- s/Bool created :- s/Inst]
   {:user {:age age
           :email email
           :scores scores}
    :meta {:active active
           :created created}}))

;; Metadata simple
(s/defn ^{:doc {:summary "Adds two numbers"
                :params  [{:name :x :type s/Int}
                          {:name :y :type s/Int}]
                :returns {:type s/Int}}}
  meta-add :- s/Int
  [x :- s/Int y :- s/Int]
  (+ x y))

(s/defn ^{:doc {:summary "Greets a user"
                :arities [{:args [:first-name]
                           :desc "Simple greeting"}
                          {:args [:first-name :last-name]
                           :desc "Full name greeting"}]}}
  meta-greet :- s/Str
  ([first-name :- s/Str]
   (str "Hello " first-name))

  ([first-name :- s/Str last-name :- s/Str]
   (str "Hello " first-name " " last-name)))

(s/defn ^{:doc {:summary "Formats a person's name in various ways"
                :arities [{:args [:first-name]
                           :desc "Returns first name only"}
                          {:args [:first-name :last-name]
                           :desc "Returns first and last name"}
                          {:args [:first-name :middle-name :last-name]
                           :desc "Returns full name with middle name"}]
                :returns {:type s/Str}}}
  meta-format-name :- s/Str

  ([first-name :- s/Str]
   first-name)

  ([first-name :- s/Str last-name :- s/Str]
   (str first-name " " last-name))

  ([first-name :- s/Str middle-name :- s/Str last-name :- s/Str]
   (str first-name " " middle-name " " last-name)))

(s/defn ^{:doc {:summary "Calculates total with optional tax and discount"
                :arities [{:args [:price]
                           :desc "Returns base price"}
                          {:args [:price :tax-rate]
                           :desc "Applies tax rate to price"}
                          {:args [:price :tax-rate :discount]
                           :desc "Applies discount then tax"}]
                :returns {:type s/Num}}}
  meta-calculate-total :- s/Num

  ([price :- s/Num]
   price)

  ([price :- s/Num tax-rate :- s/Num]
   (* price (+ 1 tax-rate)))

  ([price :- s/Num tax-rate :- s/Num discount :- s/Num]
   (* (- price discount) (+ 1 tax-rate))))

;; Metadata nested
(s/defn ^{:doc {:summary "Create animal entity"
                :entity :animal
                :fields {:type {:enum [:dog :cat :bird]}
                         :name {:type s/Str}
                         :age {:type s/Int :optional true}
                         :owner {:type :owner :optional true}}}}
  meta-create-animal :- m/Animal

  ([animal-type :- (s/enum :dog :cat :bird)
    animal-name :- s/Str]

   {:type animal-type
    :name animal-name
    :age nil
    :owner nil})

  ([animal-type :- (s/enum :dog :cat :bird)
    animal-name :- s/Str
    age :- s/Int]

   {:type animal-type
    :name animal-name
    :age age
    :owner nil})

  ([animal-type :- (s/enum :dog :cat :bird)
    animal-name :- s/Str
    age :- s/Int
    owner-name :- s/Str
    owner-phone :- s/Str]

   {:type animal-type
    :name animal-name
    :age age
    :owner {:name owner-name
            :phone owner-phone}}))

(s/defn ^{:doc {:summary "Creates a validated user profile with flexible parameters"
                :entity :PredUserProfile
                :arities [{:args [:age :email :created]
                           :desc "Creates profile with default scores and active=true"}
                          {:args [:age :email :scores :created]
                           :desc "Creates profile with provided scores"}
                          {:args [:age :email :scores :active :created]
                           :desc "Creates profile with explicit active flag"}]
                :returns {:type m/PredUserProfile
                          :shape {:user {:age s/Int
                                         :email s/Str
                                         :scores [s/Int]}
                                  :meta {:active s/Bool
                                         :created s/Inst}}}}}
  meta-create-pred-user-profile :- m/PredUserProfile

  ([age :- s/Int email :- s/Str created :- s/Inst]
   {:user {:age age
           :email email
           :scores [85]}
    :meta {:active true
           :created created}})

  ([age :- s/Int email :- s/Str scores :- [s/Int] created :- s/Inst]
   {:user {:age age
           :email email
           :scores scores}
    :meta {:active true
           :created created}})

  ([age :- s/Int email :- s/Str scores :- [s/Int] active :- s/Bool created :- s/Inst]
   {:user {:age age
           :email email
           :scores scores}
    :meta {:active active
           :created created}}))

;; Docstring and metadata simple
(s/defn ^{:doc {:summary "Adds two numbers"
                :params [{:name :x :type s/Int}
                         {:name :y :type s/Int}]
                :returns {:type s/Int}}}
  doc-meta-add :- s/Int
  "Adds two numbers together"
  [x :- s/Int y :- s/Int]
  (+ x y))

(s/defn ^{:doc {:summary "Greets a person"
                :arities [{:args [:first-name]
                           :desc "Simple greeting"}
                          {:args [:first-name :last-name]
                           :desc "Greeting with full name"}]
                :returns {:type s/Str}}}
  doc-meta-greet :- s/Str
  "Greets a person with optional formatting"
  ([first-name :- s/Str]
   (str "Hello " first-name))

  ([first-name :- s/Str last-name :- s/Str]
   (str "Hello " first-name " " last-name)))

(s/defn ^{:doc {:summary "Formats a person's name"
                :arities [{:args [:first-name]}
                          {:args [:first-name :last-name]}
                          {:args [:first-name :middle-name :last-name]}]
                :returns {:type s/Str}}}
  doc-meta-format-name :- s/Str
  "Formats a person's name in various ways"
  ([first-name :- s/Str]
   first-name)

  ([first-name :- s/Str last-name :- s/Str]
   (str first-name " " last-name))

  ([first-name :- s/Str middle-name :- s/Str last-name :- s/Str]
   (str first-name " " middle-name " " last-name)))

(s/defn ^{:doc {:summary "Calculates total with optional tax and discount"
                :arities [{:args [:price]}
                          {:args [:price :tax-rate]}
                          {:args [:price :tax-rate :discount]}]
                :returns {:type s/Num}}}
  doc-meta-calculate-total :- s/Num
  "Calculates total with optional tax and discount"
  ([price :- s/Num]
   price)

  ([price :- s/Num tax-rate :- s/Num]
   (* price (+ 1 tax-rate)))

  ([price :- s/Num tax-rate :- s/Num discount :- s/Num]
   (* (- price discount) (+ 1 tax-rate))))

;; Docstring and metadata nested
(s/defn ^{:doc {:summary "Creates an animal entity"
                :entity :animal
                :fields {:type {:enum [:dog :cat :bird]}
                         :name {:type s/Str}
                         :age {:type s/Int :optional true}
                         :owner {:type :owner :optional true}}}}
  doc-meta-create-animal :- m/Animal
  "Creates an animal with flexible parameters"

  ([animal-type :- (s/enum :dog :cat :bird)
    animal-name :- s/Str]

   {:type animal-type
    :name animal-name
    :age nil
    :owner nil})

  ([animal-type :- (s/enum :dog :cat :bird)
    animal-name :- s/Str
    age :- s/Int]

   {:type animal-type
    :name animal-name
    :age age
    :owner nil})

  ([animal-type :- (s/enum :dog :cat :bird)
    animal-name :- s/Str
    age :- s/Int
    owner-name :- s/Str
    owner-phone :- s/Str]

   {:type animal-type
    :name animal-name
    :age age
    :owner {:name owner-name
            :phone owner-phone}}))

(s/defn ^{:doc {:summary "Creates a validated user profile"
                :entity :PredUserProfile
                :arities [{:args [:age :email :created]
                           :desc "Default scores and active=true"}
                          {:args [:age :email :scores :created]
                           :desc "Provided scores"}
                          {:args [:age :email :scores :active :created]
                           :desc "Explicit active flag"}]
                :returns {:type m/PredUserProfile
                          :shape {:user {:age s/Int
                                         :email s/Str
                                         :scores [s/Int]}
                                  :meta {:active s/Bool
                                         :created s/Inst}}}}}
  doc-meta-create-pred-user-profile :- m/PredUserProfile
  "Creates a validated user profile with flexible parameters"

  ([age :- s/Int email :- s/Str created :- s/Inst]
   {:user {:age age
           :email email
           :scores [85]}
    :meta {:active true
           :created created}})

  ([age :- s/Int email :- s/Str scores :- [s/Int] created :- s/Inst]
   {:user {:age age
           :email email
           :scores scores}
    :meta {:active true
           :created created}})

  ([age :- s/Int email :- s/Str scores :- [s/Int] active :- s/Bool created :- s/Inst]
   {:user {:age age
           :email email
           :scores scores}
    :meta {:active active
           :created created}}))

;; Destructuring map
(s/defn destruct-map-keys :- s/Str
  [{:keys [name age] :as user} :- m/PredUser]
  (str name " (age " age ")"))

(s/defn destruct-map-mixed-with-simple :- s/Str
  [{:keys [id name] :as user} :- m/PredUser
   prefix :- s/Str]
  (str prefix " #" id " " name))

(s/defn destruct-map-just-as :- s/Str
  [{:as user} :- m/PredUser]
  (str (:name user) " is " (:age user)))

;; Destructuring vector
(s/defn destruct-vector-sum :- s/Int
  [[x y z] :- [s/Int s/Int s/Int]]
  (+ x y z))

(s/defn destruct-vector-mixed-with-simple :- s/Str
  [[x y] :- [s/Int s/Int]
   label :- s/Str]
  (str label ": (" x ", " y ")"))

(s/defn destruct-vector-with-map :- s/Str
  [[x y] :- [s/Int s/Int]
   {:keys [label color]} :- {:label s/Str :color s/Keyword}]
  (str label " (" x "," y ") " (name color)))

;; Destructuring multi-arity
(s/defn destruct-multi-arity :- s/Str
  ([{:keys [name] :as user} :- m/PredUser]
   (str "Hello, " name))
  ([{:keys [name age]} :- m/PredUser greeting :- s/Str]
   (str greeting ", " name " (age " age ")")))

(s/defn destruct-multi-arity-3 :- s/Str
  ([x :- s/Int]
   (str "single: " x))
  ([x :- s/Int y :- s/Int]
   (str "double: " x "+" y))
  ([x :- s/Int y :- s/Int z :- s/Int]
   (str "triple: " x "+" y "+" z)))

(s/defn destruct-multi-arity-mixed :- s/Int
  ([{:keys [a b]} :- {:a s/Int :b s/Int}]
   (+ a b))
  ([x :- s/Int y :- s/Int]
   (+ x y)))

;; Destructuring no destructuring
(s/defn destruct-no-destr-simple :- s/Int
  [x :- s/Int y :- s/Int]
  (+ x y))

(s/defn destruct-no-destr-3 :- s/Str
  [a :- s/Str b :- s/Str c :- s/Str]
  (str a b c))

(s/defn destruct-no-destr-return :- s/Int
  [x :- s/Int]
  (* x x))

;; Destructuring rest args
(s/defn destruct-rest-map :- s/Str
  [user-name :- s/Str & {:keys [age city] :as opts} :- {s/Keyword s/Any}]
  (str user-name " age=" age " city=" city))

(s/defn destruct-rest-vector :- s/Int
  [x :- s/Int y :- s/Int & [z w] :- [s/Int s/Int]]
  (+ x y (or z 0) (or w 0)))

(s/defn destruct-rest-mixed :- s/Str
  [prefix :- s/Str {:keys [label]} :- {:label s/Str} & {:keys [color size] :as style} :- {s/Keyword s/Any}]
  (str prefix " " label " " color " " size))

;; Destructuring nested
(s/defn destruct-nested-map :- s/Str
  [{:keys [name] {:keys [street city]} :address} :- {:name s/Str :address {:street s/Str :city s/Str}}]
  (str name " lives at " street ", " city))

(s/defn destruct-nested-vector :- s/Int
  [[x [y z]] :- [s/Int [s/Int s/Int]]]
  (+ x y z))

(s/defn destruct-nested-mixed :- s/Str
  [{:keys [name] [x y] :coords} :- {:name s/Str :coords [s/Int s/Int]}]
  (str name " at (" x "," y ")"))

(s/defn destruct-nested-deep-map :- s/Str
  [{:keys [a] {:keys [b] {:keys [c]} :inner} :outer}
   :- {:a s/Str :outer {:b s/Str :inner {:c s/Str}}}]
  (str a b c))

(s/defn destruct-nested-deep-vector :- s/Int
  [[[x y] z] :- [[s/Int s/Int] s/Int]]
  (+ x y z))

(s/defn destruct-nested-deep-mixed :- s/Str
  [{:keys [user] [{:keys [street city]}] :addresses}
   :- {:user s/Str :addresses [{:street s/Str :city s/Str}]}]
  (str user " lives at " street ", " city))

;; Destructuring :or
(s/defn destruct-or-basic :- s/Str
  [{:keys [name greeting] :or {greeting "Hello"}} :- {:name s/Str :greeting s/Str}]
  (str greeting ", " name))

(s/defn destruct-or-nested :- s/Str
  [{:keys [name] {:keys [street city zip] :or {zip "00000"}} :address}
   :- {:name s/Str :address {:street s/Str :city s/Str :zip s/Str}}]
  (str name " at " street ", " city " " zip))

(s/defn destruct-or-rest :- s/Str
  [user-name :- s/Str & {:keys [greeting prefix] :or {greeting "Hello" prefix "Mr."}} :- {:greeting s/Str :prefix s/Str}]
  (str prefix " " user-name ", " greeting))

;; Destructuring :syms
(s/defn destruct-syms :- s/Str
  [{user-name 'name user-age 'age} :- {'name s/Str 'age s/Int}]
  (str user-name " is " user-age))

(s/defn destruct-syms-or :- s/Str
  [{user-name 'name user-role 'role :or {user-role "viewer"}} :- {'name s/Str 'role s/Str}]
  (str user-name " [" user-role "]"))

(s/defn destruct-syms-mixed :- s/Str
  [{user-name 'name user-age 'age} :- {'name s/Str 'age s/Int}
   prefix :- s/Str]
  (str prefix " " user-name " is " user-age))
