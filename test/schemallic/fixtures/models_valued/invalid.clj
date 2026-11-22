(ns schemallic.fixtures.models-valued.invalid
  (:require
   [schemallic.core :as s]
   [schemallic.fixtures.models.schema :as c]))

(comment s/defn s/Bool c/ClosedUser c/OpenProject)

;; Basic primitives
(def bas-str '(s/def bas-str :- s/Str 123))
(def bas-int '(s/def bas-int :- 123 s/Int))
(def prim-str '(s/def prim-str :- "123" s/Str))
(def prim-int '(s/def prim-int :- s/Int "not-a-number"))
(def prim-num '(s/def prim-num :- s/Num "not-a-number"))
(def prim-bool '(s/def prim-bool :- s/Bool "not-a-boolean"))

;; Primitives docstring
(def doc-str '(s/def doc-str "a string value" :- s/Str 123))
(def doc-int '(s/def doc-int "an integer value" :- s/Int "not-a-number"))

;; Primitives metadata
(def meta-str '(s/def ^{:doc {:type :string}} meta-str :- s/Str 123))
(def meta-int '(s/def ^{:doc {:type :int}} meta-int :- s/Int "not-a-number"))

;; Primitives doc+meta
(def doc-meta-str '(s/def ^{:doc {:type :string}} doc-meta-str "doc-meta hello" :- s/Str 123))
(def doc-meta-int '(s/def ^{:doc {:type :int}} doc-meta-int "doc-meta int" :- s/Int "not-a-number"))

;; Referenced schemas
(def pred-user-profile
  '(s/def pred-user-profile :- c/PredUserProfile
     {:type :user
      :role "admin"
      :name "bob"
      :active true
      :permissions ["read" "write" "delete"]}))

(def employee
  '(s/def employee :- m/Employee
     {:id "not-a-uuid"
      :personal {:name "John"
                 :email "email"
                 :address {:street "123 Main"
                           :city "Springfield"
                           :zipcode "1234"}}
      :role :role
      :skills #{:clojure}
      :salary -1000}))

(def student
  '(s/def student :- c/Student
     {:id "123"
      :info {:name 456
             :email "not-an-email"
             :year 5}
      :courses {"Math101" {:code "M101" :title "Calculus I"}
                "CS102" "Intro"}
      :grades {"Math101" {:score 95, :letter "A"}
               "CS102" 102}
      :gpa "3.5"}))

;; Referenced docstring
(def doc-pred-user-profile
  '(s/def doc-pred-user-profile
     "A validated user profile (invalid)"
     :- c/PredUserProfile
     {:user {:age "not-an-int"
             :email 123
             :scores ["high" "low"]}
      :meta {:active "yes"
             :created "not-a-date"}}))

(def doc-student
  '(s/def doc-student
     "Student docstring invalid"
     :- c/Student
     {:id "not-an-int"
      :info {:name 123 :email "bad-email" :year "sophomore"}
      :courses {"MATH" "not-a-map"}
      :grades {"MATH" :A}
      :gpa "high"}))

(def doc-employee
  '(s/def doc-employee
     "Employee data (invalid)"
     :- c/Employee
     {:id "invalid-uuid"
      :personal {:name 456
                 :email nil
                 :address {:street 123 :city true :zipcode false}}
      :role :wrong-role
      :skills [:clojure "java"]
      :salary "not-a-number"}))

;; Referenced metadata
(def meta-student
  '(s/def ^{:doc {:description "Student record invalid"}} meta-student
     :- c/Student
     {:id "not-an-int"
      :info {:name 789 :email 42 :year "second"}
      :courses {"CS101" {:code 101 :title 123 :credits "three" :instructor 56}}
      :grades {"CS101" "A+"}
      :gpa "high"}))

(def meta-pred-user-profile
  '(s/def ^{:doc {:description "PredUserProfile invalid"}} meta-pred-user-profile
     :- c/PredUserProfile
     {:user {:age nil :email false :scores "not-vector"}
      :meta {:active 1 :created [2024 01 01]}}))

(def meta-employee
  '(s/def ^{:doc {:description "Employee metadata invalid"}} meta-employee
     :- c/Employee
     {:id 12345
      :personal {:name "John" :email "bad" :address "not-a-map"}
      :role :unknown
      :skills ["clojure" 123]
      :salary "lots"}))

;; Referenced doc+meta
(def doc-meta-pred-user-profile
  '(s/def ^{:doc {:description "PredUserProfile doc+meta invalid"}} doc-meta-pred-user-profile
     "PredUserProfile doc+meta invalid"
     :- c/PredUserProfile
     {:user {:age "old" :email 123 :scores [1 "two" 3]}
      :meta {:active "no" :created "yesterday"}}))

(def doc-meta-student
  '(s/def ^{:doc {:description "Doc+meta student invalid"}} doc-meta-student
     "Student with doc+meta (invalid)"
     :- c/Student
     {:id "id-string"
      :info {:name 1234 :email nil :year "first"}
      :courses {"CS101" "Intro"}
      :grades {"CS101" :A}
      :gpa nil}))

(def doc-meta-employee
  '(s/def ^{:doc {:description "Employee doc+meta invalid"}} doc-meta-employee
     "Employee doc+meta invalid"
     :- c/Employee
     {:id "bad-uuid"
      :personal {:name nil :email "bad" :address {:street 123 :city 456 :zipcode 789}}
      :role :invalid
      :skills #{:clojure 123}
      :salary -50}))

