(ns schemallic.fixtures.functions.invalid
  (:require [schemallic.core :as s]
            [schemallic.fixtures.models.schema :as m]))

(comment s/defn s/Bool m/PrimStr m/PrimInt)

;; Primitive types
(def bool-to-string
  '(s/defn bool-to-string :- s/Str
     [b :- s/Bool]
     42))

(def bool-to-number
  '(s/defn bool-to-number :- s/Num
     [b :- s/Bool]
     "not a number"))

(def string-to-integer
  '(s/defn string-to-number :- s/Int
     [s :- s/Str]
     false))

(def string-to-bool
  '(s/defn string-to-bool :- s/Bool
     [s :- s/Str]
     "not boolean"))

(def int-to-string
  '(s/defn int-to-string :- s/Str
     [i :- s/Int]
     123))

(def int-to-bool
  '(s/defn int-to-bool :- s/Bool
     [i :- s/Int]
     :not-boolean))

(def number-to-string
  '(s/defn number-to-string :- s/Str
     [n :- s/Num]
     [1 2 3]))

(def keyword-to-string
  '(s/defn keyword-to-string :- s/Str
     [k :- s/Keyword]
     {:not "string"}))

(def symbol-to-string
  '(s/defn symbol-to-string :- s/Str
     [sym :- s/Symbol]
     nil))

(def uuid-to-string
  '(s/defn uuid-to-string :- s/Str
     [u :- s/Uuid]
     42.5))

(def inst-to-string
  '(s/defn inst-to-string :- s/Str
     [i :- s/Inst]
     123))

;; Basic predicates
(def number-to-positive
  '(s/defn number-to-positive :- (s/pred pos?)
     [n :- s/Num]
     -5))

(def string-to-non-empty
  '(s/defn string-to-non-empty :- (s/pred #(and (string? %) (not (empty? %))))
     [s :- s/Str]
     ""))

(def int-to-even
  '(s/defn int-to-even :- (s/pred even?)
     [n :- s/Int]
     13))

(def string-to-email-format
  '(s/defn string-to-email-format :- (s/pred #(re-matches #".+@.+\..+" %))
     [email :- s/Str]
     "not-an-email"))

(def age-to-adult
  '(s/defn age-to-adult :- (s/pred #(>= % 18))
     [age :- s/Int]
     12))

;; Nested predicates
(def generate-pred-user
  '(s/defn generate-pred-user :- m/PredUser
     [id :- s/Int name :- s/Str age :- s/Int]
     {:id "not-int" :name 123 :age "not-int"}))

(def generate-pred-user-scores
  '(s/defn generate-pred-user-scores :- m/PredUserScores
     [user-id :- s/Int scores :- [s/Int]]
     {:user-id "not-int" :scores "not-vector"}))

(def generate-pred-coordinate
  '(s/defn generate-pred-coordinate :- m/PredCoordinate
     [x :- s/Num y :- s/Num]
     {:x "not-number" :y "not-number"}))

(def generate-pred-vector-bounded-ints
  '(s/defn generate-pred-vector-bounded-ints :- m/PredVectorOfBoundedInts
     [ints :- [s/Int]]
     ["not" "ints" "here"]))

(def generate-pred-product
  '(s/defn generate-pred-product :- m/PredProduct
     [name :- s/Str price :- s/Num]
     {:name 123 :price "not-number"}))

;; Complex predicates
(def password-to-strong
  '(s/defn password-to-strong :- (s/pred #(and (string? %)
                                               (>= (count %) 8)
                                               (re-find #"[A-Z]" %)
                                               (re-find #"[0-9]" %)))
     [pwd :- s/Str]
     "weak"))

;; Basic cond-pre
(def create-cond-pre-int-or-c
  '(s/defn create-cond-pre-int-or-c :- m/CondPreIntOrC
     [choice :- s/Keyword]
     "neither int nor map"))

(def create-cond-pre-a-map-or-c-map
  '(s/defn create-cond-pre-a-map-or-c-map :- m/CondPreAMapOrCMap
     [choice :- s/Keyword]
     {:type :b :data "invalid"}))

;; Nested cond-pre
(def create-cond-pre-idk
  '(s/defn create-cond-pre-idk :- m/CondPreIdK
     [id :- s/Int type :- s/Keyword]
     {:id "not-int" :type "not-keyword"}))

(def create-cond-pre-username
  '(s/defn create-cond-pre-username :- m/CondPreUsername
     [username :- s/Str type :- s/Keyword]
     {:username 123 :type "not-keyword"}))

(def create-cond-pre-pet
  '(s/defn create-cond-pre-pet :- m/CondPrePet
     [type :- s/Keyword legs :- s/Int]
     {:type "not-keyword" :legs "not-int"}))

(def create-cond-pre-mixed
  '(s/defn create-cond-pre-mixed :- m/CondPreMixed
     [category :- s/Keyword value :- s/Int]
     {:category "not-keyword" :value "not-int"}))

(def create-cond-pre-profile
  '(s/defn create-cond-pre-profile :- m/CondPreProfile
     [role :- s/Keyword admin-level :- s/Int]
     {:role "not-keyword" :admin-level "not-int"}))

;; Complex cond-pre
(def create-cond-pre-user-settings
  '(s/defn create-cond-pre-user-settings :- m/CondPreUserSettings
     [theme :- s/Keyword notifications :- s/Keyword]
     {:theme "not-keyword" :notifications "not-keyword"}))

(def create-cond-pre-game-stats
  '(s/defn create-cond-pre-game-stats :- m/CondPreGameStats
     [level :- s/Int xp :- s/Int]
     {:level "not-int" :xp "not-int"}))

(def create-cond-pre-api-route
  '(s/defn create-cond-pre-api-route :- m/CondPreApiRoute
     [method :- s/Keyword body :- {s/Any s/Any}]
     {:method "not-keyword" :body "not-map"}))

