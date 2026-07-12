(ns schemallic.types.schema
  (:require
   [schema.core :as s])
  (:import
   [clojure.lang IAtom]
   [java.util.regex Pattern]
   [schema.core ConditionalSchema CondPre Constrained
    EnumSchema EqSchema Maybe Predicate]))

(s/def SObject
  "A valid Prismatic Schema object -- a type that can be used in schema.core's
   validation, defn, and related APIs. Accepts primitive classes, schema
   wrapper instances, predicates, patterns, collections of schemas, and
   schema references (keywords & symbols).
   Uses an explicit predicate for early detection of non-Schema values."
  (s/pred
   (fn [x]
     (or (instance? Class x)
         (instance? EqSchema x)
         (instance? EnumSchema x)
         (instance? Predicate x)
         (instance? Maybe x)
         (instance? Constrained x)
         (instance? CondPre x)
         (instance? ConditionalSchema x)
         (instance? Pattern x)
         (fn? x)
         (nil? x)
         (keyword? x)
         (symbol? x)
         (vector? x)
         (set? x)
         (map? x)))
   'schema-object?))

(def SPrimEnum
  "Enumeration of supported Prismatic Schema primitive types"
  (s/enum s/Str s/Int s/Num s/Bool s/Keyword s/Symbol s/Uuid s/Inst s/eq s/Any))

(def SPrimSet
  "Set of Schema primitive types that can be directly mapped to Malli primitives"
  #{s/Str s/Int s/Num s/Bool s/Uuid s/Keyword s/Symbol s/Inst s/Any})

(def SPrimPreds
  "List of primitive Schema predicates used for generating random schemas"
  [s/Str s/Int s/Num s/Bool s/Keyword s/Symbol s/Uuid s/Any])

(def SLiteralMap
  "Maps Clojure literal values to their corresponding Schema types"
  (s/conditional
   integer? s/Int
   float?   s/Num
   string?  s/Str
   boolean? s/Bool
   keyword? s/Keyword
   symbol?  s/Symbol
   :else    s/Any))

(def ValidRes
  "Maps schema validation results to their corresponding Schema types"
  (s/conditional
   vector? s/Any
   keyword? s/Keyword
   fn?     s/Any
   nil?    s/Any))

(def SInfoMap
  "Type definition for the comprehensive schema information map returned by schema-info."
  {:schema
   {:valid? s/Bool
    :closed? s/Bool}

   :structure
   {:total-nodes s/Int
    :max-depth s/Int
    :nested-maps s/Int}

   :keys
   {:required #{s/Keyword}
    :optional #{s/Keyword}}

   :types
   {:all #{s/Keyword}
    :leaf #{s/Keyword}
    :counts {s/Keyword s/Int}}

   :behavior
   {:has-fn? s/Bool
    :custom-fns #{(s/pred fn?)}}})

(def STypedArg
  "One typed binding from a `defn` arg vector (`sym :- schema`) or input to `arg-validation-form`."
  {:sym    s/Symbol
   :schema s/Any})

(def SArgMeta
  "Arg metadata for typed `defn` compile-time checks: production uses `:sym` / `:schema`; tests may use `:name` / `:type`."
  (s/conditional
   #(contains? % :sym) STypedArg
   :else {:name s/Symbol :type s/Any}))

(def CompValErrOpts
  "Optional fields for `compile-validation-error` in typed `defn` expansion."
  {(s/optional-key :structure)        s/Any
   (s/optional-key :allowed-values)   s/Any
   (s/optional-key :parameter-type)   s/Any})

(def CheckRegAtom
  "Atom whose value is a map (symbol -> Malli-like schema vector registry) for typed `defn` checks."
  (s/pred #(and (instance? IAtom %)
                (map? @%))
          'registry-atom?))

(def ConverterFn
  "Function that converts Schema objects to Malli objects.
   Used as a callback in schema conversion handlers.
   Runtime check: confirms the value is a function."
  (s/pred fn? 'converter-fn?))

(def RandValGenFn
  "Function that generates a random value conforming to a given Schema.
   Runtime check: confirms the value is a function."
  (s/pred fn? 'rand-val-gen-fn?))

(def RandSchGenFn
  "Function that generates a random Schema object based on a given depth.
   Runtime check: confirms the value is a function."
  (s/pred fn? 'rand-sch-gen-fn?))

(def RandGenFn
  "Function that generates a random Schema object based on depth, random schema generator, and random value generator.
   Runtime check: confirms the value is a function."
  (s/pred fn? 'rand-gen-fn?))
