(ns schemallic.fixtures.models-valued.valid
  (:require
   [schemallic.core :as s]
   [schemallic.fixtures.aux.models-valued :refer [mk-def]]
   [schemallic.fixtures.models.schema :as c]))

;; Basic primitives
(def bas-str (mk-def 'bas-str s/Str "hello world"))
(def bas-int (mk-def 'bas-int s/Int 42))
(def prim-str (mk-def 'prim-str c/PrimStr "hello world"))
(def prim-int (mk-def 'prim-int c/PrimInt 42))
(def prim-num (mk-def 'prim-num c/PrimNum 3.14))
(def prim-bool (mk-def 'prim-bool c/PrimBool true))

;; Referenced schemas
(def pred-user-profile
  (mk-def 'pred-user-profile
          c/PredUserProfile
          {:user {:age 25
                  :email "user@example.com"
                  :scores [0 55 100]}
           :meta {:active true
                  :created #inst "2024-01-15T10:30:00.000-00:00"}}))

(def employee
  (mk-def 'employee
          c/Employee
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
          c/Student
          {:id 123
           :info {:name "Alice Johnson"
                  :email "alice@example.com"
                  :year 2}
           :courses {"Math101" {:code "M101" :title "Calculus I" :credits 4 :instructor "Dr. Smith"}
                     "CS102"   {:code "CS102" :title "Intro to Programming" :credits 3 :instructor nil}}
           :grades {"Math101" 95.0
                    "CS102" "B"}
           :gpa 3.75}))

;; Closed schemas
(def closed-user
  (mk-def 'closed-user
          c/ClosedUser
          {:name "Alice" :age 30}))

(def closed-company
  (mk-def 'closed-company
          c/ClosedCompany
          {:name "TechCorp"
           :employees [{:id 1 :name "Alice" :role :engineer}
                       {:id 2 :name "Bob" :role :designer}]
           :headquarters {:city "San Francisco" :country "USA"}}))

(def closed-config
  (mk-def 'closed-config
          c/ClosedConfig
          {:database {:host "localhost" :port 5432}
           :api {:version "v1.2" :timeout 30}
           :features #{:auth :logging :metrics}}))

;; Open schemas
(def open-user
  (mk-def 'open-user
          c/OpenUser
          {:name "Jane Doe"
           :email "jane@example.com"
           :age 28
           :location "Seattle"
           :preferences {:theme :dark}}))

(def open-project
  (mk-def 'open-project
          c/OpenProject
          {:id 101
           :name "Mobile App"
           :team {:lead "Sarah" :members ["John" "Lisa" "Mike"]}
           :budget 50000
           :deadline "2024-06-01"
           :tags #{:mobile :priority}
           :extra-metadata {:created-by "admin"}}))

(def open-order
  (mk-def 'open-order
          c/OpenOrder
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
