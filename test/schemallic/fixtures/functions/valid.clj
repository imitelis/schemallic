(ns schemallic.fixtures.functions.valid
  (:require
   [schemallic.core :as s]
   [schemallic.fixtures.models.schema :as m]))

;; Primitive types
(s/defn bool-to-string :- s/Str
  [b :- s/Bool]
  (str b))

(s/defn bool-to-number :- s/Num
  [b :- s/Bool]
  (if b 1 0))

(s/defn string-to-number :- s/Num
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
  [id :- s/Int name :- s/Str age :- s/Int]
  {:id id :name name :age age})

(s/defn generate-pred-user-scores :- m/PredUserScores
  [user-id :- s/Int scores :- [s/Int]]
  {:user-id user-id :scores scores})

(s/defn generate-pred-coordinate :- m/PredCoordinate
  [x :- s/Num y :- s/Num]
  {:x x :y y})

(s/defn generate-pred-vector-bounded-ints :- m/PredVectorOfBoundedInts
  [ints :- [s/Int]]
  [ints])

(s/defn generate-pred-product :- m/PredProduct
  [name :- s/Str price :- s/Num]
  {:name name :price price})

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

;; Basic cond-pre
(s/defn create-cond-pre-int-or-c :- m/CondPreIntOrC
  [choice :- s/Keyword]
  (if (= choice :int) 42 {:type :c :data "valid"}))

(s/defn create-cond-pre-a-map-or-c-map :- m/CondPreAMapOrCMap
  [choice :- s/Keyword]
  (if (= choice :a) {:type :a :value "valid"} {:type :c :data "valid"}))

;; Nested cond-pre
(s/defn create-cond-pre-idk :- m/CondPreIdK
  [id :- s/Int type :- s/Keyword]
  {:id id :type type})

(s/defn create-cond-pre-username :- m/CondPreUsername
  [username :- s/Str type :- s/Keyword]
  {:username username :type type})

(s/defn create-cond-pre-pet :- m/CondPrePet
  [type :- s/Keyword legs :- s/Int]
  {:type type :legs legs})

(s/defn create-cond-pre-mixed :- m/CondPreMixed
  [category :- s/Keyword value :- s/Int]
  {:category category :value value})

(s/defn create-cond-pre-profile :- m/CondPreProfile
  [role :- s/Keyword admin-level :- s/Int]
  {:role role :admin-level admin-level})

;; Complex cond-pre
(s/defn create-cond-pre-user-settings :- m/CondPreUserSettings
  [theme :- s/Keyword notifications :- s/Keyword]
  {:theme theme :notifications notifications})

(s/defn create-cond-pre-game-stats :- m/CondPreGameStats
  [level :- s/Int xp :- s/Int]
  {:level level :xp xp})

(s/defn create-cond-pre-api-route :- m/CondPreApiRoute
  [method :- s/Keyword body :- {s/Any s/Any}]
  {:method method :body body})

(s/defn create-cond-pre-order-entry :- m/CondPreOrderEntry
  [status :- s/Keyword shipped-date :- s/Str]
  {:status status :shipped-date shipped-date})

(s/defn create-cond-pre-transaction-record :- m/CondPreTransactionRecord
  [type :- s/Keyword amount :- s/Num original-transaction :- s/Any]
  {:type type :amount amount :original-transaction original-transaction})

;; Literal schemas
(s/defn create-literal-string :- m/LitString
  [input :- s/Any]
  (str input))

(s/defn create-literal-number :- m/LitNumber
  [input :- s/Any]
  (num input))

(s/defn create-literal-boolean :- m/LitBoolean
  [input :- s/Any]
  (= input input))

(s/defn create-literal-keyword :- m/LitKeyword
  [input :- s/Keyword]
  (keyword (name input)))

(s/defn create-literal-vector :- m/LitVector
  [input :- s/Any]
  [input])

(s/defn create-literal-map :- m/LitMap
  [input :- s/Any]
  {:key input :num 42})

;; Mixed literals
(s/defn create-literal-mixed-map :- m/LitMixedMap
  [str-input :- s/Str num-input :- s/Num bool-input :- s/Bool]
  {:string str-input :number num-input :boolean bool-input})

(s/defn create-literal-mixed-vector :- m/LitMixedVector
  [items :- [s/Any]]
  ["exact" (count items) true])

