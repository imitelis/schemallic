(ns schemallic.types.malli
  (:require
   [malli.core :as m]
   [schema.core :as s]))

(def MalliObject
  "Any valid Malli schema object"
  m/Schema)

(def MalliLiteral
  "Maps Clojure literal values to their corresponding Malli schema types"
  (s/conditional
   integer? [:int]
   string?  [:string]
   boolean? [:boolean]
   keyword? [:keyword]
   symbol?  [:symbol]
   :else    [:any]))

(def MalliPrimitiveKeywords
  "Set of primitive type keywords supported by Malli schemas"
  #{:string :int :boolean :number :keyword :symbol :uuid :any :nil})

(def MalliDebugFn
  "Function that handles debug output for Malli operations"
  (s/pred fn?))

(def MalliEqualityFn
  "Function that compares two Malli objects for equality"
  (s/=> s/Bool MalliObject MalliObject s/Int))