;; Closed schemas
(def closed-user
  '(s/def closed-user :- c/ClosedUser
     {:name "Alice"
      :age "30"
      :extra true}))

(def closed-company
  '(s/def closed-company :- c/ClosedCompany
     {:name "TechCorp"
      :employees [{:id 1 :name "Alice"}
                  {:id 2 :name "Bob" :role :designer :extra :x}]
      :headquarters {:city "San Francisco"}}))

(def closed-config
  '(s/def closed-config :- c/ClosedConfig
     {:database {:host "localhost"}
      :api {:version 1.2 :timeout "30"}
      :features [:auth :logging]}))

;; Closed docstring
(def doc-closed-user
  '(s/def doc-closed-user
     "Closed user invalid"
     :- c/ClosedUser
     {:name 123 :age "forty" :extra-field true}))

(def doc-closed-company
  '(s/def doc-closed-company
     "Closed company invalid"
     :- c/ClosedCompany
     {:name 456
      :employees [{:id "one" :name 123}
                  {:id 2 :name "Bob" :role :designer :extra true}]
      :headquarters {:city 101}}))

(def doc-closed-config
  '(s/def doc-closed-config
     "Closed config invalid"
     :- c/ClosedConfig
     {:database {:host 123 :port "5432"}
      :api {:version 123 :timeout "thirty"}
      :features [:auth "logging"]}))

;; Closed metadata
(def meta-closed-user
  '(s/def ^{:doc {:description "Closed user metadata invalid"}} meta-closed-user
     :- c/ClosedUser
     {:name 123 :age "thirty"}))

(def meta-closed-company
  '(s/def ^{:doc {:description "Closed company metadata invalid"}} meta-closed-company
     :- c/ClosedCompany
     {:name 456
      :employees [{:id "one" :name "Alice" :role :engineer}]
      :headquarters {:city 123 :country false}}))

(def meta-closed-config
  '(s/def ^{:doc {:description "Closed config invalid"}} meta-closed-config
     :- c/ClosedConfig
     {:database {:host 123 :port "5432"}
      :api {:version 2 :timeout "thirty"}
      :features [:auth "logging"]}))

;; Closed doc+meta
(def doc-meta-closed-user
  '(s/def ^{:doc {:description "Doc+meta closed user invalid"}} doc-meta-closed-user
     "Closed user invalid with doc+meta"
     :- c/ClosedUser
     {:name 999 :age "fifty"}))

