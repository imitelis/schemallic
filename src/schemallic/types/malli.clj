(ns schemallic.types.malli
  (:require
   [malli.core :as m]
   [schema.core :as s]))

(def MalliObject m/Schema)

(def MalliLiteral
  (s/conditional
   integer? [:int]
   string?  [:string]
   boolean? [:boolean]
   keyword? [:keyword]
   symbol?  [:symbol]
   :else    [:any]))

(def MalliPrimitiveKeywords
  #{:string :int :boolean :number :keyword :symbol :uuid :any :nil})

