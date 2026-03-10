(ns schemallic.types.malli
  (:require
   [malli.core :as m]
   [schema.core :as s]))

(def MObject
  "Any valid Malli schema object"
  m/Schema)

(def MLiteral
  "Maps Clojure literal values to their corresponding Malli schema types"
  (s/conditional
   integer? [:int]
   string?  [:string]
   boolean? [:boolean]
   keyword? [:keyword]
   symbol?  [:symbol]
   :else    [:any]))

(def MPrims
  "Set of primitive type keywords supported by Malli schemas"
  #{:string :int :boolean :number :double :keyword :symbol :uuid :nil})

(def MColls
  "Set of collection and combinator schema types supported by Malli schemas"
  #{:vector :set :tuple :maybe :or :and})

(def MError
  "Represents a single validation error from Malli"
  {:path [(s/cond-pre s/Keyword s/Int s/Str)]
   :value MPrims
   :schema MObject})

(def MErrors
  "Represents a collection of validation errors from Malli"
  {:errors [MError]})

(def MDebugFn
  "Function that handles debug output for Malli operations"
  (s/pred fn?))

(def MEqFn
  "Function that compares two Malli objects for equality"
  (s/=> s/Bool MObject MObject s/Int))
