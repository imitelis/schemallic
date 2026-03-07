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
  #{:string :int :boolean :number :double :keyword :symbol :uuid :nil})

(def MalliCollectionKeywords
  "Set of collection and combinator schema types supported by Malli schemas"
  #{:vector :set :tuple :maybe :or :and})

(def MalliDebugFn
  "Function that handles debug output for Malli operations"
  (s/pred fn?))

(def MalliEqualityFn
  "Function that compares two Malli objects for equality"
  (s/=> s/Bool MalliObject MalliObject s/Int))

(def MalliFormatError
  "Represents a single validation error from Malli"
  {:path [(s/cond-pre s/Keyword s/Int s/Str)]
   :value MalliPrimitiveKeywords
   :schema MalliObject})

(def MalliFormatErrors
  "Represents a collection of validation errors from Malli"
  {:errors [MalliFormatError]})