(def doc-meta-closed-company
  '(s/def ^{:doc {:description "Closed company doc+meta invalid"}} doc-meta-closed-company
     "Closed company doc+meta invalid"
     :- c/ClosedCompany
     {:name 789
      :employees [{:id "x" :name 123 :role "engineer"}]
      :headquarters "Nowhere"}))

(def doc-meta-closed-config
  '(s/def ^{:doc {:description "Closed config doc+meta invalid"}} doc-meta-closed-config
     "Closed config doc+meta invalid"
     :- c/ClosedConfig
     {:database "not-a-map"
      :api {:version "v1" :timeout "slow"}
      :features [:auth :logging :extra]}))

;; Open schemas
(def open-user
  '(s/def open-user :- c/OpenUser
     {:name "Jane Doe"
      :email 123
      :age "28"
      :preferences [:dark]}))

(def open-project
  '(s/def open-project :- c/OpenProject
     {:id "101"
      :name "Mobile App"
      :team {:lead "Sarah" :members "John"}
      :budget "50000"
      :deadline 20240601
      :tags [:mobile :priority]}))

(def open-order
  '(s/def open-order :- c/OpenOrder
     {:order_id 12345
      :customer {:name "John Customer"}
      :items [{:product "Widget"}
              {:price 29.99}]
      :shipping_address "123 Main St"
      :payment_method :credit_card}))

;; Open docstring
(def doc-open-user
  '(s/def doc-open-user
     "Open user invalid"
     :- c/OpenUser
     {:name 123 :email 456 :age "twenty-eight" :preferences [:dark "light"]}))

(def doc-open-project
  '(s/def doc-open-project
     "Open project invalid"
     :- c/OpenProject
     {:id "proj-101"
      :name 404
      :team {:lead 123 :members "John"}
      :budget "50000"
      :deadline 20240601
      :tags [:mobile "priority"]}))

(def doc-open-order
  '(s/def doc-open-order
     "Open order docstring invalid"
     :- c/OpenOrder
     {:order_id 123
      :customer "not-a-map"
      :items [{:product 123 :price "free"}]
      :shipping_address 456
      :payment_method :cash}))

;; Open metadata
(def meta-open-user
  '(s/def ^{:doc {:description "Open user metadata invalid"}} meta-open-user
     :- c/OpenUser
     {:name 123 :email false :age "old"
      :preferences [:dark 123]}))

(def meta-open-project
  '(s/def ^{:doc {:description "Open project metadata invalid"}} meta-open-project
     :- c/OpenProject
     {:id "not-an-int"
      :name 123
      :team {:lead 456 :members "not-a-vector"}
      :budget "free"
      :deadline 20260101
      :tags [:web 123]}))

(def meta-open-order
  '(s/def ^{:doc {:description "Open order invalid"}} meta-open-order
     :- c/OpenOrder
     {:order_id 12345
      :customer {:name true :email 456}
      :items [{:product 789} {:price "19.99"}]
      :shipping_address 123
      :payment_method :credit_card}))

;; Open doc+meta
(def doc-meta-open-user
  '(s/def ^{:doc {:description "Open user doc+meta invalid"}} doc-meta-open-user
     "Open user doc+meta invalid"
     :- c/OpenUser
     {:name nil :email 123 :age "old"
      :location 456 :preferences {:theme 789}}))

(def doc-meta-open-project
  '(s/def ^{:doc {:description "Doc+meta open project invalid"}} doc-meta-open-project
     "Open project invalid with doc+meta"
     :- c/OpenProject
     {:id "proj-103"
      :name 404
      :team {:lead nil :members 123}
      :budget "one hundred"
      :deadline "2024-09-01"
      :tags ["api" :priority]
      :extra-metadata {:created-by 42}}))

(def doc-meta-open-order
  '(s/def ^{:doc {:description "Open order doc+meta invalid"}} doc-meta-open-order
     "Open order doc+meta invalid"
     :- c/OpenOrder
     {:order_id "ORD-INVALID"
      :customer {:name 123}
      :items [{:product "Widget"} {:price "free"}]
      :shipping_address "not-a-map"
      :payment_method false}))
