(ns schemallic.types.schema
  (:require
   [schema.core :as s]
   [schemallic.types.malli :refer [MalliObject]]))

(def SchemaObject
  "Any valid Prismatic Schema object"
  s/Schema)

;; SupportedSchemaPrimitives
(def SchemaTypes
  "Enumeration of supported Prismatic Schema primitive types"
  (s/enum s/Str s/Int s/Num s/Bool s/Keyword s/Symbol s/Uuid s/Inst s/eq s/Any))

;; DirectSchemaPrimitives
(def SchemaPrimitives
  "Set of Schema primitive types that can be directly mapped to Malli primitives"
  #{s/Str s/Int s/Num s/Bool s/Uuid s/Keyword s/Symbol s/Inst s/Any})

(def PrimPreds
  "List of primitive Schema predicates used for generating random schemas"
  [s/Str s/Int s/Num s/Bool s/Keyword s/Symbol s/Uuid s/Any])

(def SchemaLiteral
  "Maps Clojure literal values to their corresponding Schema types"
  (s/conditional
   integer? s/Int
   float?   s/Num
   string?  s/Str
   boolean? s/Bool
   keyword? s/Keyword
   symbol?  s/Symbol
   :else    s/Any))

(def ValidationResult
  "Maps schema validation results to their corresponding Schema types"
  (s/conditional
   keyword? s/Keyword
   fn?     s/Any
   nil?    s/Any))

(def ConverterFn
  "Function that converts Schema objects to Malli objects"
  (s/=> MalliObject SchemaObject))

(s/def ClopenOpts
  "Options for generating clopen schemas"
  {(s/optional-key :closed?) s/Bool
   (s/optional-key :open?) s/Bool})

(def RandomValueFn
  "Function that generates a random value conforming to a given Schema"
  (s/=> s/Schema s/Int (s/=> s/Schema s/Int s/Int)))

(def RandomSchemaFn
  "Function that generates a random Schema object based on a given depth"
  (s/=> s/Schema s/Int s/Int))

(def RandomGenFn
  "Function that generates a random Schema object based on depth, random schema generator, and random value generator"
  (s/=> s/Schema s/Int RandomSchemaFn RandomValueFn s/Schema))