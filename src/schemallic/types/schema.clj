(ns schemallic.types.schema
  (:require
   [schema.core :as s]
   [schemallic.types.malli :refer [MalliObject]]))

(def SchemaObject
  "Any valid Prismatic Schema object"
  s/Schema)

(def SchemaTypes
  "Enumeration of supported Prismatic Schema primitive types"
  (s/enum s/Str s/Int s/Num s/Bool s/Keyword s/Symbol s/Uuid s/Inst s/eq s/Any))

(def SchemaPrimitives
  "Set of Schema primitive types that can be directly mapped to Malli primitives"
  #{s/Str s/Int s/Num s/Bool s/Uuid s/Keyword s/Symbol s/Inst s/Any})

(def SchemaValidationResult
  "Maps schema validation results to their corresponding Schema types"
  (s/conditional
   keyword? s/Keyword
   fn?     s/Any
   nil?    s/Any))

(def SchemaLiteral
  "Maps Clojure literal values to their corresponding Prismatic Schema types"
  (s/conditional
   integer? s/Int
   float?   s/Num
   string?  s/Str
   boolean? s/Bool
   keyword? s/Keyword
   symbol?  s/Symbol
   :else    s/Any))

(def SchemaConverterFn
  "Function that converts Schema objects to Malli objects"
  (s/=> MalliObject SchemaObject))

(s/def SchemaClopenOpts
  {(s/optional-key :closed?) s/Bool
   (s/optional-key :open?) s/Bool})