(ns schemallic.malli
  "Malli ecosystem integration and validation for Schemallic schemas.

    This module bridges Schemallic schemas with the Malli ecosystem, providing
    validation, coercion, encoding/decoding, and integration with tools like Reitit.
    All functions work with both Schemallic-defined schemas (via s/def) and plain
    Clojure maps using Schemallic types directly.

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

    ;; Coerce external data (e.g. from HTTP params, JSON)
    (m/coerce User {:id \"42\" :name \"Bob\"})  ; => {:id 42 :name \"Bob\"}

    ;; Works great with schemallic.gen for property-based testing
    (m/validate User (g/gen-data User))        ; => true

    ;; Introspect schemas
    (m/form User)   ; => [:map [:id :int] [:name :string]]
    (m/type User)   ; => :map

    ;; Encode/decode for external representation (JSON, query params)
    (m/encode User {:id 42 :name \"Bob\"})       ; => {\"id\" 42 \"name\" \"Bob\"}
    (m/decode User {:id \"42\" :name \"Bob\"})   ; => {:id 42 :name \"Bob\"}

    ;; Reusable functions for high-throughput paths
    (def encode-user (m/encoder User))
    (def decode-user (m/decoder User))
    (def coerce-user (m/coercer User))

    ;; Generate JSON Schema for API docs
    (m/json-schema User)
    ;; => {\"type\" \"object\", \"properties\" {...}, \"required\" [...], \"additionalProperties\" false}

    ## Functions

    Validation:
    - validate       ; Boolean validation (true/false)
    - explain        ; Detailed error explanations (nil if valid)
    - humanize       ; Human-readable error messages

    Serialization:
    - encode         ; Transform internal -> external (JSON, query params)
    - encoder        ; Reusable encoder function factory
    - decode         ; Transform only (no validation)
    - decoder        ; Reusable decoder function factory
    - coerce         ; Decode + validate, throws on failure
    - coercer        ; Reusable coercer function factory

    Introspection:
    - form           ; Convert to Malli form representation
    - type           ; Get Malli type information
    - json-schema    ; Generate JSON Schema map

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
    - Use m/decode for config loading, preprocessing
    - Use m/coerce for HTTP request validation
    - Use m/encoder m/decoder m/coercer for hot paths (create once, call many)
    - Use m/json-schema for API documentation, client generation
    - Leverage m/form for runtime schema introspection"
  (:refer-clojure :exclude [type])
  (:require
   [malli.core :as m]
   [malli.error :as me]
   [malli.json-schema :as mjs]
   [schema.core :as s]
   [schemallic.converter.protocol :as p]
   [schemallic.transforms.coercion :as tc]
   [schemallic.types.registry :as registry]
   [schemallic.types.schema :refer [SObject]]))

;; Validation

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

;; Serialization

(s/defn encode :- s/Any
  "Encode (transform) a value for external representation (JSON, query params, etc.).
    Inverse of decode. Does NOT validate constraints.

    ## Examples:

    (s/def User {:id s/Int :name s/Str})
    (m/encode User {:id 42 :name \"Bob\"})
    ;; => {\"id\" 42 \"name\" \"Bob\"}

    Args: schema, value, (optional) registry
    Returns: Encoded value"
  ([schema :- SObject
    value :- s/Any]
   (encode schema value registry/default-malli-registry))
  ([schema :- SObject
    value :- s/Any
    reg :- (s/maybe s/Any)]
   (let [malli-schema (p/convert schema)
         opts {:registry (or reg registry/default-malli-registry)}]
     (m/encode malli-schema value opts tc/default-malli-transformer))))

(s/defn encoder :- (s/maybe s/Any)
  "Returns a reusable encoder function for the schema.
    Create once at startup, call per-request for performance.

    ## Examples:

    (def encode-user (m/encoder User))
    (encode-user {:id 42 :name \"Bob\"})  ;; => {\"id\" 42 \"name\" \"Bob\"}

    Args: schema, (optional) registry
    Returns: Function [value] -> encoded-value"
  ([schema :- SObject]
   (encoder schema registry/default-malli-registry))
  ([schema :- SObject
    reg :- (s/maybe s/Any)]
   (let [malli-schema (p/convert schema)
         opts {:registry (or reg registry/default-malli-registry)}]
     (m/encoder malli-schema opts tc/default-malli-transformer))))

(s/defn decode :- s/Any
  "Decode (transform) a value to match a Schemallic schema using Malli transformers.
    Transforms string inputs to appropriate types (int, double, boolean, uuid, inst, keyword, etc.),
    applies default values, and handles collections. Does NOT validate constraints.

    ## Examples:

    (s/def User {:id s/Int :name s/Str :age s/Int})
    (m/decode User {:id \"42\" :name \"Bob\" :age \"25\"})
    ;; => {:id 42 :name \"Bob\" :age 25}

    (s/def Event {:id s/Uuid :timestamp s/Inst})
    (m/decode Event {:id \"550e8400-e29b-41d4-a716-446655440000\" :timestamp \"2024-01-01T00:00:00Z\"})
    ;; => {:id #uuid \"...\" :timestamp #inst \"...\"}

    Args: schema, value, (optional) registry
    Returns: Decoded value (constraints NOT validated)"
  ([schema :- SObject
    value :- s/Any]
   (decode schema value registry/default-malli-registry))
  ([schema :- SObject
    value :- s/Any
    reg :- (s/maybe s/Any)]
   (let [malli-schema (p/convert schema)
         opts {:registry (or reg registry/default-malli-registry)}]
     (m/decode malli-schema value opts tc/default-malli-transformer))))

(s/defn decoder :- (s/maybe s/Any)
  "Returns a reusable decoder function for the schema.
    Create once at startup, call per-request for performance.

    ## Examples:

    (def decode-user (m/decoder User))
    (decode-user {\"id\" \"42\" :name \"Bob\"})  ;; => {:id 42 :name \"Bob\"}

    Args: schema, (optional) registry
    Returns: Function [value] -> decoded-value"
  ([schema :- SObject]
   (decoder schema registry/default-malli-registry))
  ([schema :- SObject
    reg :- (s/maybe s/Any)]
   (let [malli-schema (p/convert schema)
         opts {:registry (or reg registry/default-malli-registry)}]
     (m/decoder malli-schema opts tc/default-malli-transformer))))

(s/defn coerce :- s/Any
  "Coerce (decode + validate) a value to match a Schemallic schema.
    Like Malli's coerce: transforms AND validates constraints, throws on failure.

    ## Examples:

    (s/def User {:id s/Int :name s/Str :age ^{:min 0} s/Int})
    (m/coerce User {:id \"42\" :name \"Bob\" :age \"25\"})
    ;; => {:id 42 :name \"Bob\" :age 25}

    (m/coerce User {:id \"invalid\" :name \"Bob\" :age \"25\"})
    ;; => throws ExceptionInfo

    Args: schema, value, (optional) registry
    Returns: Coerced and validated value
    Throws: ExceptionInfo if validation fails"
  ([schema :- SObject
    value :- s/Any]
   (coerce schema value registry/default-malli-registry))
  ([schema :- SObject
    value :- s/Any
    reg :- (s/maybe s/Any)]
   (let [malli-schema (p/convert schema)
         opts {:registry (or reg registry/default-malli-registry)}]
     (m/coerce malli-schema value tc/default-malli-transformer opts))))

(s/defn coercer :- (s/maybe s/Any)
  "Returns a reusable coercer function for the schema.
    Like Malli's coercer: creates a function that decodes AND validates, throws on failure.
    Create once at startup, call per-request for performance.

    ## Examples:

    (def coerce-user (m/coercer User))
    (coerce-user {:id \"42\" :name \"Bob\" :age \"25\"})
    ;; => {:id 42 :name \"Bob\" :age 25}

    (coerce-user {:id \"invalid\" :name \"Bob\"})
    ;; => throws ExceptionInfo

    Args: schema, (optional) registry
    Returns: Function [value] -> coerced-and-validated-value"
  ([schema :- SObject]
   (coercer schema registry/default-malli-registry))
  ([schema :- SObject
    reg :- (s/maybe s/Any)]
   (let [malli-schema (p/convert schema)
         opts {:registry (or reg registry/default-malli-registry)}]
     (m/coercer malli-schema tc/default-malli-transformer opts))))

;; Introspection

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

(s/defn json-schema :- s/Any
  "Generate JSON Schema from a Schemallic schema.
    Useful for API documentation, client generation, etc.

    ## Examples:

    (s/def User {:id s/Int :name s/Str :email ^{:re #\"^.*@.*$\"} s/Str})
    (m/json-schema User)
    ;; => {\"type\" \"object\", \"properties\" {\"id\" {\"type\" \"integer\"}, ...}, \"required\" [\"id\" \"name\" \"email\"]}

    Args: schema, (optional) registry
    Returns: JSON Schema map"
  ([schema :- SObject]
   (json-schema schema registry/default-malli-registry))
  ([schema :- SObject
    reg :- (s/maybe s/Any)]
   (mjs/transform (p/convert schema) {:registry (or reg registry/default-malli-registry)})))