(def create-cond-pre-order-entry
  '(s/defn create-cond-pre-order-entry :- m/CondPreOrderEntry
     [status :- s/Keyword shipped-date :- s/Str]
     {:status "not-keyword" :shipped-date 123}))

(def create-cond-pre-transaction-record
  '(s/defn create-cond-pre-transaction-record :- m/CondPreTransactionRecord
     [type :- s/Keyword amount :- s/Num original-transaction :- s/Any]
     {:type "not-keyword" :amount "not-num" :original-transaction false}))

;; Literal schemas
(def create-literal-string
  '(s/defn create-literal-string :- m/LitString
     [input :- s/Any]
     123))

(def create-literal-number
  '(s/defn create-literal-number :- m/LitNumber
     [input :- s/Any]
     "not-number"))

(def create-literal-boolean
  '(s/defn create-literal-boolean :- m/LitBoolean
     [input :- s/Any]
     "not-boolean"))

(def create-literal-keyword
  '(s/defn create-literal-keyword :- m/LitKeyword
     [input :- s/Keyword]
     "not-keyword"))

(def create-literal-vector
  '(s/defn create-literal-vector :- m/LitVector
     [input :- s/Any]
     {:not "vector"}))

(def create-literal-map
  '(s/defn create-literal-map :- m/LitMap
     [input :- s/Any]
     [1 2 3]))

;; Mixed literals
(def create-literal-mixed-map
  '(s/defn create-literal-mixed-map :- m/LitMixedMap
     [str-input :- s/Str num-input :- s/Num bool-input :- s/Bool]
     {:string 123 :number "not-number" :boolean "not-bool"}))

(def create-literal-mixed-vector
  '(s/defn create-literal-mixed-vector :- m/LitMixedVector
     [items :- [s/Any]]
     {:not "vector"}))

(def create-literal-mixed-set
  '(s/defn create-literal-mixed-set :- m/LitMixedSet
     [base-key :- s/Keyword base-num :- s/Int base-str :- s/Str]
     [1 2 3]))

(def create-literal-mixed-tuple
  '(s/defn create-literal-mixed-tuple :- m/LitMixedTuple
     [prefix :- s/Str multiplier :- s/Int]
     {:not "tuple"}))

;; Nested literals
(def create-literal-config
  '(s/defn create-literal-config :- m/LitConfig
     [env :- s/Str debug :- s/Bool]
     {:host 123 :port "not-number" :ssl "not-bool"}))

(def create-literal-db-connection
  '(s/defn create-literal-db-connection :- m/LitDbConnection
     [database :- s/Str user :- s/Str]
     {:driver 123 :url false}))

(def create-literal-json-like
  '(s/defn create-literal-json-like :- m/LitJsonLike
     [prefix :- s/Str nums :- [s/Int]]
     {:exact 123 :data "not-vector"}))

;; Definite basic
(def create-user-role
  '(s/defn create-user-role :- m/DefUserRole
     [user-type :- s/Keyword level :- s/Int]
     {:role "not-keyword" :permissions 123}))

(def create-api-config
  '(s/defn create-api-config :- m/DefApiConfig
     [base :- s/Str timeout-sec :- s/Int]
     {:base-url 123 :timeout "not-number"}))

;; Definite nested
(def create-docker-config
  '(s/defn create-docker-config :- m/DefDockerConfig
     [image-name :- s/Str port-mapping :- s/Str volume-path :- s/Str]
     {:image 123 :ports "not-vector" :volumes false}))

(def create-cloud-function
  '(s/defn create-cloud-function :- m/DefCloudFunction
     [runtime :- s/Str memory :- s/Str timeout :- s/Str]
     {:runtime 123 :memory false :timeout []}))

(def create-kubernetes-deployment
  '(s/defn create-kubernetes-deployment :- m/DefKubernetesDeployment
     [app-name :- s/Str version :- s/Str kind :- s/Str]
     {:apiVersion 123 :kind false :metadata "not-map"}))

;; Function predicates
(def create-custom-function-predicate
  '(s/defn create-custom-function-predicate :- m/FnCustom
     [input :- s/Str]
     123))

(def create-function-number
  '(s/defn create-function-number :- m/FnNumber
     [num :- s/Int]
     "not-number"))

(def create-function-collection
  '(s/defn create-function-collection :- m/FnCollection
     [items :- [s/Int]]
     {:not "collection"}))

;; Basic constrained
(def create-constrained-user
  '(s/defn create-constrained-user :- (s/constrained
                                       {:id s/Int :name s/Str :email s/Str}
                                       #(pos? (:id %)))
     [id :- s/Int name :- s/Str email :- s/Str]
     {:id -5 :name 123 :email false}))

(def create-constrained-product-positive-price
  '(s/defn create-constrained-product-positive-price :- (s/constrained
                                                         {:name s/Str :price s/Num}
                                                         #(> (:price %) 0))
     [name :- s/Str price :- s/Num]
     {:name 123 :price -10}))

;; Nested constrained
(def create-constrained-vector-positive-ints
  '(s/defn create-constrained-vector-positive-ints :- m/ConstVectorOfPosInts
     [ints :- [s/Int]]
     [-1 -2 -3 -4]))

(def create-constrained-strict-increasing
  '(s/defn create-constrained-strict-increasing :- m/ConstStrictIncreasingVector
     [nums :- [s/Int]]
     [4 3 2 1]))

(def create-constrained-coordinate
  '(s/defn create-constrained-coordinate :- m/ConstCoordinate
     [x :- s/Num y :- s/Num]
     {:x "not-number" :y "not-number"}))

(def create-constrained-user-min-age
  '(s/defn create-constrained-user-min-age :- m/ConstUserWithMinAge
     [name :- s/Str age :- s/Int]
     {:name 123 :age 5}))

