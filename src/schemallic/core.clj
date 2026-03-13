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
   Write your schemas in schema.core syntax -> Schemallic converts to Malli -> 
   Use with Reitit middleware, Malli coercion, and the full Malli ecosystem
   
   ## Quick Start

   (require '[schemallic.core :as s])

   ;; 1. Define reusable schemas
   (s/def User {:id s/Int :name s/Str :email s/Str})
   (s/def CreateUserRequest {:name s/Str :email s/Str})

   ;; 2. Create validated variables  
   (s/def current-user :- User {:id 1 :name \"Alice\" :email \"alice@example.com\"})
   (s/def max-retries :- s/Int 3)

   ;; 3. Define validated functions
   (s/defn create-user :- User
     [req :- CreateUserRequest]
     {:id (rand-int 1000) 
      :name (:name req) 
      :email (:email req)})

   ;; 4. Use with validation and coercion modules
   (require '[schemallic.malli :as m])
   (m/validate User current-user)                      ; => true
   (m/explain User {:id \"invalid\"})                  ; => detailed errors

   ## Reitit Integration

   (require '[reitit.ring :as ring]
            '[reitit.coercion.malli :as malli-coercion])

   ;; Define schemas with schema.core syntax
   (s/def CreateUserRequest {:name s/Str :email s/Str})
   (s/def UserResponse {:id s/Int :name s/Str :email s/Str})

   ;; Use directly in Reitit routes - no conversion needed!
   (def routes
     [[\"/api\"
       [\"/users\" {:post {:parameters {:body CreateUserRequest}
                          :responses {200 {:body UserResponse}}
                          :handler create-user-handler}}]]])

   ## Why Malli Integration?

   - High-performance validation
   - Rich error messages with path information  
   - Seamless Reitit middleware compatibility
   - Advanced coercion capabilities
   - JSON Schema generation
   - OpenAPI integration"
  (:refer-clojure :exclude [defn Inst])
  (:require
   [schema.core :as s]
   [schemallic.internals.def-macro.detect :refer [regular-def-with-docstring?
                                                  schema-def-form?
                                                  schema-def-with-docstring?
                                                  validated-var-form?
                                                  validated-var-with-docstring?]]
   [schemallic.internals.def-macro.expand :refer [regular-def-expansion
                                                  schema-def-expansion
                                                  validated-var-expansion]]
   [schemallic.internals.defn-macro.check :refer [check-return-type]]
   [schemallic.internals.defn-macro.form :refer [arg-validation-form
                                                 normalize-arities-form
                                                 return-validation-form]]
   [schemallic.internals.defn-macro.parse :refer [parse-args-type
                                                  parse-return-type]]))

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

;; Schema macros
(defmacro =>
  "(macro)
   
  Convenience macro for defining function schemas with a single arity; like =>*, but there is no vector around the 
  argument schemas for this arity."
  [& args]
  `(s/=> ~@args))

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
      - ^:closed -> creates a closed map schema
      - ^:open   -> creates an open map schema (default)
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
   
   Closed vs Open Schemas:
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
   ; Define reusable schema
   (def name schema)
   (def ^:closed name schema)
   (def name \"docstring\" schema)
   (def name (with-meta schema docs))
   (def name \"docstring\" (with-meta schema docs))
   ; Define validated variable
   (def name :- schema value)
   (def name \"docstring\" :- schema value)
   (def ^{:doc {:any :map}} name :- schema value)
   (def ^{:doc {:any :map}} name \"docstring\" :- schema value)"
  [& args]
  (cond

    ;; Case: (def name "docstring" :- schema value)
    (validated-var-with-docstring? args)
    (let [[sym docstring _ schema value] args]
      (validated-var-expansion sym schema docstring value))

    ;; Case: (def name :- schema value)
    (validated-var-form? args)
    (let [[sym _ schema value] args]
      (validated-var-expansion sym schema value))

    ;; Case: (def name "docstring" schema)
    (schema-def-with-docstring? args)
    (let [[sym docstring schema] args]
      `(def ~sym
         (with-meta
           ~(schema-def-expansion sym schema)
           {:doc ~docstring})))

    ;; Case: (def name "docstring" value)
    (regular-def-with-docstring? args)
    (let [[sym docstring value] args]
      (regular-def-expansion sym docstring value))

    ;; Case: (def name schema)
    (schema-def-form? args)
    (let [[sym schema] args]
      (schema-def-expansion sym schema))

    :else
    (let [arg-count (count args)
          msg (str "Invalid def syntax: got " arg-count " arguments.\n"
                   "Supported forms:\n"
                   "  (def name schema)                    ; Schema definition\n"
                   "  (def name \"docstring\" value)         ; Regular variable with docstring\n"
                   "  (def name :- schema value)           ; Validated variable\n"
                   "  (def name :- schema \"docstring\" value) ; Validated variable with docstring\n"
                   "Schema definitions with docstrings should use with-meta:\n"
                   "  (def UserSchema (with-meta {:id s/Int} {:doc \"A user schema\"}))\n"
                   "Provided: " (pr-str args))]
      (throw (ex-info msg
                      {:args args
                       :arg-count arg-count
                       :expected "One of the supported def forms"})))))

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
   - Includes expected vs actual values and Malli explanations
   
   Syntax:
   ; Define reusable function
   (defn fn-name :- ReturnSchema
     [arg1 :- Arg1Schema arg2 :- Arg2Schema]
     (function-body))
   (defn fn-name :- ReturnSchema
     \"docstring\" 
     [arg1 :- Arg1Schema arg2 :- Arg2Schema]
     (function-body))
   (defn ^{:doc {:any :map}} fn-name :- ReturnSchema
     [arg1 :- Arg1Schema arg2 :- Arg2Schema]
     (function-body))
   (defn ^{:doc {:any :map}} fn-name :- ReturnSchema
     \"docstring\"
     [arg1 :- Arg1Schema arg2 :- Arg2Schema]
     (function-body))"
  [fn-name & args]
  (let [[return-type forms] (parse-return-type args)
        [docstring remaining-forms] (if (and (seq forms)
                                             (string? (first forms)))
                                      [(first forms) (rest forms)]
                                      [nil forms])
        arities (normalize-arities-form remaining-forms)]

    ;; Build the function with optional docstring
    `(clojure.core/defn ~fn-name
       ~@(when docstring [docstring])
       ~@(for [[arg-vec & body] arities]
           (let [arg-specs (parse-args-type arg-vec)
                 arg-names (mapv :sym arg-specs)]

             ;; Compile-time validation
             (check-return-type fn-name body return-type arg-specs)

             ;; Build validated body
             (let [validated-body (concat
                                   (map arg-validation-form arg-specs)
                                   (if return-type
                                     [(return-validation-form fn-name return-type body)]
                                     body))]
               `(~arg-names ~@validated-body)))))))
