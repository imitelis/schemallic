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

(def MPrimitives
  "Set of primitive type keywords supported by Malli schemas"
  #{:string :int :boolean :number :double :keyword :symbol :uuid :nil})

(def MCollections
  "Set of collection and combinator schema types supported by Malli schemas"
  #{:vector :set :tuple :maybe :or :and})

(def MPath
  "Represents the path to a specific value within a nested Malli schema"
  (s/cond-pre s/Keyword s/Int s/Str))

(def MError
  "Represents a single validation error from Malli"
  {:path [MPath]
   :value MPrimitives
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