(def create-constrained-coordinate-container
  '(s/defn create-constrained-coordinate-container :- m/ConstCoordinateContainer
     [coords :- [{:x s/Num :y s/Num}]]
     {:coordinates "not-vector"}))

(def create-constrained-user-scores
  '(s/defn create-constrained-user-scores :- m/ConstUserScores
     [user-id :- s/Int scores :- [s/Int]]
     {:user-id "not-int" :scores "not-vector"}))

(def create-constrained-user-nickname
  '(s/defn create-constrained-user-nickname :- m/ConstUserNickname
     [name :- s/Str nickname :- s/Str]
     {:name 123 :nickname false}))

(def create-constrained-vector-bounded-ints
  '(s/defn create-constrained-vector-bounded-ints :- m/ConstVectorOfBoundedInts
     [ints :- [s/Int]]
     [999 -999 0]))

(def create-constrained-optional-profile
  '(s/defn create-constrained-optional-profile :- m/ConstOptionalProfile
     [name :- s/Str bio :- s/Str]
     {:name 123 :profile "not-map"}))

(def create-constrained-profile-tuples
  '(s/defn create-constrained-profile-tuples :- m/ConstProfileWithTuples
     [name :- s/Str contacts :- [[s/Str s/Str]]]
     {:name 123 :contacts "not-vector"}))

;; Basic schemas
(def create-regex-pattern-match
  '(s/defn create-regex-pattern-match :- #"[a-z]+@[a-z]+\.[a-z]+"
     [domain :- s/Str]
     "INVALID@EMAIL.COM"))

(def create-version-exact-value
  '(s/defn create-version-exact-value :- (s/eq "1.0.0")
     [input :- s/Any]
     "2.0.0"))

(def create-api-version-number
  '(s/defn create-api-version-number :- (s/eq 42)
     [input :- s/Any]
     43))

(def create-feature-flag-boolean
  '(s/defn create-feature-flag-boolean :- (s/eq true)
     [input :- s/Any]
     false))

(def create-status-enum
  '(s/defn create-status-enum :- (s/enum :active :inactive :pending)
     [preference :- s/Keyword]
     :invalid))

(def create-priority-enum
  '(s/defn create-priority-enum :- (s/enum :high :medium :low)
     [level :- s/Keyword]
     :invalid))

(def create-color-enum
  '(s/defn create-color-enum :- (s/enum :red :green :blue)
     [choice :- s/Keyword]
     :yellow))

(def create-maybe-string
  '(s/defn create-maybe-string :- (s/maybe s/Str)
     [input :- s/Str]
     123))

(def create-maybe-user-map
  '(s/defn create-maybe-user-map :- (s/maybe {:id s/Int :name s/Str})
     [id :- s/Int name :- s/Str]
     {:id "not-int" :name 123}))

(def create-conditional-user-type
  '(s/defn create-conditional-user-type :- (s/conditional
                                            #(= (:type %) :admin) {:type (s/eq :admin) :permissions [s/Str]}
                                            #(= (:type %) :user) {:type (s/eq :user) :name s/Str})
     [user-type :- s/Keyword name :- s/Str permissions :- [s/Str]]
     {:type :invalid :invalid "data"}))

(def create-conditional-shape
  '(s/defn create-conditional-shape :- (s/conditional
                                        #(= (:shape %) :circle) {:shape (s/eq :circle) :radius s/Num}
                                        #(= (:shape %) :rectangle) {:shape (s/eq :rectangle) :width s/Num :height s/Num})
     [shape-type :- s/Keyword size1 :- s/Num size2 :- s/Num]
     {:shape :invalid :invalid "data"}))

(def create-set-of-keywords
  '(s/defn create-set-of-keywords :- #{:red :green :blue}
     [keywords :- [s/Keyword]]
     #{:yellow :purple}))

(def create-vector-of-ints
  '(s/defn create-vector-of-ints :- [s/Int]
     [numbers :- [s/Int]]
     ["not" "ints"]))

(def create-string-to-int-map
  '(s/defn create-string-to-int-map :- {s/Str s/Int}
     [keys :- [s/Str] values :- [s/Int]]
     {"key" "not-int"}))

;; Custom primitives
(def create-primitive-string
  '(s/defn create-primitive-string :- m/PrimStr
     [input :- s/Str]
     123))

(def create-primitive-int
  '(s/defn create-primitive-int :- m/PrimInt
     [input :- s/Int]
     "not-int"))

(def create-primitive-bool
  '(s/defn create-primitive-bool :- m/PrimBool
     [input :- s/Bool]
     "not-bool"))

;; Nested schemas
(def create-product
  '(s/defn create-product :- m/Product
     [id :- s/Int name :- s/Str price :- s/Num]
     {:id "not-int" :name 123 :price "not-num"}))

(def create-employee
  '(s/defn create-employee :- m/Employee
     [id :- s/Int name :- s/Str department :- s/Str]
     {:id "not-int" :name 123 :department false}))

(def create-order
  '(s/defn create-order :- m/Order
     [id :- s/Int items :- [s/Str] total :- s/Num]
     {:id "not-int" :items "not-vector" :total "not-num"}))

(def create-animal
  '(s/defn create-animal :- m/Animal
     [id :- s/Int species :- s/Str breed :- s/Str]
     {:id "not-int" :species 123 :breed false}))

(def create-student
  '(s/defn create-student :- m/Student
     [id :- s/Int name :- s/Str grade :- s/Str course :- s/Str]
     {:id "not-int" :name 123 :grade false :course []}))

(def create-course
  '(s/defn create-course :- m/Course
     [id :- s/Int name :- s/Str credits :- s/Int]
     {:id "not-int" :name 123 :credits "not-int"}))

;; Function complex
(def create-config-validator
  '(s/defn create-config-validator :- m/ConfigValidator
     [rules :- [s/Str] strict-mode :- s/Bool]
     {:rules "not-vector" :strict-mode "not-bool"}))