(s/defn create-literal-mixed-set :- m/LitMixedSet
  [base-key :- s/Keyword base-num :- s/Int base-str :- s/Str]
  #{base-key base-num base-str})

(s/defn create-literal-mixed-tuple :- m/LitMixedTuple
  [prefix :- s/Str multiplier :- s/Int]
  [prefix multiplier])

;; Nested literals
(s/defn create-literal-config :- m/LitConfig
  [env :- s/Str debug :- s/Bool]
  {:host env :port (if debug 8080 3000) :ssl debug})

(s/defn create-literal-db-connection :- m/LitDbConnection
  [database :- s/Str user :- s/Str]
  {:driver "postgresql" :url (str "jdbc:postgresql://localhost/" database "?user=" user)})

(s/defn create-literal-json-like :- m/LitJsonLike
  [prefix :- s/Str nums :- [s/Int]]
  {:exact prefix :data nums})

;; Definite basic
(s/defn create-user-role :- m/DefUserRole
  [user-type :- s/Keyword level :- s/Int]
  {:role user-type :permissions (if (> level 5) ["read" "write" "admin"] ["read"])})

(s/defn create-api-config :- m/DefApiConfig
  [base :- s/Str timeout-sec :- s/Int]
  {:base-url base :timeout timeout-sec})

;; Definite nested
(s/defn create-docker-config :- m/DefDockerConfig
  [image-name :- s/Str port-mapping :- s/Str volume-path :- s/Str]
  {:image image-name :ports [port-mapping] :volumes [volume-path]})

(s/defn create-cloud-function :- m/DefCloudFunction
  [runtime :- s/Str memory :- s/Str timeout :- s/Str]
  {:runtime runtime :memory memory :timeout timeout})

(s/defn create-kubernetes-deployment :- m/DefKubernetesDeployment
  [app-name :- s/Str version :- s/Str kind :- s/Str]
  {:apiVersion version :kind kind :metadata {:name app-name}})

;; Function predicates
(s/defn create-custom-function-predicate :- m/FnCustom
  [input :- s/Str]
  (str input)
  "passes custom function")

(s/defn create-function-number :- m/FnNumber
  [num :- s/Int]
  (str num)
  42)

(s/defn create-function-collection :- m/FnCollection
  [items :- [s/Int]]
  (count items)
  [1 2 3])

;; Basic constrained
(s/defn create-constrained-user :- (s/constrained
                                    {:id s/Int :name s/Str :email s/Str}
                                    #(pos? (:id %)))
  [id :- s/Int name :- s/Str email :- s/Str]
  {:id id :name name :email email})

(s/defn create-constrained-product-positive-price :- (s/constrained
                                                      {:name s/Str :price s/Num}
                                                      #(> (:price %) 0))
  [name :- s/Str price :- s/Num]
  {:name name :price price})

;; Nested constrained
(s/defn create-constrained-vector-positive-ints :- m/ConstVectorOfPosInts
  [ints :- [s/Int]]
  (count ints)
  [1 2 3 4])

(s/defn create-constrained-strict-increasing :- m/ConstStrictIncreasingVector
  [nums :- [s/Int]]
  (count nums)
  [1 2 3 4])

(s/defn create-constrained-coordinate :- m/ConstCoordinate
  [x :- s/Num y :- s/Num]
  {:x x :y y})

(s/defn create-constrained-user-min-age :- m/ConstUserWithMinAge
  [name :- s/Str age :- s/Int]
  {:name name :age age})

(s/defn create-constrained-coordinate-container :- m/ConstCoordinateContainer
  [coords :- [{:x s/Num :y s/Num}]]
  {:coordinates coords})

(s/defn create-constrained-user-scores :- m/ConstUserScores
  [user-id :- s/Int scores :- [s/Int]]
  {:user-id user-id :scores scores})

(s/defn create-constrained-user-nickname :- m/ConstUserNickname
  [name :- s/Str nickname :- s/Str]
  {:name name :nickname nickname})

(s/defn create-constrained-vector-bounded-ints :- m/ConstVectorOfBoundedInts
  [ints :- [s/Int]]
  (count ints)
  [10 50 75 90])

(s/defn create-constrained-optional-profile :- m/ConstOptionalProfile
  [name :- s/Str bio :- s/Str]
  {:name name :profile {:bio bio}})

(s/defn create-constrained-profile-tuples :- m/ConstProfileWithTuples
  [name :- s/Str contacts :- [[s/Str s/Str]]]
  {:name name :contacts contacts})

;; Basic schemas
(s/defn create-regex-pattern-match :- #"[a-z]+@[a-z]+\.[a-z]+"
  [domain :- s/Str]
  (str "user@" domain ".com"))

(s/defn create-version-exact-value :- (s/eq "1.0.0")
  [input :- s/Any]
  (str input)
  "1.0.0")

(s/defn create-api-version-number :- (s/eq 42)
  [input :- s/Any]
  (str input)
  42)

(s/defn create-feature-flag-boolean :- (s/eq true)
  [input :- s/Any]
  (str input)
  true)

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

(s/defn create-maybe-string :- (s/maybe s/Str)
  [input :- s/Str]
  (str input)
  "valid string")

(s/defn create-maybe-user-map :- (s/maybe {:id s/Int :name s/Str})
  [id :- s/Int name :- s/Str]
  {:id id :name name})

(s/defn create-conditional-user-type :- (s/conditional
                                         #(= (:type %) :admin) {:type (s/eq :admin) :permissions [s/Str]}
                                         #(= (:type %) :user) {:type (s/eq :user) :name s/Str})
  [user-type :- s/Keyword name :- s/Str permissions :- [s/Str]]
  (if (= user-type :admin)
    {:type :admin :permissions permissions}
    {:type :user :name name}))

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
  [keys :- [s/Str] values :- [s/Int]]
  (zipmap keys values))

;; Custom primitives
(s/defn create-primitive-string :- m/PrimStr
  [input :- s/Str]
  (str input))

(s/defn create-primitive-int :- m/PrimInt
  [input :- s/Int]
  (int input))

(s/defn create-primitive-bool :- m/PrimBool
  [input :- s/Bool]
  (= input input))

;; Nested schemas
(s/defn create-product :- m/Product
  [id :- s/Int name :- s/Str price :- s/Num]
  {:id id :name name :price price})

(s/defn create-employee :- m/Employee
  [id :- s/Int name :- s/Str department :- s/Str]
  {:id id :name name :department department})

(s/defn create-order :- m/Order
  [id :- s/Int items :- [s/Str] total :- s/Num]
  {:id id :items items :total total})

(s/defn create-animal :- m/Animal
  [id :- s/Int species :- s/Str breed :- s/Str]
  {:id id :species species :breed breed})

(s/defn create-student :- m/Student
  [id :- s/Int name :- s/Str grade :- s/Str course :- s/Str]
  {:id id :name name :grade grade :course course})

(s/defn create-course :- m/Course
  [id :- s/Int name :- s/Str credits :- s/Int]
  {:id id :name name :credits credits})

;; Function complex
(s/defn create-config-validator :- m/ConfigValidator
  [rules :- [s/Str] strict-mode :- s/Bool]
  {:rules rules :strict-mode strict-mode})

(s/defn create-user-profile :- m/UserProfile
  [id :- s/Int name :- s/Str email :- s/Str preferences :- {s/Any s/Any}]
  {:id id :name name :email email :preferences preferences})

(s/defn create-api-endpoint :- m/APIEndpoint
  [path :- s/Str method :- s/Str auth-required :- s/Bool]
  {:path path :method method :auth-required auth-required})

(s/defn create-game-entity :- m/GameEntity
  [id :- s/Int position :- [s/Num] health :- s/Int]
  {:id id :position position :health health})

(s/defn create-workflow-step :- m/WorkflowStep
  [name :- s/Str status :- s/Str next-step :- s/Str]
  {:name name :status status :next-step next-step})

;; Medium complex
(s/defn create-company :- m/Company
  [name :- s/Str employees :- s/Int founded :- s/Int]
  {:name name :employees employees :founded founded})

(s/defn create-post :- m/Post
  [title :- s/Str content :- s/Str author :- s/Str]
  {:title title :content content :author author})

(s/defn create-leaderboard :- m/Leaderboard
  [rankings :- [{:player s/Str :score s/Int}] season :- s/Str]
  {:rankings rankings :season season})

;; Ultra complex
(s/defn create-game-character :- m/GameCharacter
  [name :- s/Str level :- s/Int skills :- [s/Str]]
  {:name name :level level :skills skills})

(s/defn create-experiment :- m/Experiment
  [name :- s/Str hypothesis :- s/Str results :- [s/Int]]
  {:name name :hypothesis hypothesis :results results})

(s/defn create-iot-device :- m/IoTDevice
  [device-id :- s/Str temperature :- s/Num humidity :- s/Int]
  {:device-id device-id :temperature temperature :humidity humidity})

;; Parameter types
(s/defn int-param-to-string :- s/Str
  [x :- s/Int]
  (str x))

(s/defn string-param-to-bool :- s/Bool
  [name :- s/Str]
  (not (empty? name)))

(s/defn bool-param-to-int :- s/Int
  [active :- s/Bool]
  (if active 1 0))

(s/defn multi-param-create-product :- m/Product
  [user :- m/Employee order :- m/Order]
  {:id (:id order)
   :name (str "Product by " (:name user))
   :price (:total order)})

(s/defn complex-param-create-game-entity :- m/GameEntity
  [character :- m/GameCharacter device :- m/IoTDevice]
  {:id (hash (:name character))
   :position [(:temperature device) (:humidity device)]
   :health (:level character)})

;; Collection types
(s/defn create-map-value :- m/MapVal
  [users :- [{:id s/Int :name s/Str}]]
  {"users" users})

(s/defn create-vector-value :- m/VectorVal
  [numbers :- s/Int]
  [numbers])

(s/defn create-set-value :- m/SetVal
  [items :- {:id s/Int :name s/Str}]
  #{items})
