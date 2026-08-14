(ns schemallic.fixtures.models-constraint.invalid
  "Invalid data samples for every constraint model.
   Each sample violates a constraint prop (not just a type mismatch).")

;; Simple
(def simple-age
  {:age 15 :score -5})

(def simple-string
  {:username "Al" :code "nope" :file "app.java"})

(def simple-numeric
  {:temp 150 :offset 5 :count 7 :luck 8 :counter 5})

;; Medium
(def medium-product
  {:name "Widget" :price 29.99 :quantity 10 :discount 0.2 :tags [:new :new]})

(def medium-user
  {:email "a@b" :token "abc12345" :notes "  " :placeholder "x"})

(def medium-order
  {:order-id "ORD-12" :lines [5 5 0]})

(def simple-scores
  {:levels #{0 5}
   :names  #{"a"}})

(def collection-maps-invalid
  {:config  {:b 2 :a 1}
   :counts  {}
   :ranking {:a 1 :b 2}
   :pairs   [2 1]
   :tags    (sorted-set :a :b :c)})

;; Complex
(def complex-user-profile
  {:profile {:username "Al"
             :age 12
             :emails ["a@b.com" "a@b.com"]}
   :preferences {:theme :blue :notifications true}
   :score 7})

(def complex-game-character
  {:name "Villain"
   :level 0
   :stats {:health 101 :mana 50}
   :inventory []
   :achievements [3 2 1]
   :created #inst "2024-01-01T00:00:00.000-00:00"})

(def complex-order
  {:order-id "ORD-12"
   :items [{:sku "ab" :price 7 :quantity 0}]
   :total -1
   :coupon "HACK"
   :tags [:alpha :zeta]})
