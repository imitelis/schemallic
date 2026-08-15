(ns schemallic.malli
  "Malli ecosystem integration and validation for Schemallic schemas.

   This module bridges Schemallic schemas with the Malli ecosystem, providing
   validation, coercion, and integration with tools like Reitit. All functions
   work with both Schemallic-defined schemas (via s/def) and plain Clojure maps
   using Schemallic types directly.

   The Bridge Concept:
   Write schemas in schema.core syntax -> Schemallic converts to Malli ->
   Use with Reitit middleware, Malli coercion, and the full Malli ecosystem

   ## Quick Start

   (require '[schemallic.core :as s]
            '[schemallic.malli :as m]
            '[schemallic.gen :as g])

   (s/def User {:id s/Int :name s/Str})

   ;; Validate data against schemas
   (m/validate User {:id 1 :name \"John\"})   ; => true
   (m/explain User {:id \"invalid\"})          ; => error details

   ;; Works great with schemallic.gen for property-based testing
   (m/validate User (g/gen-data User))        ; => true

   ;; Introspect schemas
   (m/form User)   ; => [:map [:id :int] [:name :string]]
   (m/type User)   ; => :map

   ## Functions

   Validation:
   - validate       ; Boolean validation (true/false)
   - explain        ; Detailed error explanations (nil if valid)
   - humanize       ; Human-readable error messages

   Introspection:
   - form           ; Convert to Malli form representation
   - type           ; Get Malli type information

   ## Why Malli Integration?

   - High-performance validation
   - Rich error messages with path information
   - Seamless Reitit middleware compatibility
   - Advanced coercion capabilities
   - JSON Schema generation
   - OpenAPI integration

   ## Best Practices

   - Use m/validate for quick true/false checks
   - Use m/explain for detailed error analysis in development
   - Use m/humanize for user-facing error messages
   - Leverage m/form for runtime schema introspection
   - Use with Reitit coercion for automatic request/response validation"
  (:refer-clojure :exclude [type])
  (:require
   [malli.core :as m]
   [malli.error :as me]
   [schema.core :as s]
   [schemallic.converter.protocol :as p]
   [schemallic.types.registry :as registry]
   [schemallic.types.schema :refer [SObject]]))

(s/defn form :- [s/Any]
  "Returns the Malli form representation of a schema.
   
   ## Examples:
   
   (s/def User {:id s/Int :name s/Str})
   (m/form User)
   ;; => [:map [:id :int] [:name :string]]
   
   Args: schema, (optional) registry
   Returns: Malli form vector"
  ([schema :- SObject]
   (form schema registry/default-malli-registry))
  ([schema :- SObject
    reg :- (s/maybe s/Any)]
   (m/form (p/convert schema) {:registry (or reg registry/default-malli-registry)})))

(s/defn type :- s/Keyword
  "Returns the Malli type of a schema.
   
   ## Examples:
   
   (s/def User {:id s/Int :name s/Str})
   (m/type User)   ; => :map
   (m/type s/Int)  ; => :int
   
   Args: schema, (optional) registry
   Returns: Malli type keyword"
  ([schema :- SObject]
   (type schema registry/default-malli-registry))
  ([schema :- SObject
    reg :- (s/maybe s/Any)]
   (m/type (p/convert schema) {:registry (or reg registry/default-malli-registry)})))

(s/defn validate :- s/Bool
  "Validates a value against a schema. Returns true if valid, false otherwise.
   
   ## Examples:
   
   (s/def User {:id s/Int :name s/Str})
   (m/validate User {:id 1 :name \"John\"})   ; => true
   (m/validate User {:id \"x\" :name \"John\"}) ; => false
    
   Args: schema, value, (optional) registry
   Returns: Boolean"
  ([schema :- SObject
    value :- s/Any]
   (validate schema value registry/default-malli-registry))
  ([schema :- SObject
    value :- s/Any
    reg :- (s/maybe s/Any)]
   (m/validate (p/convert schema) value {:registry (or reg registry/default-malli-registry)})))

(s/defn explain :- (s/maybe {s/Keyword s/Any})
  "Returns nil if value is valid, or a detailed error map if not.
   
   ## Examples:
   
   (s/def User {:id s/Int :name s/Str})
   (m/explain User {:id 1 :name \"John\"})    ; => nil
   (m/explain User {:id \"x\" :name \"John\"})
   ;; => {:schema [...], :value {...}, :errors [...]}
    
   Args: schema, value, (optional) registry
   Returns: nil if valid, error map if invalid"
  ([schema :- SObject
    value :- s/Any]
   (explain schema value registry/default-malli-registry))
  ([schema :- SObject
    value :- s/Any
    reg :- (s/maybe s/Any)]
   (m/explain (p/convert schema) value {:registry (or reg registry/default-malli-registry)})))

(s/defn humanize :- (s/maybe {s/Any [s/Str]})
  "Returns human-readable error messages grouped by path.
   Uses the same message generator as valued schemas (s/def :-).
   
   ## Examples:
   
   (s/def User {:id s/Int :name s/Str})
   (m/humanize User {:id 1 :name \"John\"})    ; => nil
   (m/humanize User {:id \"x\" :name \"John\"})
   ;; => {:id [\"should be an integer\"]}
    
   (s/def PositiveInt ^{:positive true} s/Int)
   (m/humanize PositiveInt -5)
   ;; => [\"must be positive\"]
    
   Args: schema, value, (optional) registry
   Returns: nil if valid, map of path -> [message] if invalid"
  ([schema :- SObject
    value :- s/Any]
   (humanize schema value registry/default-malli-registry))
  ([schema :- SObject
    value :- s/Any
    reg :- (s/maybe s/Any)]
   (me/humanize (m/explain (p/convert schema) value {:registry (or reg registry/default-malli-registry)}))))
