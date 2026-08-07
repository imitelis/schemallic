(ns ^:no-doc schemallic.types.schema
  (:require
   [schema.core :as s])
  (:import
   [java.util.regex Pattern]
   [schema.core ConditionalSchema CondPre Constrained
    EnumSchema EqSchema Maybe Predicate Recursive]))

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
         (instance? Recursive x)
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

(def SErrorData
  "Standard shape for ex-data on all errors thrown by Schemallic.
   Every error carries a machine-readable :code keyword plus arbitrary
   keyword context (the message lives on the exception itself). Callers
   can rely on (:code (ex-data e)) for programmatic handling."
  (s/constrained
   {s/Keyword s/Any}
   #(contains? % :code)
   'error-data-with-code))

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
  "One typed binding from a `defn` arg vector (`sym :- schema`) or input to `arg-validation-form`.
   Supports both simple (sym :- schema) and destructured ({:keys [...] :as sym} :- schema) forms.
   Rest args (`&`) are marked with `:rest true` and may omit `:schema` when unannotated."
  (s/conditional
   #(contains? % :destructuring)
   {:destructuring s/Any
    :temp-sym      s/Symbol
    (s/optional-key :schema) s/Any
    (s/optional-key :rest) s/Bool}
   #(contains? % :rest)
   {:sym s/Symbol
    (s/optional-key :schema) s/Any
    :rest s/Bool}
   :else
   {:sym    s/Symbol
    :schema s/Any}))

(def SArgMeta
  "Arg metadata for typed `defn` compile-time checks: production uses `:sym` / `:schema` 
   or `:destructuring` / `:schema`; tests may use `:name` / `:type`."
  (s/conditional
   #(or (contains? % :sym) (contains? % :destructuring)) STypedArg
   :else {:name s/Symbol :type s/Any}))

(def CompValErrOpts
  "Optional fields for `compile-validation-error` in typed `defn` expansion."
  {(s/optional-key :structure)        s/Any
   (s/optional-key :allowed-values)   s/Any
   (s/optional-key :parameter-type)   s/Any})

(s/def DefArgs
  "Parsed and normalized args for the schemallic def macro.

   The def macro supports several shapes (schema definitions, validated
   variables, regular variables with a docstring); parse-def-args classifies
   each into one map with a :kind discriminator so the macro body stays
   uniform. :name carries any reader metadata attached to the symbol, and
   :schema-meta any metadata on the schema value."
  {:kind (s/enum :schema-def :validated-var :regular-def)
   :name s/Symbol
   :sym-meta (s/maybe {s/Keyword s/Any})
   :doc (s/maybe s/Str)
   :schema (s/maybe SObject)
   :schema-meta (s/maybe {s/Keyword s/Any})
   :value (s/maybe s/Any)})

(s/def DefnArity
  "One normalized arity of a schemallic defn: the raw arg vector, the parsed
   typed-arg specs (shared with the schema-building passes so each arity is
   parsed only once), and the body forms."
  {:arg-vec [SLiteralMap]
   :specs   [STypedArg]
   :body    [s/Any]})

(s/def DefnArgs
  "Parsed and normalized args for the schemallic defn macro.

   parse-defn-args classifies the raw arg list (optional return type, optional
   docstring, and single or multi arities) into one map so the macro body stays
   uniform. :sym-meta carries reader metadata attached to the name symbol, and
   :return-type is nil when no `:- Ret` annotation is present. Arity bodies are
   parsed into :specs once and reused for both schema generation and function
   expansion."
  {:name        s/Symbol
   :sym-meta    (s/maybe {s/Keyword s/Any})
   :doc         (s/maybe s/Str)
   :return-type (s/maybe SLiteralMap)
   :arities     [DefnArity]})

(s/def FnSchemaArity
  "One arity of a schemallic => function schema: the return type and the list
   of argument types."
  {:return-type SLiteralMap
   :arg-types   [SLiteralMap]})

(s/def FnSchemaArgs
  "Parsed and normalized args for the schemallic => macro.

   parse-fn-schema-args classifies the raw arg list into either a single arity
   ((=> ReturnType ArgType1 ...)) or a multi-arity ((=> (=> ...) (=> ...))).
   The :kind discriminator keeps the macro body uniform: :arities holds one
   entry for :single-arity and one per arity for :multi-arity."
  {:kind    (s/enum :single-arity :multi-arity)
   :arities [FnSchemaArity]})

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
  "Function that generates a random Schema object based on depth, 
   random schema generator, and random value generator.
   Runtime check: confirms the value is a function."
  (s/pred fn? 'rand-gen-fn?))
