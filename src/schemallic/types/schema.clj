(ns schemallic.types.schema
  (:require
   [schema.core :as s]
   [schemallic.types.malli :refer [MObject]])
  (:import
   [clojure.lang IAtom]))

(def SObject
  "Any valid Prismatic Schema object"
  s/Schema)

(def STypes
  "Enumeration of supported Prismatic Schema primitive types"
  (s/enum s/Str s/Int s/Num s/Bool s/Keyword s/Symbol s/Uuid s/Inst s/eq s/Any))

(def SPrimitives
  "Set of Schema primitive types that can be directly mapped to Malli primitives"
  #{s/Str s/Int s/Num s/Bool s/Uuid s/Keyword s/Symbol s/Inst s/Any})

(def SPredicates
  "List of primitive Schema predicates used for generating random schemas"
  [s/Str s/Int s/Num s/Bool s/Keyword s/Symbol s/Uuid s/Any])

(def SLiteral
  "Maps Clojure literal values to their corresponding Schema types"
  (s/conditional
   integer? s/Int
   float?   s/Num
   string?  s/Str
   boolean? s/Bool
   keyword? s/Keyword
   symbol?  s/Symbol
   :else    s/Any))

(def ValResult
  "Maps schema validation results to their corresponding Schema types"
  (s/conditional
   keyword? s/Keyword
   fn?     s/Any
   nil?    s/Any))

(def ClopenOpts
  "Options for generating clopen schemas"
  {(s/optional-key :closed?) s/Bool
   (s/optional-key :open?) s/Bool})

(def SInfo
  "Type definition for the comprehensive schema information map returned by schema-info."
  {:schema
   {:valid? s/Bool
    :closed? s/Bool}

   :structure
   {:node-count s/Int
    :max-depth s/Int
    :nested-maps-count s/Int}

   :keys
   {:required #{s/Symbol}
    :optional #{s/Symbol}}

   :types
   {:all #{s/Symbol}
    :leaf #{s/Symbol}
    :counts {s/Symbol s/Int}}

   :behavior
   {:has-fn? s/Bool
    :custom-fns #{s/Symbol}}})

(def ConvFn
  "Function that converts Schema objects to Malli objects"
  (s/=> MObject SObject))

(def RandValFn
  "Function that generates a random value conforming to a given Schema"
  (s/=> s/Schema s/Int (s/=> s/Schema s/Int s/Int)))

(def RandSchFn
  "Function that generates a random Schema object based on a given depth"
  (s/=> s/Schema s/Int s/Int))

(def RandGenFn
  "Function that generates a random Schema object based on depth, random schema generator, and random value generator"
  (s/=> s/Schema s/Int RandSchFn RandValFn s/Schema))

(def STypedFnArg
  "One typed binding from a `defn` arg vector (`sym :- schema`) or input to `arg-validation-form`."
  {:sym    s/Symbol
   :schema s/Any})

(def SFnArgMeta
  "Arg metadata for typed `defn` compile-time checks: production uses `:sym` / `:schema`; tests may use `:name` / `:type`."
  (s/conditional
   #(contains? % :sym) STypedFnArg
   :else {:name s/Symbol :type s/Any}))

(def CompileErrorOpts
  "Optional fields for `compile-validation-error` in typed `defn` expansion."
  {(s/optional-key :structure)        s/Any
   (s/optional-key :allowed-values)   s/Any
   (s/optional-key :parameter-type)   s/Any})

(def FnCheckRegistryAtom
  "Atom whose value is a map (symbol → Malli-like schema vector registry) for typed `defn` checks."
  (s/pred #(and (instance? IAtom %)
                (map? @%))
          'registry-atom?))
