(ns schemallic.types.malli
  (:require
   [malli.core :as m]
   [schema.core :as s]))

(def MalliObj m/Schema)

(def MalliTypes
  #{:int :float :string :boolean :keyword :symbol :uuid :time/instant :eq :any})

(def MalliLiteral
  (s/conditional
   integer? [:int]
   float?   [:float]
   string?  [:string]
   boolean? [:boolean]
   keyword? [:keyword]
   symbol?  [:symbol]
   :else    [:any]))