(def create-user-profile
  '(s/defn create-user-profile :- m/UserProfile
     [id :- s/Int name :- s/Str email :- s/Str preferences :- {s/Any s/Any}]
     {:id "not-int" :name 123 :email false :preferences "not-map"}))

(def create-api-endpoint
  '(s/defn create-api-endpoint :- m/APIEndpoint
     [path :- s/Str method :- s/Str auth-required :- s/Bool]
     {:path 123 :method false :auth-required "not-bool"}))

(def create-game-entity
  '(s/defn create-game-entity :- m/GameEntity
     [id :- s/Int position :- [s/Num] health :- s/Int]
     {:id "not-int" :position "not-vector" :health "not-int"}))

(def create-workflow-step
  '(s/defn create-workflow-step :- m/WorkflowStep
     [name :- s/Str status :- s/Str next-step :- s/Str]
     {:name 123 :status false :next-step []}))

;; Medium complex
(def create-company
  '(s/defn create-company :- m/Company
     [name :- s/Str employees :- s/Int founded :- s/Int]
     {:name 123 :employees "not-int" :founded "not-int"}))

(def create-post
  '(s/defn create-post :- m/Post
     [title :- s/Str content :- s/Str author :- s/Str]
     {:title 123 :content false :author []}))

(def create-leaderboard
  '(s/defn create-leaderboard :- m/Leaderboard
     [rankings :- [{:player s/Str :score s/Int}] season :- s/Str]
     {:rankings "not-vector" :season 123}))

;; Ultra complex
(def create-game-character
  '(s/defn create-game-character :- m/GameCharacter
     [name :- s/Str level :- s/Int skills :- [s/Str]]
     {:name 123 :level "not-int" :skills "not-vector"}))

(def create-experiment
  '(s/defn create-experiment :- m/Experiment
     [name :- s/Str hypothesis :- s/Str results :- [s/Int]]
     {:name 123 :hypothesis false :results "not-vector"}))

(def create-iot-device
  '(s/defn create-iot-device :- m/IoTDevice
     [device-id :- s/Str temperature :- s/Num humidity :- s/Int]
     {:device-id 123 :temperature "not-num" :humidity "not-int"}))

;; Parameter types
(def int-param-to-string
  '(s/defn int-param-to-string :- s/Str
     [x :- s/Int]
     123))

(def string-param-to-bool
  '(s/defn string-param-to-bool :- s/Bool
     [name :- s/Str]
     "not-bool"))

(def bool-param-to-int
  '(s/defn bool-param-to-int :- s/Int
     [active :- s/Bool]
     "not-int"))

(def multi-param-create-product
  '(s/defn multi-param-create-product :- m/Product
     [user :- m/Employee order :- m/Order]
     {:id "not-int" :name 123 :price "not-num"}))

(def complex-param-create-game-entity
  '(s/defn complex-param-create-game-entity :- m/GameEntity
     [character :- m/GameCharacter device :- m/IoTDevice]
     {:id "not-int" :position "not-vector" :health "not-int"}))

;; Collection types
(def create-map-value
  '(s/defn create-map-value :- m/MapVal
     [users :- [{:id s/Int :name s/Str}]]
     "not-map"))

(def create-vector-value
  '(s/defn create-vector-value :- m/VectorVal
     [numbers :- s/Int]
     {:not "vector"}))

(def create-set-value
  '(s/defn create-set-value :- m/SetVal
     [items :- {:id s/Int :name s/Str}]
     [1 2 3]))

;; Multi-arity simple
(def multi-print-greet
  '(s/defn multi-print-greet :- s/Bool
     ([name :- s/Str]
      (multi-print-greet name "Hello"))

     ([name :- s/Str greeting :- s/Str]
      (str greeting ", " name))))

(def multi-print-bool
  '(s/defn multi-print-bool :- s/Int
     ([b :- s/Bool]
      (if b "true" "false"))

     ([b :- s/Bool prefix :- s/Str]
      (str prefix (if b "true" "false")))))

(def multi-in-between
  '(s/defn multi-in-between :- s/Bool
     ([x :- s/Str min :- s/Str max :- s/Str]
      (<= min x max))

     ([x :- s/Str max :- s/Str]
      (multi-in-between x 0 max))))

(def multi-log-message
  '(s/defn multi-log-message :- nil
     ([msg :- s/Str]
      (println "[INFO]" msg))

     ([level :- s/Str msg :- s/Str]
      (println "[" level "]" msg))

     ([level :- s/Str msg :- s/Str context :- {s/Keyword s/Any}]
      (println "[" level "]" msg "| context:" context))

     ([level :- s/Str msg :- s/Str context :- {s/Keyword s/Any} & tags :- [s/Keyword]]
      (println "[" level "]" msg "| context:" context "| tags:" tags))))

(def multi-duration-in-seconds
  '(s/defn multi-duration-in-seconds :- s/Num
     ([seconds :- s/Num]
      seconds)

     ([minutes :- s/Num seconds :- s/Num]
      (+ (* 60 minutes) seconds))

     ([hours :- s/Num minutes :- s/Num seconds :- s/Num]
      (+ (* 3600 hours) (* 60 minutes) seconds))))

;; Multi-arity nested
(def multi-validate-conforms
  '(s/defn multi-validate-conforms :- s/Num
     ([value :- s/Int]
      (int? value))

     ([value :- s/Str min-length :- s/Int]
      (and (string? value) (>= (count value) min-length)))))

