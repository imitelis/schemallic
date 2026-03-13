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

;; Primitives with docstrings
(def doc-str '(s/def doc-str "a string value" :- s/Str 123))
(def doc-int '(s/def doc-int "an integer value" :- s/Int "not-a-number"))

;; Primitives with metadata
(def meta-str '(s/def ^{:doc {:type :string}} meta-str :- s/Str 123))
(def meta-int '(s/def ^{:doc {:type :int}} meta-int :- s/Int "not-a-number"))

;; Primitives with metadata and docstring
(def meta-doc-str '(s/def ^{:doc {:type :string}} meta-doc-str "meta-doc hello" :- s/Str 123))
(def meta-doc-int '(s/def ^{:doc {:type :int}} meta-doc-int "meta-doc int" :- s/Int "not-a-number"))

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
