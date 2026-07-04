(ns schemallic.types.malli
  (:require
   [malli.core :as m]
   [schema.core :as s]))

(def MObject
  "Any valid Malli schema object"
  m/Schema)

(def MLiteralMap
  "Maps Clojure literal values to their corresponding Malli schema types"
  (s/conditional
   integer? [:int]
   string?  [:string]
   boolean? [:boolean]
   keyword? [:keyword]
   symbol?  [:symbol]
   :else    [:any]))

(def MPrimSet
  "Set of primitive type keywords supported by Malli schemas"
  #{:string :int :boolean :number :double :keyword :symbol :uuid :nil})

(def MCollSet
  "Set of collection and combinator schema types supported by Malli schemas"
  #{:vector :set :tuple :maybe :or :and})

(def MNonGeneratable
  "Exception type keywords from Malli's generator that indicate a schema
   structurally cannot produce data (as opposed to runtime generation
   failures like such-that limits)."
  #{:malli.generator/no-generator
    :test-chuck-not-available})

(def MPath
  "Represents the path to a specific value within a nested Malli schema"
  (s/cond-pre s/Keyword s/Int s/Str))

(def MValError
  "Represents a single validation error from Malli"
  {:path [MPath]
   :value MPrimSet
   :schema MObject})

(def MValErrors
  "Represents a collection of validation errors from Malli"
  {:errors [MValError]})

(def MDebugFn
  "Function that handles debug output for Malli operations"
  (s/pred fn?))

(def MEqualFn
  "Function that compares two Malli objects for equality"
  (s/=> s/Bool MObject MObject s/Int))