(def multi-prepare-course
  '(s/defn multi-prepare-course :- m/Employee
     ([course :- m/APIConfig]
      (-> course
          (update :credits #(if (int? %) % 3))
          (update :instructor #(or % "TBA"))))

     ([course :- m/APIConfig instructor :- s/Str]
      (-> course
          (assoc :instructor instructor)
          multi-prepare-course))

     ([course :- m/APIConfig instructor :- s/Str credits :- s/Int]
      (-> course
          (assoc :instructor instructor
                 :credits credits)
          multi-prepare-course))))

(def multi-handle-animal
  '(s/defn multi-handle-animal :- m/Company
     ([animal :- s/Bool]
      (str "Handling " (:type animal) " named " (:name animal)))

     ([animal :- s/Bool action :- s/Keyword]
      (str "Performing " (name action) " on " (:type animal) " " (:name animal)))

     ([animal :- s/Bool action :- s/Keyword duration :- s/Int]
      (str "Performing " (name action) " on " (:type animal) " " (:name animal)
           " for " duration " minutes"))))

;; Docstring simple
(def doc-add
  '(s/defn doc-add :- s/Str
     "Adds two numbers together"
     [x :- s/Num y :- s/Num]
     "not-a-number"))

(def doc-greet
  '(s/defn doc-greet :- s/Int
     "Greets a person with optional formatting"
     ([name :- s/Str]
      123)
     ([first :- s/Str last :- s/Str]
      false)))

(def doc-format-name
  '(s/defn doc-format-name :- s/Bool
     "Formats a person's name in various ways"
     ([first :- s/Str]
      42)
     ([first :- s/Str last :- s/Str]
      [1 2 3])
     ([first :- s/Str middle :- s/Str last :- s/Str]
      {:not "string"})))

(def doc-calculate-total
  '(s/defn doc-calculate-total :- s/Str
     "Calculates total with optional tax and discount"
     ([price :- s/Num]
      "not-number")
     ([price :- s/Num tax-rate :- s/Num]
      {:invalid "result"})
     ([price :- s/Num tax-rate :- s/Num discount :- s/Num]
      [1 2 3])))

;; Docstring nested
(def doc-create-animal
  '(s/defn doc-create-animal :- m/Employee
     "Creates an animal with flexible parameters"
     ([type :- (s/enum :dog :cat :bird) name :- s/Str]
      {:type "invalid-type" :name 123 :age "not-int" :owner "not-map"})

     ([type :- (s/enum :dog :cat :bird) name :- s/Str age :- s/Int]
      {:type :invalid :name false :age "not-int" :owner 42})

     ([type :- (s/enum :dog :cat :bird) name :- s/Str age :- s/Int owner-name :- s/Str owner-phone :- s/Str]
      {:type 123
       :name [1 2 3]
       :age "not-int"
       :owner {:name 456 :phone false}})))

(def doc-create-pred-user-profile
  '(s/defn doc-create-pred-user-profile :- m/Product
     "Creates a validated user profile with flexible parameters"
     ([age :- s/Int email :- s/Str]
      {:user {:age "not-int"
              :email 123
              :scores "not-vector"}
       :meta {:active "not-bool"
              :created "not-date"}})

     ([age :- s/Int email :- s/Str scores :- [s/Int]]
      {:user {:age false
              :email {:not "string"}
              :scores 42}
       :meta {:active [1 2 3]
              :created "invalid-date"}})

     ([age :- s/Int email :- s/Str scores :- [s/Int] active :- s/Bool]
      {:user {:age "not-int"
              :email false
              :scores "not-vector"}
       :meta {:active 123
              :created []}})

     ([age :- s/Int email :- s/Str scores :- [s/Int] active :- s/Bool created :- inst?]
      {:user {:age {:not "int"}
              :email [1 2 3]
              :scores false}
       :meta {:active "not-bool"
              :created 456}})))

;; Metadata simple
(def meta-add
  '(s/defn ^{:doc {:summary "Adds two numbers"
                   :params [{:name :x :type s/Int}
                            {:name :y :type s/Int}]
                   :returns {:type s/Int}}}
     meta-add :- s/Str
     [x :- s/Int y :- s/Int]
     {:not "a-number"}))

(def meta-greet
  '(s/defn ^{:doc {:summary "Greets a user"
                   :arities [{:args [:first-name]}
                             {:args [:first-name :last-name]}]}}
     meta-greet :- s/Int
     ([first-name :- s/Str]
      "hello")
     ([first-name :- s/Str last-name :- s/Str]
      false)))

(def meta-format-name
  '(s/defn ^{:doc {:summary "Formats a person's name in various ways"
                   :arities [{:args [:first-name]}
                             {:args [:first-name :last-name]}
                             {:args [:first-name :middle-name :last-name]}]
                   :returns {:type s/Str}}}
     meta-format-name :- s/Bool

     ([first-name :- s/Str]
      100)

     ([first-name :- s/Str last-name :- s/Str]
      [1 2 3])

     ([first-name :- s/Str middle-name :- s/Str last-name :- s/Str]
      {:invalid "value"})))

(def meta-calculate-total
  '(s/defn ^{:doc {:summary "Calculates total with optional tax and discount"
                   :arities [{:args [:price]}
                             {:args [:price :tax-rate]}
                             {:args [:price :tax-rate :discount]}]
                   :returns {:type s/Num}}}
     meta-calculate-total :- s/Str

     ([price :- s/Num]
      "not-number")

     ([price :- s/Num tax-rate :- s/Num]
      {:invalid "result"})

     ([price :- s/Num tax-rate :- s/Num discount :- s/Num]
      [1 2 3])))

;; Metadata nested
(def meta-create-animal
  '(s/defn ^{:doc {:summary "Create animal entity"
                   :entity :animal
                   :fields {:type {:enum [:dog :cat :bird]}
                            :name {:type s/Str}
                            :age {:type s/Int :optional true}
                            :owner {:type :owner :optional true}}}}
     meta-create-animal :- m/Employee

     ([animal-type :- (s/enum :dog :cat :bird) animal-name :- s/Str]

      {:type "not-enum"
       :name 123
       :age "invalid"
       :owner "not-map"})

     ([animal-type :- (s/enum :dog :cat :bird)
       animal-name :- s/Str
       age :- s/Int]

      {:type :invalid
       :name false
       :age "not-int"
       :owner 42})

     ([animal-type :- (s/enum :dog :cat :bird)
       animal-name :- s/Str
       age :- s/Int
       owner-name :- s/Str
       owner-phone :- s/Str]

      {:type 999
       :name [1 2]
       :age "wrong"
       :owner {:name 100
               :phone false}})))

