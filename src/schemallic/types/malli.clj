(ns ^:no-doc schemallic.types.malli
  "Malli-side schema type definitions.

   Shared schemas and type sets for Malli objects (MObject, MValError, MPath),
   primitive/collection keyword sets (MPrimSet, MCollSet), generator failure
   categories, and the debug/equality fn contracts used across the library."
  (:require
   [malli.core :as m]
   [schema.core :as s]))

(def MKind
  "Broad classification of a Malli base schema, used to decide which props
   apply to a type: :numeric, :string, :collection, or :other."
  (s/enum :numeric :string :collection :other))

(def MCollKind
  "Finer-grained classification of a collection base schema: :vec, :set, :map,
   or :tuple. Used by generator hinting to pick ordering/size strategies."
  (s/enum :vec :set :map :tuple))

(def MObject
  "A valid Malli schema -- a type keyword, vector form, function, or regex pattern.
   Uses malli.core/schema? for validation at runtime."
  (s/pred m/schema? 'malli-schema?))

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
  #{:string :int :boolean :number :double :keyword :symbol :uuid :inst :nil})

(def MCollSet
  "Set of collection and combinator schema types supported by Malli schemas"
  #{:vector :set :tuple :maybe :or :and})

(def MCollKinds
  "Malli collection kinds whose literal values have a required shape."
  #{:map :vector :set})

(def MNonGeneratable
  "Exception type keywords from Malli's generator that indicate a schema
   structurally cannot produce data (as opposed to runtime generation
   failures like such-that limits)."
  #{:malli.generator/no-generator
    :malli.core/sci-not-available
    :test-chuck-not-available})

(def MPath
  "Represents the path to a specific value within a nested Malli schema"
  (s/cond-pre s/Keyword s/Int s/Str))

(def MValError
  "Represents a single validation error from Malli"
  {:path [MPath]
   :value s/Any
   :schema MObject})

(def MValErrors
  "Represents a collection of validation errors from Malli"
  {:errors [MValError]})

(def MDebugFn
  "Function that handles debug output for Malli operations.
   Runtime check: confirms the value is a function."
  (s/pred fn? 'debug-fn?))

(def MEqualFn
  "Function that compares two Malli objects for equality.
   Runtime check: confirms the value is a function."
  (s/pred fn? 'malli-equal-fn?))
