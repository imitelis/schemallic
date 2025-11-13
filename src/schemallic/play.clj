(ns schemallic.interop.play
  (:require
   [malli.core :as m]
   [schema.core :as s]
   [schemallic.core :refer [schema->malli]]))

;; === Examples ===

(schema->malli s/Num)

(schema->malli s/Str)
(schema->malli s/Keyword)
(schema->malli s/Symbol)
(schema->malli [s/Symbol])
;; => [:string]

(schema->malli {:age s/Int})
;; => [:map [:age :int]]

(schema->malli {:name s/Str :age s/Int})
;; => [:map [:name :string] [:age :int]]

(schema->malli :my-key)
;; => [:keyword]

(schema->malli 'my-symbol)
;; => [:symbol]

(schema->malli #"^\d+$")
;; => [:string]

(def other {:name s/Str :id s/Int})
(schema->malli {:user other :active s/Bool})
;; => [:map [:user [:map [:name :string] [:id :int]]] [:active :boolean]]

(schema->malli [s/Int])
(schema->malli [s/Int s/Str])
(schema->malli [s/Int [s/Str]])
(schema->malli [s/Int [s/Str s/Int]])
(schema->malli [s/Int [s/Str [s/Int s/Keyword]]])
(schema->malli [[s/Int [s/Str [s/Int s/Regex]]]])
;; => [s/Int s/Str]  ;; vector passes through

(schema->malli nil)
;; => [:any]

(schema->malli 42)
;; => [:int]


(def my-schema [:tuple :int :string])

(def user-schema
  {:name s/Str
   ;; (s/optional-key :status) (s/maybe (s/enum :active :inactive))
   :role {:data (s/enum :admin :user :guest)}})

(schema->malli user-schema)
;; =>
;; [:map
;;  [:name :string]
;;  [:status [:maybe [:enum :active :inactive]]]
;;  [:role [:enum :admin :user :guest]]]

(def user1-schema
  {:name s/Str
   :role (s/enum :admin :user :guest)
   :age (s/pred pos?) ;; normal predicate
   })

(schema->malli user1-schema)
;; =>
;; [:map
;;  [:name :string]
;;  [:email [:re #".+@.+\..+"]]
;;  [:role [:enum :admin :user :guest]]
;;  [:age [:fn pos?]]
;;  [:nickname [:maybe :string]]]

;; preds, regex

(def User
  {:id s/Int
   (s/optional-key :email) s/Str
   :phone (s/maybe s/Str)
   :status (s/enum :active :inactive :banned)
   :profile
   {(s/optional-key :nickname) s/Str
    :age (s/maybe s/Int)
    :address
    {(s/optional-key :street) s/Str
     :city (s/maybe s/Str)
     :meta
     {(s/optional-key :verified?) s/Bool
      :tags (s/maybe [(s/enum :vip :newbie :staff)])}}}})

(schema->malli User)

(def User-malli
  [:map
   [:id :int]
   [:email {:optional true} :string]
   [:phone [:maybe :string]]
   [:profile
    [:map
     [:nickname {:optional true} :string]
     [:age [:maybe :int]]]]])

(m/validate User-malli {:id 1
                        :phone nil
                        :profile {:age 42}})
;; => true

(m/validate User-malli {:id 1
                        :email "a@b.com"
                        :phone nil
                        :profile {}})
;; => true

(m/validate User-malli {:id 1
                        :email nil})
;; => false  (email present but nil — wrong type)

(m/validate User-malli {:id 1
                        :phone "555-1212"
                        :profile {:nickname "Ace"}})
;; => true

(m/validate User-malli {:id 1})
;; => false  (:phone required but missing)