(def meta-create-pred-user-profile
  '(s/defn ^{:doc {:summary "Creates a validated user profile with flexible parameters"
                   :entity :PredUserProfile
                   :arities [{:args [:age :email :created]}
                             {:args [:age :email :scores :created]}
                             {:args [:age :email :scores :active :created]}]
                   :returns {:type m/PredUserProfile
                             :shape {:user {:age s/Int
                                            :email s/Str
                                            :scores [s/Int]}
                                     :meta {:active s/Bool
                                            :created s/Inst}}}}}
     meta-create-pred-user-profile :- m/Product

     ([age :- s/Int email :- s/Str created :- s/Inst]

      {:user {:age "not-int"
              :email 123
              :scores "not-vector"}
       :meta {:active "not-bool"
              :created "not-date"}})

     ([age :- s/Int email :- s/Str scores :- [s/Int] created :- s/Inst]

      {:user {:age false
              :email {:not "string"}
              :scores 42}
       :meta {:active [1 2 3]
              :created "invalid-date"}})

     ([age :- s/Int email :- s/Str scores :- [s/Int] active :- s/Bool created :- s/Inst]

      {:user {:age {:not "int"}
              :email [1 2 3]
              :scores false}
       :meta {:active 123
              :created []}})))

;; Docstring and metadata simple
(def doc-meta-add
  '(s/defn ^{:doc {:summary "Adds two numbers"
                   :params [{:name :x :type s/Int}
                            {:name :y :type s/Int}]
                   :returns {:type s/Int}}}
     doc-meta-add :- s/Str
     "Adds two numbers together"
     [x :- s/Int y :- s/Int]
     {:not "number"}))

(def doc-meta-greet
  '(s/defn ^{:doc {:summary "Greets a person"
                   :arities [{:args [:first-name]}
                             {:args [:first-name :last-name]}]}}
     doc-meta-greet :- s/Int
     "Greets a person with optional formatting"

     ([first-name :- s/Str]
      "hello")

     ([first-name :- s/Str last-name :- s/Str]
      false)))

(def doc-meta-format-name
  '(s/defn ^{:doc {:summary "Formats a person's name"
                   :arities [{:args [:first-name]}
                             {:args [:first-name :last-name]}
                             {:args [:first-name :middle-name :last-name]}]
                   :returns {:type s/Str}}}
     doc-meta-format-name :- s/Bool
     "Formats a person's name in various ways"

     ([first-name :- s/Str]
      42)

     ([first-name :- s/Str last-name :- s/Str]
      [1 2 3])

     ([first-name :- s/Str middle-name :- s/Str last-name :- s/Str]
      {:not "string"})))

(def doc-meta-calculate-total
  '(s/defn ^{:doc {:summary "Calculates total with optional tax and discount"
                   :arities [{:args [:price]}
                             {:args [:price :tax-rate]}
                             {:args [:price :tax-rate :discount]}]
                   :returns {:type s/Num}}}
     doc-meta-calculate-total :- s/Str
     "Calculates total with optional tax and discount"

     ([price :- s/Num]
      "not-number")

     ([price :- s/Num tax-rate :- s/Num]
      {:invalid "result"})

     ([price :- s/Num tax-rate :- s/Num discount :- s/Num]
      [1 2 3])))

;; Docstring and metadata nested
(def doc-meta-create-animal
  '(s/defn ^{:doc {:summary "Creates an animal entity"
                   :entity :animal
                   :fields {:type {:enum [:dog :cat :bird]}
                            :name {:type s/Str}
                            :age {:type s/Int :optional true}
                            :owner {:type :owner :optional true}}}}
     doc-meta-create-animal :- m/Employee
     "Creates an animal with flexible parameters"

     ([animal-type :- (s/enum :dog :cat :bird)
       animal-name :- s/Str]

      {:type "invalid-type"
       :name 123
       :age "not-int"
       :owner "not-map"})

     ([animal-type :- (s/enum :dog :cat :bird)
       animal-name :- s/Str
       age :- s/Int]

      {:type :invalid
       :name false
       :age "not-int"
       :owner 42})

     ([animal-type :- (s/enum :dog :cat :bird)
       animal-name :- s/Str
       age :- s/Int
       owner-name :- s/Str
       owner-phone :- s/Str]

      {:type 123
       :name [1 2 3]
       :age "not-int"
       :owner {:name 456
               :phone false}})))

(def doc-meta-create-pred-user-profile
  '(s/defn ^{:doc {:summary "Creates a validated user profile"
                   :entity :PredUserProfile
                   :arities [{:args [:age :email :created]}
                             {:args [:age :email :scores :created]}
                             {:args [:age :email :scores :active :created]}]
                   :returns {:type m/PredUserProfile
                             :shape {:user {:age s/Int
                                            :email s/Str
                                            :scores [s/Int]}
                                     :meta {:active s/Bool
                                            :created s/Inst}}}}}
     doc-meta-create-pred-user-profile :- m/Product
     "Creates a validated user profile with flexible parameters"

     ([age :- s/Int email :- s/Str created :- s/Inst]

      {:user {:age "not-int"
              :email 123
              :scores "not-vector"}
       :meta {:active "not-bool"
              :created "not-date"}})

     ([age :- s/Int email :- s/Str scores :- [s/Int] created :- s/Inst]

      {:user {:age false
              :email {:not "string"}
              :scores 42}
       :meta {:active [1 2 3]
              :created "invalid-date"}})

     ([age :- s/Int email :- s/Str scores :- [s/Int] active :- s/Bool created :- s/Inst]

      {:user {:age {:not "int"}
              :email [1 2 3]
              :scores false}
       :meta {:active 123
              :created []}})))

