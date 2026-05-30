(ns schemallic.fixtures.models-valued.valid
  (:require
   [schemallic.core :as s]
   [schemallic.fixtures.helpers.models-valued :refer [mk-def mk-def-doc
                                                      mk-def-doc-meta mk-def-meta]]
   [schemallic.fixtures.models.schema :as m]))

;; Basic primitives
(def bas-str (mk-def 'bas-str s/Str "hello world"))
(def bas-int (mk-def 'bas-int s/Int 42))
(def prim-str (mk-def 'prim-str m/PrimStr "hello world"))
(def prim-int (mk-def 'prim-int m/PrimInt 42))
(def prim-num (mk-def 'prim-num m/PrimNum 3.14))
(def prim-bool (mk-def 'prim-bool m/PrimBool true))

;; Primitives docstring
(def doc-str (mk-def-doc 'doc-str "a string value" s/Str "hello"))
(def doc-int (mk-def-doc 'doc-int "an integer value" s/Int 123))

;; Primitives metadata
(def meta-str (mk-def-meta 'meta-str {:doc {:type :string}} s/Str "meta hello"))
(def meta-int (mk-def-meta 'meta-int {:doc {:type :int}} s/Int 456))

;; Primitives doc+meta
(def doc-meta-str (mk-def-doc-meta 'doc-meta-str {:doc {:type :string}} "doc-meta hello" s/Str "hello doc"))
(def doc-meta-int (mk-def-doc-meta 'doc-meta-int {:doc {:type :int}} "doc-meta int" s/Int 789))

;; Referenced schemas
(def pred-user-profile
  (mk-def 'pred-user-profile
          m/PredUserProfile
          {:user {:age 25
                  :email "user@example.com"
                  :scores [0 55 100]}
           :meta {:active true
                  :created #inst "2024-01-15T10:30:00.000-00:00"}}))

(def employee
  (mk-def 'employee
          m/Employee
          {:id #uuid "550e8400-e29b-41d4-a716-446655440000"
           :personal {:name "Alice Smith"
                      :email "alice@company.com"
                      :address {:street "123 Main St"
                                :city "Springfield"
                                :zipcode "12345"}}
           :role :developer
           :skills #{:clojure :java :git}
           :salary 8500.0}))

(def student
  (mk-def 'student
          m/Student
          {:id 123
           :info {:name "Alice Johnson"
                  :email "alice@example.com"
                  :year 2}
           :courses {"Math101" {:code "M101" :title "Calculus I" :credits 4 :instructor "Dr. Smith"}
                     "CS102"   {:code "CS102" :title "Intro to Programming" :credits 3 :instructor nil}}
           :grades {"Math101" 95.0
                    "CS102" "B"}
           :gpa 3.75}))

;; Referenced docstring
(def doc-pred-user-profile
  (mk-def-doc 'doc-pred-user-profile
              "A validated user profile"
              m/PredUserProfile
              {:user {:age 42
                      :email "docuser@example.com"
                      :scores [10 50 90]}
               :meta {:active false
                      :created #inst "2025-02-01T12:00:00.000-00:00"}}))

(def doc-employee
  (mk-def-doc 'doc-employee
              "Employee data"
              m/Employee
              {:id #uuid "123e4567-e89b-12d3-a456-426614174000"
               :personal {:name "Bob Jones"
                          :email "bob@company.com"
                          :address {:street "456 Elm St"
                                    :city "Metropolis"
                                    :zipcode "67890"}}
               :role :manager
               :skills #{:clojure :python}
               :salary 9500.0}))

;; Referenced metadata
(def meta-student
  (mk-def-meta 'meta-student
               {:doc {:description "Student record with courses and grades"}}
               m/Student
               {:id 456
                :info {:name "Carol White"
                       :email "carol@example.com"
                       :year 3}
                :courses {"Eng101" {:code "ENG101" :title "English Lit" :credits 3 :instructor "Prof. Baker"}}
                :grades {"Eng101" 88.5}
                :gpa 3.9}))

(def meta-pred-user-profile
  (mk-def-meta 'meta-pred-user-profile
               {:doc {:description "Validated user profile metadata"}}
               m/PredUserProfile
               {:user {:age 33
                       :email "metauser@example.com"
                       :scores [70 80]}
                :meta {:active true
                       :created #inst "2025-03-10T15:00:00.000-00:00"}}))

;; Referenced doc+meta
(def doc-meta-student
  (mk-def-doc-meta 'doc-meta-student
                   {:doc {:description "Doc+meta student"}}
                   "Student with docstring and metadata"
                   m/Student
                   {:id 789
                    :info {:name "Daniel Green"
                           :email "daniel@example.com"
                           :year 1}
                    :courses {"CS101" {:code "CS101" :title "Intro CS" :credits 4 :instructor "Prof. Lee"}}
                    :grades {"CS101" 92.0}
                    :gpa 3.8}))

;; Closed schemas
(def closed-user
  (mk-def 'closed-user
          m/ClosedUser
          {:name "Alice" :age 30}))

(def closed-company
  (mk-def 'closed-company
          m/ClosedCompany
          {:name "TechCorp"
           :employees [{:id 1 :name "Alice" :role :engineer}
                       {:id 2 :name "Bob" :role :designer}]
           :headquarters {:city "San Francisco" :country "USA"}}))

(def closed-config
  (mk-def 'closed-config
          m/ClosedConfig
          {:database {:host "localhost" :port 5432}
           :api {:version "v1.2" :timeout 30}
           :features #{:auth :logging :metrics}}))

;; Closed docstring
(def doc-closed-user
  (mk-def-doc 'doc-closed-user
              "A closed user record"
              m/ClosedUser
              {:name "Eve" :age 40}))

(def doc-closed-company
  (mk-def-doc 'doc-closed-company
              "Closed company structure"
              m/ClosedCompany
              {:name "InnoTech"
               :employees [{:id 1 :name "Alice" :role :engineer}
                           {:id 2 :name "Bob" :role :designer}]
               :headquarters {:city "New York" :country "USA"}}))

;; Closed metadata
(def meta-closed-config
  (mk-def-meta 'meta-closed-config
               {:doc {:description "Closed configuration with DB, API, features"}}
               m/ClosedConfig
               {:database {:host "127.0.0.1" :port 3306}
                :api {:version "v2.0" :timeout 60}
                :features #{:auth :metrics :monitoring}}))

;; Closed doc+meta
(def doc-meta-closed-user
  (mk-def-doc-meta 'doc-meta-closed-user
                   {:doc {:description "Doc+meta closed user"}}
                   "Closed user with doc+meta"
                   m/ClosedUser
                   {:name "Frank" :age 55}))

;; Open schemas
(def open-user
  (mk-def 'open-user
          m/OpenUser
          {:name "Jane Doe"
           :email "jane@example.com"
           :age 28
           :location "Seattle"
           :preferences {:theme :dark}}))

(def open-project
  (mk-def 'open-project
          m/OpenProject
          {:id 101
           :name "Mobile App"
           :team {:lead "Sarah" :members ["John" "Lisa" "Mike"]}
           :budget 50000
           :deadline "2024-06-01"
           :tags #{:mobile :priority}
           :extra-metadata {:created-by "admin"}}))

(def open-order
  (mk-def 'open-order
          m/OpenOrder
          {:order_id "ORD-12345"
           :customer {:name "John Customer"
                      :email "john@email.com"
                      :loyalty_tier :gold}
           :items [{:product "Widget" :price 19.99}
                   {:product "Gadget" :price 29.99}]
           :shipping_address {:street "123 Main St" :city "Portland"}
           :payment_method :credit_card
           :promotional_code "SAVE10"
           :notes "Please handle with care"}))

;; Open docstring
(def doc-open-user
  (mk-def-doc 'doc-open-user
              "Open user record with extra fields"
              m/OpenUser
              {:name "Grace" :email "grace@example.com" :age 29
               :location "Boston" :preferences {:theme :light}}))

(def doc-open-project
  (mk-def-doc 'doc-open-project
              "Open project with flexible metadata"
              m/OpenProject
              {:id 102 :name "Web App"
               :team {:lead "Tom" :members ["Anna" "Mike"]}
               :budget 75000
               :deadline "2024-07-01"
               :tags #{:web :priority}
               :extra-metadata {:created-by "admin"}}))

;; Open metadata
(def meta-open-order
  (mk-def-meta 'meta-open-order
               {:doc {:description "Open order with extended fields"}}
               m/OpenOrder
               {:order_id "ORD-67890"
                :customer {:name "Laura" :email "laura@example.com" :loyalty_tier :silver}
                :items [{:product "Gadget" :price 29.99} {:product "Widget" :price 19.99}]
                :shipping_address {:street "789 Pine St" :city "Portland"}
                :payment_method :paypal
                :promotional_code "DISCOUNT5"
                :notes "Leave at reception"}))

;; Open doc+meta
(def doc-meta-open-project
  (mk-def-doc-meta 'doc-meta-open-project
                   {:doc {:description "Doc+meta open project"}}
                   "Open project with doc+metadata"
                   m/OpenProject
                   {:id 103
                    :name "API Platform"
                    :team {:lead "Mia" :members ["Leo" "Nina"]}
                    :budget 120000
                    :deadline "2024-09-01"
                    :tags #{:api :priority}
                    :extra-metadata {:created-by "sysadmin"}}))
