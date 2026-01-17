(ns schemallic.malli
  "Malli ecosystem integration and validation for Schemallic schemas.

   This module bridges Schemallic schemas with the Malli ecosystem, providing
   validation, coercion, and integration with tools like Reitit.

   The Bridge Concept:
   Write schemas in schema.core syntax → Schemallic converts to Malli → 
   Use with Reitit middleware, Malli coercion, and the full Malli ecosystem

   ## Quick Start

   (require '[schemallic.core :as s]
            '[schemallic.malli :as sm])

   ;; Validate data against schemas
   (sm/validate User {:id 1 :name \"John\" :email \"john@example.com\"})  ; => true
   (sm/explain User {:id \"invalid\" :name \"John\"})                      ; => error details

   ;; Introspect schemas
   (sm/form User)            ; Get Malli form representation
   (sm/type User)            ; Get Malli type information

   ## Validation Functions

   - validate       ; Boolean validation (true/false)
   - explain        ; Detailed error explanations (nil if valid)
   - form           ; Convert to Malli form representation
   - type           ; Get Malli type information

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
   - OpenAPI integration

   ## Error Messages

   Validation errors show clear path information:
   {:schema [:map [:name :string] [:email :string]]
    :value {:name 123 :email \"test@example.com\"}
    :errors [{:path [:name] :in [:name] 
             :message \"should be a string\"}]}

   ## Best Practices

   - Use sm/validate for quick true/false checks
   - Use sm/explain for detailed error analysis in development
   - Leverage sm/form for runtime schema introspection
   - Use with Reitit coercion for automatic request/response validation"
  (:refer-clojure :exclude [type])
  (:require
   [malli.core :as m]
   [schemallic.converter.core :refer [schema->malli]]))

;; Malli wrappers
(defn form
  "Returns a Malli-style validation result for a schema.core schema and value."
  [schema]
  (let [malli (schema->malli schema)]
    (m/form malli)))

(defn type
  "Returns a Malli-style schema type for a schema.core schema."
  [schema]
  (let [malli (schema->malli schema)]
    (m/type malli)))

(defn validate
  "Validates a value against a given schema. Returns true if the value conforms, false otherwise."
  [schema value]
  (let [malli (schema->malli schema)]
    (m/validate malli value)))

(defn explain
  "Checks a value against a given schema and returns nil if valid, or a detailed explanation map if invalid."
  [schema value]
  (let [malli (schema->malli schema)]
    (m/explain malli value)))