;; Copyright (c) David Saavedra (imitelis). All rights reserved.
;; The use and distribution terms for this software are covered by the
;; Eclipse Public License 1.0 (https://opensource.org/license/epl-1-0/)
;; which can be found in the file LICENSE at the root of this distribution.
;; By using this software in any fashion, you are agreeing to be bound by
;; the terms of this license.
;; You must not remove this notice, or any other, from this software.

(ns schemallic.core
  "A semantic bridge between schema.core and malli.core.
  
   Schemallic allows you to write schemas using the elegant schema.core syntax
   while seamlessly integrating with the rich Malli ecosystem, including Reitit
   middlewares, coercion, and advanced validation features.
  
   Why Schemallic?
   - Love schema.core's clean, readable syntax
   - Need Malli's ecosystem (Reitit, coercion, middlewares)
   - Want seamless interoperability between both worlds
   - Desire better performance and error messages from Malli
  
   The Bridge Concept:
   Write your schemas in schema.core syntax → Schemallic converts to Malli → 
   Use with Reitit middleware, Malli coercion, and the full Malli ecosystem
  
   ## Quick Start
  
   ;; Replace your schema.core require
   (require '[schemallic.core :as s])
  
   ;; Define schemas with familiar syntax
   (s/def User {:id s/Int :name s/Str :email s/Str})
     
   ;; Enhanced function validation
   (s/defn create-user :- User
     [name :- s/Str email :- s/Str]
     {:id (rand-int 1000) :name name :email email})
  
   ;; Use with Malli ecosystem immediately
   (s/validate User {:id 1 :name \"John\" :email \"john@example.com\"})
   (s/explain User {:id \"invalid\" :name \"John\" :email \"john@example.com\"})
  
   ## Available Schema Primitives
  
   Basic Types:
   - s/Int       ; Any integral number
   - s/Str       ; A string
   - s/Num       ; Any number  
   - s/Bool      ; Boolean true or false
   - s/Keyword   ; A keyword
   - s/Symbol    ; A symbol
   - s/Inst      ; A representation of #inst
   - s/Uuid      ; A representation of #uuid
   - s/Any       ; Any value, including nil
  
   Collection Types:
   - [s/Str]           ; Vector of strings
   - #{s/Int}          ; Set of integers
   - {:key s/Str}      ; Map with string values
   - [s/Int s/Str]     ; Tuple (vector with specific types in order)
   - {s/Keyword s/Num} ; Map with keyword keys and number values
  
   Schema Combinators:
   - s/pred         ; Schema predicate validator
   - s/eq           ; A value that must be (= v)
   - s/maybe        ; A value that can be nil or satisfy schema
   - s/enum         ; A value from a set of options
   - s/cond-pre     ; Conditional schema with preconditions
   - s/constrained  ; Schema with post-condition
   - s/conditional  ; Conditional schema with predicates
   - s/optional-key ; Optional key in a map
  
   Collections + Combinators:
   - [(s/maybe s/Str)]           ; Vector of optional strings
   - #{(s/enum :red :blue)}      ; Set of color keywords
   - [(s/constrained s/Int pos?)] ; Vector of positive integers
   - {s/Keyword (s/maybe s/Num)} ; Map with optional number values
   - [User Address]              ; Tuple of custom schemas
   - #{(s/conditional string? s/Str keyword? s/Keyword)} ; Set of mixed types
  
   ## Core Macros
  
   Schema Definition:
   (s/def User {:id s/Int :name s/Str})          ; Define reusable schemas
   (s/def ^:closed Strict {:id s/Int})           ; Closed map (no extra keys)
   (s/def ^:open Flexible {:id s/Int})           ; Open map (extra keys OK)
  
   Enhanced Function Definition:
   (s/defn add :- s/Num [x :- s/Num y :- s/Num]  ; Always validated
     (+ x y))
  
   (s/defn greet :- s/Str                        ; Multi-arity support
     ([name :- s/Str] (str \"Hello \" name))
     ([first :- s/Str last :- s/Str] (str \"Hello \" first \" \" last)))
  
   ## Data Generation
  
   Random Schema Generation:
   (s/gen-schema)           ; 5 keys, depth 3 (default)
   (s/gen-schema 3)         ; 3 keys, depth 3
   (s/gen-schema 3 2)       ; 3 keys, depth 2
  
   Random EDN Data Generation:
   (s/gen-edn)              ; 5 keys, depth 3 (default)
   (s/gen-edn 4)            ; 4 keys, depth 3
   (s/gen-edn 4 1)          ; 4 keys, depth 1
  
   ## Malli Integration Functions
  
   Schema Introspection:
   (s/form User)            ; Get Malli form of schema
   (s/type User)            ; Get Malli type of schema
  
   Validation & Explanation:
   (s/validate User data)   ; true/false validation
   (s/explain User data)    ; Detailed error explanation (nil if valid)
  
   ## Reitit Integration Example
  
   (require '[reitit.ring :as ring]
            '[reitit.coercion.malli :as malli-coercion]
            '[reitit.ring.middleware.coercion :as coercion])
  
   ;; Define your schemas with schema.core syntax
   (s/def CreateUserRequest {:name s/Str :email s/Str})
   (s/def UserResponse {:id s/Int :name s/Str :email s/Str})
  
   ;; Use directly in Reitit routes
   (def routes
     [[\"/api\"
       [\"/users\" {:post {:parameters {:body CreateUserRequest}
                          :responses {200 {:body UserResponse}}
                          :handler create-user-handler}}]]])
  
   (def app
     (ring/ring-handler
       (ring/router routes
         {:data {:coercion malli-coercion/coercion
                :middleware [coercion/coerce-request-middleware
                            coercion/coerce-response-middleware]}})))
  
   ## Complete Example
  
   ;; Schema definitions
   (s/def Address {:street s/Str :city s/Str :zip s/Int})
   (s/def Person {:name s/Str 
                  :age s/Int 
                  :address Address
                  (s/optional-key :email) s/Str})
   
   ;; Schema with metadata
   (s/def User
     (with-meta
       {:id s/Int
        :name s/Str}
       {:doc \"User model\"
        :version 1
        :owner :auth}))

   (meta User)
   ;; => {:doc \"User model\", :version 1, :owner :auth}
  
   ;; Function with validation
   (s/defn create-person :- Person
     [name :- s/Str age :- s/Int address :- Address]
     {:name name :age age :address address})
  
   ;; Validation examples
   (def valid-address {:street \"123 Main St\" :city \"Boston\" :zip 12345})
   (def person (create-person \"John\" 30 valid-address))
  
   (s/validate Person person)                    ; => true
   (s/explain Person {:name 123 :age \"invalid\"}) ; => detailed error map
  
   ;; Generate test data
   (s/gen-edn 3 2)  ; => {:key1 \"value\" :key2 [1 2 3] :key3 {:nested true}}
  
   ## Key Features
  
   - 100% schema.core syntax compatibility
   - Automatic Malli conversion under the hood
   - Enhanced function validation with better errors
   - Seamless Reitit middleware integration
   - Compile-time validation and optimization
   - Built-in random data generation for testing
   - Direct access to Malli ecosystem functions
   - Support for closed/open map semantics
   - Full preservation of schema metadata
  
   ## Best Practices
  
   - Use s/def for reusable schema definitions
   - Use s/defn for functions that need validation
   - Use s/validate for quick true/false checks
   - Use s/explain for detailed error analysis
   - Use s/gen-* functions for generating test data
   - Leverage s/optional-key for flexible map schemas
   - Use ^:closed metadata for strict map validation"
  (:refer-clojure :exclude [defn Inst type])
  (:require
   [malli.core :as m]
   [schema.core :as s]
   [schemallic.converter.core :refer [schema->malli]]
   [schemallic.generator.core :refer [random-data random-edn random-schema]]
   [schemallic.helpers.def-detect :refer [schema-def-form? validated-var-form?]]
   [schemallic.helpers.def-expand :refer [schema-def-expansion
                                          validated-var-expansion]]
   [schemallic.helpers.defn-check :refer [check-return-type]]
   [schemallic.helpers.defn-form :refer [arg-validation-form
                                         normalize-arities-form
                                         return-validation-form]]
   [schemallic.helpers.defn-parse :refer [parse-args-type parse-return-type]]))

;; Schema primitives
(def Int
  "Any integral number."
  s/Int)

(def Str
  "A string."
  s/Str)

(def Keyword
  "A keyword."
  s/Keyword)

(def Symbol
  "A symbol."
  s/Symbol)

(def Num
  "Any number."
  s/Num)

(def Bool
  "Boolean true or false."
  s/Bool)

(def Inst
  "A representation of #inst."
  s/Inst)

(def Uuid
  "A representation of #uuid."
  s/Uuid)

(def Any
  "Any value, including nil."
  s/Any)

;; Schema predicates
(def pred
  "Schema predicate validator."
  s/pred)

(def eq
  "A value that must be (= v)."
  s/eq)

(def maybe
  "A value that must either be nil or satisfy the schema."
  s/maybe)

(def enum
  "A value that must be = to some element of vs."
  s/enum)

(def cond-pre
  "A replacement for either that constructs a conditional schema based on the schema spec preconditions of 
   the component schemas.

   Given a datum, the preconditions for each schema (which typically check just the outermost class) are tested 
   against the datum in turn. The first schema whose precondition matches is greedily selected, and the datum 
   is validated against that schema. Unlike either, a validation failure is final (and there is no backtracking to 
   try other schemas that might match).

   Thus, cond-pre is only suitable for schemas with mutually exclusive preconditions (e.g., s/Int and s/Str). If 
   this doesn't hold (e.g. {:a s/Int} and {:b s/Str}), you must use conditional instead and provide an explicit 
   condition for distinguishing the cases."
  s/cond-pre)

(def constrained
  "A schema with an additional post-condition. Differs from conditional with a single schema, in that the 
   predicate checked after the main schema. This can lead to better error messages, and is often better suited 
   for coercion."
  s/constrained)

(def conditional
  "Define a conditional schema. Takes args like cond, (conditional pred1 schema1 pred2 schema2 ...), and checks 
   the first schemaX where predX (an ordinary Clojure function that returns true or false) returns true on the 
   value. Unlike cond, throws if the value does not match any condition. :else may be used as a final condition in 
   the place of (constantly true). More efficient than either, since only one schema must be checked. An optional 
   final argument can be passed, a symbol to appear in error messages when none of the conditions match."
  s/conditional)

(def optional-key
  "An optional key in a map"
  s/optional-key)

;; Schemallic macros
(defmacro def
  "Define a named schema OR create a validated variable with Schema.core type annotations.

   This macro supports two forms:
   1. Schema definitions (like type aliases)
   2. Validated variables with initial values (like schema.core/def)
  
   What it does:
   1. Converts the provided Schema.core schema to Malli format
   2. Registers the schema for recursive/nested references
   3. Applies closed/open map behavior based on metadata:
      - ^:closed → creates a closed map schema
      - ^:open   → creates an open map schema (default)
   4. Preserves original schema metadata on both value and Var
   5. Adds :schemallic/schema metadata for tooling support

   Two Usage Patterns:
   
   ## 1. Schema Definitions (Reusable Types)
   (s/def User {:id s/Int :name s/Str :email s/Str})
   (s/def Post {:author User :content s/Str :created s/Inst})
   
   ## 2. Validated Variables (Runtime Validation)
   (s/def username :- s/Str \"john\")           ; Creates validated variable
   (s/def config :- {:port s/Int} {:port 3000}) ; Validates map structure
   
   ## Schema Features
   
   Closed vs Open Maps:
   (s/def ^:closed StrictUser {:id s/Int :name s/Str})     ; No extra keys allowed
   (s/def ^:open FlexibleUser {:id s/Int :name s/Str})     ; Extra keys allowed (default)
   
   Use in Function Definitions:
   (s/defn create-user :- User
     [name :- s/Str email :- s/Str]
     {:id (rand-int 1000) :name name :email email})
   
   ## Validation Behavior
   
   For validated variables (name :- schema value):
   - Initial value is validated against schema at definition time
   - Validation failures throw ExceptionInfo with detailed explanations
   - Shows original Schema.core syntax in error messages
   - Uses Malli for fast, accurate validation under the hood
  
   For schema definitions (name schema):
   - Creates reusable schema that can be referenced by other schemas
   - Applies closed/open map semantics based on metadata
   - Registers schema in internal registry for recursive references

   ## Error Messages
   
   Validation errors show the original Schema.core syntax:
   Expected: [:map [:name :string] [:port :int]]
   Actual value: {:name \"test\", :port \"not-a-number\"}
   Validation errors:
     - Value at path [:port] should be an integer, got: \"not-a-number\"
  
   Features:
   - 100% compatible with Schema.core syntax
   - Works with nested and recursive schema references
   - Supports both Schema.core and Malli type mixing  
   - Metadata preservation for tooling integration
   - Compile-time schema registration and validation
   - Runtime validation for variables with initial values
  
   Syntax:
   (def name schema)              ; Define reusable schema
   (def name :- schema value)     ; Define validated variable"
  [& args]
  (cond
    ;; Case: (def name :- schema value) - Validated variable
    (validated-var-form? args)
    (let [[name _ schema value] args]
      (validated-var-expansion name schema value))

    ;; Case: (def name schema) - Schema definition
    (schema-def-form? args)
    (let [[name schema] args]
      (schema-def-expansion name schema))

    :else
    (let [arg-count (count args)
          msg (str "Invalid def syntax: got " arg-count " arguments.\n"
                   "Expected either (def name schema) or (def name :- schema value).\n"
                   "Provided: " (pr-str args))]
      (throw (ex-info msg
                      {:args args
                       :arg-count arg-count
                       :expected "Either (def name schema) or (def name :- schema value)"})))))

(defmacro defn
  "Define a function with Schema.core type annotations using Malli validation.
  
   Like schema.core/defn, but with enhanced validation and error reporting via Malli.
   Preserves the familiar schema.core/defn interface while providing:
   - Compile-time schema validation and error detection
   - Runtime argument and return value validation using Malli
   - Better error messages with detailed validation explanations
   - Support for both Schema.core and Malli schema types
  
   Syntax (identical to schema.core/defn):
   (defn function-name :- ReturnSchema
     [arg1 :- Arg1Schema arg2 :- Arg2Schema]
     (function-body))
  
   Examples:
   ;; Basic function with validation
   (s/defn add-numbers :- s/Num
     [x :- s/Num y :- s/Num]
     (+ x y))
  
   ;; Function with complex schemas
   (s/defn create-user :- {:id s/Int :name s/Str}
     [name :- s/Str age :- s/Int]
     {:id (rand-int 1000) :name name :age age})
  
   ;; Multi-arity functions (all arities share same return schema)
   (s/defn greet :- s/Str
     ([name :- s/Str] 
      (str \"Hello \" name))
     ([first :- s/Str last :- s/Str]
      (str \"Hello \" first \" \" last)))
  
   Key Differences from schema.core/defn:
   - Uses Malli for validation (faster, better errors)
   - Performs compile-time validation to catch errors early
   - Provides detailed validation failure explanations
   - Always validates (no need for with-fn-validation)
  
   Schema Types Supported:
   - All schema.core types: Int, Str, Num, Bool, etc.
   - Complex schemas: maps, vectors, sets, custom predicates
   - Nested and recursive schema references
  
   Validation Behavior:
   - Arguments are validated on function entry
   - Return values are validated before function exit  
   - Validation failures throw ExceptionInfo with detailed explanations
   - Validation overhead is minimal for valid inputs
  
   Limitations:
   - Return schema must be on function name (like schema.core/defn)
   - Schema metadata only processed on top-level arguments
   - Limited destructuring support (same as schema.core/defn)
   - No final attr-map support on multi-arity functions
  
   Compile-time Validation:
   - Detects type mismatches between parameters and return values
   - Warns about potential schema validation issues
   - Catches arity and destructuring problems early
  
   Runtime Validation:
   - Validates all function arguments against their schemas
   - Validates return value against declared return schema
   - Provides detailed error messages on validation failure
  
   Error Handling:
   - Argument validation: 'Argument validation failed: <details>'
   - Return validation: 'Return value validation failed: <details>'
   - Includes expected vs actual values and Malli explanations"
  [fn-name & args]
  ;; ... rest of implementation
  (let [[return-type forms] (parse-return-type args)
        arities (normalize-arities-form forms)]

    ;; Process each arity directly in the macro
    `(clojure.core/defn ~fn-name
       ~@(for [[arg-vec & body] arities]
           (let [arg-specs (parse-args-type arg-vec)
                 arg-names (mapv :name arg-specs)]

             ;; Compile-time validation happens here
             (check-return-type fn-name body return-type arg-specs)

             ;; Build body with run-time argument validation
             (let [validated-body (concat
                                   (map arg-validation-form arg-specs)
                                   (if return-type
                                     [(return-validation-form fn-name return-type body)]
                                     body))]
               `(~arg-names ~@validated-body)))))))

;; Schemallic generators
(clojure.core/defn gen-schema
  "Generates a random schema map with a specified number of keys and depth.
   Each key can be optionally wrapped with s/optional-key, and values are
   recursively generated using random-schema and random-value constructors.
   
   Can be called with 0, 1, or 2 arguments:
   - 0 args: defaults to 5 keys, depth 3
   - 1 arg: number of keys, default depth 3
   - 2 args: number of keys and depth"
  ([]
   (gen-schema 5 3))
  ([num-keys]
   (gen-schema num-keys 3))
  ([num-keys depth]
   (random-schema num-keys depth)))

(clojure.core/defn gen-edn
  "Generate a random EDN map with keyword keys and depth-safe nested values.
   
   Can be called with 0, 1, or 2 arguments:
   - 0 args: defaults to 5 keys, depth 3
   - 1 arg: number of keys, default depth 3
   - 2 args: number of keys and depth"
  ([]
   (gen-edn 5 3))
  ([num-keys]
   (gen-edn num-keys 3))
  ([num-keys depth]
   (random-edn num-keys depth)))

(clojure.core/defn gen-data
  "Generate a single random value that conforms to a Schemallic schema.

   This is a thin wrapper around `random-data`, provided for consistency
   with other generators such as `gen-schema` and `gen-edn`.

   Can be called with 0 or 1 arguments:
   - 0 args: uses a default schema (`any?`)
   - 1 arg: a Schemallic schema used to generate a conforming value"
  ([]
   (gen-data any?))
  ([schema]
   (random-data schema)))

;; Malli wrappers
(clojure.core/defn form
  "Returns a Malli-style validation result for a schema.core schema and value."
  [schema]
  (let [malli (schema->malli schema)]
    (m/form malli)))

(clojure.core/defn type
  "Returns a Malli-style schema type for a schema.core schema."
  [schema]
  (let [malli (schema->malli schema)]
    (m/type malli)))

(clojure.core/defn validate
  "Validates a value against a given schema. Returns true if the value conforms, false otherwise."
  [schema value]
  (let [malli (schema->malli schema)]
    (m/validate malli value)))

(clojure.core/defn explain
  "Checks a value against a given schema and returns nil if valid, or a detailed explanation map if invalid."
  [schema value]
  (let [malli (schema->malli schema)]
    (m/explain malli value)))