;; Destructuring map
(def destruct-map-keys
  '(s/defn destruct-map-keys :- s/Int
     [{:keys [user-name age] :as user} :- s/Any]
     user-name))

(def destruct-map-mixed-with-simple
  '(s/defn destruct-map-mixed-with-simple :- s/Int
     [{:keys [id user-name] :as user} :- s/Any
      prefix :- s/Str]
     user-name))

(def destruct-map-just-as
  '(s/defn destruct-map-just-as :- s/Int
     [{:as user} :- s/Any]
     (:user-name user)))

;; Destructuring vector
(def destruct-vector-sum
  '(s/defn destruct-vector-sum :- s/Str
     [[x y z] :- [s/Int s/Int s/Int]]
     (+ x y z)))

(def destruct-vector-mixed-with-simple
  '(s/defn destruct-vector-mixed-with-simple :- s/Int
     [[x y] :- [s/Int s/Int]
      label :- s/Str]
     (+ x y)))

(def destruct-vector-with-map
  '(s/defn destruct-vector-with-map :- s/Int
     [[x y] :- [s/Int s/Int]
      {:keys [label color]} :- {:label s/Str :color s/Keyword}]
     (+ x y)))

;; Destructuring multi-arity
(def destruct-multi-arity
  '(s/defn destruct-multi-arity :- s/Int
     ([{:keys [user-name] :as user} :- s/Any]
      user-name)
     ([{:keys [user-name age]} :- s/Any greeting :- s/Str]
      user-name)))

(def destruct-multi-arity-three
  '(s/defn destruct-multi-arity-three :- s/Int
     ([x :- s/Int]
      (str "single: " x))
     ([x :- s/Int y :- s/Int]
      (str "double: " x "+" y))
     ([x :- s/Int y :- s/Int z :- s/Int]
      (str "triple: " x "+" y "+" z))))

(def destruct-multi-arity-mixed
  '(s/defn destruct-multi-arity-mixed :- s/Str
     ([{:keys [a b]} :- {:a s/Int :b s/Int}]
      (+ a b))
     ([x :- s/Int y :- s/Int]
      (+ x y))))

;; Destructuring no destructuring
(def destruct-no-destr-simple
  '(s/defn destruct-no-destr-simple :- s/Str
     [x :- s/Int y :- s/Int]
     (+ x y)))

(def destruct-no-destr-three
  '(s/defn destruct-no-destr-three :- s/Int
     [a :- s/Str b :- s/Str c :- s/Str]
     (str a b c)))

(def destruct-no-destr-return
  '(s/defn destruct-no-destr-return :- s/Str
     [x :- s/Int]
     (* x x)))

;; Destructuring rest args
(def destruct-rest-map
  '(s/defn destruct-rest-map :- s/Int
     [name :- s/Str & {:keys [age city] :as opts} :- {s/Keyword s/Any}]
     name))

(def destruct-rest-vector
  '(s/defn destruct-rest-vector :- s/Str
     [x :- s/Int y :- s/Int & [z w] :- [s/Int s/Int]]
     (+ x y (or z 0) (or w 0))))

(def destruct-rest-mixed
  '(s/defn destruct-rest-mixed :- s/Int
     [prefix :- s/Str {:keys [label]} :- {:label s/Str} & {:keys [color size] :as style} :- {s/Keyword s/Any}]
     prefix))

;; Destructuring nested
(def destruct-nested-map
  '(s/defn destruct-nested-map :- s/Int
     [{:keys [name] {:keys [street city]} :address} :- {:name s/Str :address {:street s/Str :city s/Str}}]
     name))

(def destruct-nested-vector
  '(s/defn destruct-nested-vector :- s/Str
     [[x [y z]] :- [s/Int [s/Int s/Int]]]
     (+ x y z)))

(def destruct-nested-mixed
  '(s/defn destruct-nested-mixed :- s/Int
     [{:keys [name] [x y] :coords} :- {:name s/Str :coords [s/Int s/Int]}]
     name))

(def destruct-nested-deep-map
  '(s/defn destruct-nested-deep-map :- s/Int
     [{:keys [a] {:keys [b] {:keys [c]} :inner} :outer}
      :- {:a s/Str :outer {:b s/Str :inner {:c s/Str}}}]
     a))

(def destruct-nested-deep-vector
  '(s/defn destruct-nested-deep-vector :- s/Str
     [[[x y] z] :- [[s/Int s/Int] s/Int]]
     (+ x y z)))

(def destruct-nested-deep-mixed
  '(s/defn destruct-nested-deep-mixed :- s/Int
     [{:keys [user] [{:keys [street city]}] :addresses}
      :- {:user s/Str :addresses [{:street s/Str :city s/Str}]}]
     user))

;; Destructuring :or
(def destruct-or-basic
  '(s/defn destruct-or-basic :- s/Int
     [{:keys [name greeting] :or {greeting "Hello"}} :- {:name s/Str :greeting s/Str}]
     name))

(def destruct-or-nested
  '(s/defn destruct-or-nested :- s/Int
     [{:keys [name] {:keys [street city zip] :or {zip "00000"}} :address}
      :- {:name s/Str :address {:street s/Str :city s/Str :zip s/Str}}]
     name))

(def destruct-or-rest
  '(s/defn destruct-or-rest :- s/Int
     [name :- s/Str & {:keys [greeting prefix] :or {greeting "Hello" prefix "Mr."}} :- {:greeting s/Str :prefix s/Str}]
     name))

;; Destructuring :syms
(def destruct-syms
  '(s/defn destruct-syms :- s/Int
     [{user-name 'name user-age 'age} :- {'name s/Str 'age s/Int}]
     user-name))

