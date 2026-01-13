(ns schemallic.fixtures.models-valued.valid
  (:require
   [schemallic.core :as s]
   [schemallic.fixtures.models.schema :as c]))

;; Basic primitives
(s/def bas-str :- s/Str "hello world")
(s/def bas-int :- s/Int 42)
(s/def prim-str :- c/PrimStr "hello world")
(s/def prim-int :- c/PrimInt 42)
(s/def prim-num :- c/PrimNum 3.14)
(s/def prim-bool :- c/PrimBool true)

;; Referenced schemas
(s/def pred-user-profile :- c/PredUserProfile
  {:user {:age 25
          :email "user@example.com"
          :scores [0 55 100]}
   :meta {:active true
          :created #inst "2024-01-15T10:30:00.000-00:00"}})

(s/def employee :- c/Employee
  {:id #uuid "550e8400-e29b-41d4-a716-446655440000"
   :personal {:name "Alice Smith"
              :email "alice@company.com"
              :address {:street "123 Main St"
                        :city "Springfield"
                        :zipcode "12345"}}
   :role :developer
   :skills #{:clojure :java :git}
   :salary 8500.0})

(s/def game-character :- c/GameCharacter
  {:id #uuid "550e8400-e29b-41d4-a716-446655440000"
   :profile {:username "warrior123"
             :level 45
             :class :warrior}
   :stats {:strength 18
           :armor 12
           :weapons ["sword" "shield"]}
   :inventory {:weapon {:name "Longsword"
                        :damage 12
                        :enchantments #{:fire}}
               :potion {:effect "healing"
                        :duration 30}}
   :guild nil})

;; Closed schemas
(s/def closed-user :- c/ClosedUser
  {:name "Alice" :age 30})

(s/def closed-company :- c/ClosedCompany
  {:name "TechCorp"
   :employees [{:id 1 :name "Alice" :role :engineer}
               {:id 2 :name "Bob" :role :designer}]
   :headquarters {:city "San Francisco" :country "USA"}})

(s/def closed-config :- c/ClosedConfig
  {:database {:host "localhost" :port 5432}
   :api {:version "v1.2" :timeout 30}
   :features #{:auth :logging :metrics}})

;; Open schemas
(s/def open-user :- c/OpenUser
  {:name "Jane Doe"
   :email "jane@example.com"
   :age 28
   :location "Seattle"
   :preferences {:theme :dark}})

(s/def open-project :- c/OpenProject
  {:id 101
   :name "Mobile App"
   :team {:lead "Sarah" :members ["John" "Lisa" "Mike"]}
   :budget 50000
   :deadline "2024-06-01"
   :tags #{:mobile :priority}
   :extra-metadata {:created-by "admin"}})

(s/def open-order :- c/OpenOrder
  {:order_id "ORD-12345"
   :customer {:name "John Customer"
              :email "john@email.com"
              :loyalty_tier :gold}
   :items [{:product "Widget" :price 19.99}
           {:product "Gadget" :price 29.99}]
   :shipping_address {:street "123 Main St" :city "Portland"}
   :payment_method :credit_card
   :promotional_code "SAVE10"
   :notes "Please handle with care"})
