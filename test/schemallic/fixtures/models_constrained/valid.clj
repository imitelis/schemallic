(ns schemallic.fixtures.models-constrained.valid
  "Valid data samples for every constraint model."
  (:require [schemallic.fixtures.helpers.models :as models]))

;; Simple
(def simple-age
  {:age 25 :score 42})

(def simple-string
  {:username "alice" :code "SKU-123" :file "app.clj"})

(def simple-numeric
  {:temp 20 :offset -5 :count 30 :luck 7 :counter 4})

(def simple-bounds
  {:lower 25 :upper 75})

(def simple-digits
  {:divisor 8
   :min-digits 1234
   :max-digits 987
   :decimal-places 12.34
   :finite 1.5})

(def simple-formats
  {:code "AB12"
   :date "2024-01-01"
   :request-id (str (models/uuid 3))
   :blank ""
   :forbidden "production"
   :label "abcdef"})

;; Medium
(def medium-product
  {:name "Widget" :price 29.99 :quantity 10 :discount 0.2 :tags [:new :sale]})

(def medium-user
  {:email "a@b.com" :token "ABC12345" :notes "hello" :placeholder ""})

(def medium-order
  {:order-id "ORD-1234" :lines [5 10]})

(def simple-scores
  {:levels #{1 5 10}
   :names  #{"alice" "bob"}})

(def collection-maps
  {:config  {:a 1 :b 2}
   :counts  {:x 1 :y 2}
   :ranking {:z 3 :y 2 :x 1}
   :pairs   [1 2]
   :tags    (sorted-set-by #(compare %2 %1) :z :y :x)})

(def medium-uniqueness
  {:ids [:a :b]
   :roles [:admin :editor]
   :allowed [:ok :read]
   :flags [:read :write]})

(def medium-tuple-constraints
  {:ascending [:a :b :c]
   :descending [3 1]
   :bounded [:a :b]})

(def medium-map-constraints
  {:ascending {:a 1 :b 2}
   :descending {:z 3 :y 2}
   :limited {:a 1 :b 2}})

;; Complex
(def complex-user-profile
  {:profile {:username "alice_01"
             :age 30
             :emails ["a@b.com" "c@d.com"]}
   :preferences {:theme :dark :notifications true}
   :score 42})

(def complex-game-character
  {:name "Hero-1"
   :level 5
   :stats {:health 80 :mana 50}
   :inventory ["sword" "shield"]
   :achievements [1 2 3]
   :created #inst "2024-01-01T00:00:00.000-00:00"})

(def complex-order
  {:order-id "ORD-123456"
   :items [{:sku "ABC" :price 100 :quantity 2}
           {:sku "XYZ" :price 150 :quantity 1}]
   :total 250
   :coupon "SAVE10"
   :tags [:zeta :alpha]})