(def destruct-syms-or
  '(s/defn destruct-syms-or :- s/Int
     [{user-name 'name user-role 'role :or {user-role "viewer"}} :- {'name s/Str 'role s/Str}]
     user-name))

(def destruct-syms-mixed
  '(s/defn destruct-syms-mixed :- s/Int
     [{user-name 'name user-age 'age} :- {'name s/Str 'age s/Int}
      prefix :- s/Str]
     prefix))

(def create-pred-user-profile
  '(s/defn create-pred-user-profile :- m/PredUserProfile
     [value :- m/PredUserProfile]
     "invalid"))

(def create-pred-game-character
  '(s/defn create-pred-game-character :- m/PredGameCharacter
     [value :- m/PredGameCharacter]
     "invalid"))

(def create-pred-api-endpoint
  '(s/defn create-pred-api-endpoint :- m/PredApiEndpoint
     [value :- m/PredApiEndpoint]
     "invalid"))

(def create-pred-order-item
  '(s/defn create-pred-order-item :- m/PredOrderItem
     [value :- m/PredOrderItem]
     "invalid"))

(def create-pred-complex-order
  '(s/defn create-pred-complex-order :- m/PredComplexOrder
     [value :- m/PredComplexOrder]
     "invalid"))

(def create-opt-user
  '(s/defn create-opt-user :- m/OptUser
     [value :- m/OptUser]
     "invalid"))

(def create-opt-product
  '(s/defn create-opt-product :- m/OptProduct
     [value :- m/OptProduct]
     "invalid"))

(def create-opt-user-profile
  '(s/defn create-opt-user-profile :- m/OptUserProfile
     [value :- m/OptUserProfile]
     "invalid"))

(def create-opt-api-endpoint
  '(s/defn create-opt-api-endpoint :- m/OptApiEndpoint
     [value :- m/OptApiEndpoint]
     "invalid"))

(def create-opt-game-character
  '(s/defn create-opt-game-character :- m/OptGameCharacter
     [value :- m/OptGameCharacter]
     "invalid"))

(def create-opt-order-item
  '(s/defn create-opt-order-item :- m/OptOrderItem
     [value :- m/OptOrderItem]
     "invalid"))

(def create-opt-user-settings
  '(s/defn create-opt-user-settings :- m/OptUserSettings
     [value :- m/OptUserSettings]
     "invalid"))

(def create-opt-api-route
  '(s/defn create-opt-api-route :- m/OptApiRoute
     [value :- m/OptApiRoute]
     "invalid"))

(def create-opt-game-character-settings
  '(s/defn create-opt-game-character-settings :- m/OptGameCharacterSettings
     [value :- m/OptGameCharacterSettings]
     "invalid"))

(def create-opt-order-entry
  '(s/defn create-opt-order-entry :- m/OptOrderEntry
     [value :- m/OptOrderEntry]
     "invalid"))

(def create-literal-symbol
  '(s/defn create-literal-symbol :- m/LitSymbol
     [value :- m/LitSymbol]
     :not-symbol))

(def create-literal-uuid
  '(s/defn create-literal-uuid :- m/LitUuid
     [value :- m/LitUuid]
     "not-uuid"))

(def create-literal-instant
  '(s/defn create-literal-instant :- m/LitInst
     [value :- m/LitInst]
     "not-inst"))

(def create-literal-date
  '(s/defn create-literal-date :- m/LitInstDate
     [value :- m/LitInstDate]
     "not-date"))

(def create-literal-date-time
  '(s/defn create-literal-date-time :- m/LitInstDateTime
     [value :- m/LitInstDateTime]
     "not-date-time"))

(def create-literal-nil
  '(s/defn create-literal-nil :- m/LitNil
     [value :- m/LitNil]
     "not-nil"))

(def create-literal-set
  '(s/defn create-literal-set :- m/LitSet
     [value :- m/LitSet]
     :not-set))

(def create-literal-empty-vector
  '(s/defn create-literal-empty-vector :- m/LitEmptyVector
     [value :- m/LitEmptyVector]
     "not-empty-vector"))

(def create-literal-empty-set
  '(s/defn create-literal-empty-set :- m/LitEmptySet
     [value :- m/LitEmptySet]
     "not-empty-set"))

(def create-literal-empty-map
  '(s/defn create-literal-empty-map :- m/LitEmptyMap
     [value :- m/LitEmptyMap]
     "not-empty-map"))

(def create-literal-mixed-nested
  '(s/defn create-literal-mixed-nested :- m/LitMixedNested
     [value :- m/LitMixedNested]
     "not-map"))

(def create-database-connection
  '(s/defn create-database-connection :- m/DefDatabaseConnection
     [value :- m/DefDatabaseConnection]
     "not-map"))

(def create-game-settings
  '(s/defn create-game-settings :- m/DefGameSettings
     [value :- m/DefGameSettings]
     "not-map"))

(def create-payment-method
  '(s/defn create-payment-method :- m/DefPaymentMethod
     [value :- m/DefPaymentMethod]
     "not-map"))

(def create-long-string
  '(s/defn create-long-string :- m/ConstLongString
     [value :- m/ConstLongString]
     "short"))

(def create-constrained-maybe-string
  '(s/defn create-constrained-maybe-string :- m/ConstMaybeString
     [value :- m/ConstMaybeString]
     42))

(def create-person-age
  '(s/defn create-person-age :- m/PersonAge
     [value :- m/PersonAge]
     :invalid))

(def create-order-item
  '(s/defn create-order-item :- m/OrderItem
     [value :- m/OrderItem]
     "not-tuple"))

(def create-project
  '(s/defn create-project :- m/Project
     [value :- m/Project]
     "not-map"))

(def create-grade
  '(s/defn create-grade :- m/Grade
     [value :- m/Grade]
     :invalid))

(def create-api-config-complex
  '(s/defn create-api-config-complex :- m/APIConfig
     [value :- m/APIConfig]
     "not-map"))
