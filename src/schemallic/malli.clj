(ns schemallic.malli
  "`schemallic.malli` integrates Schemallic schemas with the `malli` ecosystem.

   It provides validation, coercion, encoding/decoding, introspection, and
   integration with tools like `reitit`. All functions work with schemas
   defined by `s/def` and with plain maps built from Schemallic types.

   ## Quick Start

   ```clojure
   (require '[schemallic.core :as s]
            '[schemallic.malli :as m]
            '[schemallic.gen :as g])

   (s/def User {:id s/Int :name s/Str})
   ```

   Validation:

   ```clojure
   (m/validate User {:id 1 :name \"John\"})
   (m/explain User {:id \"invalid\"})
   ```

   These return `true` and an error map.

   Coercion from external data:

   ```clojure
   (m/coerce User {:id \"42\" :name \"Bob\"})
   ```

   Returns `{:id 42 :name \"Bob\"}`.

   Generated data:

   ```clojure
   (m/validate User (g/gen-data User))
   ```

   Introspection:

   ```clojure
   (m/form User)
   (m/type User)
   ```

   These return `[:map {:closed true} [:id :int] [:name :string]]` and `:map`.

   Encoding and decoding:

   ```clojure
   (m/encode User {:id 42 :name \"Bob\"})
   (m/decode User {:id \"42\" :name \"Bob\"})
   ```

   Both return `{:id \"42\" :name \"Bob\"}`.

   Reusable functions for high-throughput paths:

   ```clojure
   (def encode-user (m/encoder User))
   (def decode-user (m/decoder User))
   (def coerce-user (m/coercer User))
   ```

   JSON Schema output:

   ```clojure
   (m/json-schema User)
   ```

   ## Functions

   Validation:
   - `validate` (boolean)
   - `explain` (error details)
   - `humanize` (readable errors)

   Serialization:
   - `encode`, `encoder`
   - `decode`, `decoder`
   - `coerce`, `coercer`

   Introspection:
   - `form`
   - `type`
   - `json-schema`
   "
  (:refer-clojure :exclude [type])
  (:require
   [malli.core :as m]
   [malli.error :as me]
   [malli.json-schema :as mjs]
   [malli.registry :as mr]
   [schema.core :as s]
   [schemallic.converter.protocol :as p]
   [schemallic.transforms.coercion :as tc]
   [schemallic.types.registry :as registry]
   [schemallic.types.schema :refer [SObject]]))

;; Registry

(def default-registry
  "Default Schemallic Malli registry.

   Includes Schemallic custom types (for example `:inst`, `:number`) on top of Malli's
   default registry. Pass it when using raw Malli/reitit coercion APIs.

   ## Example

   ```clojure
   (require '[schemallic.malli :as m]
            '[reitit.coercion.malli :as malli-coercion])

   (malli-coercion/create
    {:options {:registry m/default-registry}})
   ```"
  registry/default-malli-registry)

(defn composite-registry
  "Creates a composite Malli registry.

   Combines registries, where earlier registries take precedence. Useful for
   adding custom types on top of `default-registry`.

   ## Example

   ```clojure
   (require '[malli.core :as mc]
            '[schemallic.malli :as m])

   (def pos-int-type (mc/-simple-schema {:type :pos-int :pred pos-int?}))
   (def reg (m/composite-registry {:pos-int pos-int-type} m/default-registry))
   ```

   **Args:** `& registries`
   **Returns:** Malli registry"
  [& registries]
  (apply mr/composite-registry registries))

;; Validation

(s/defn validate :- s/Bool
  "Validates a value against a schema. Returns true if valid, false otherwise.

   ## Examples

   ```clojure
   (s/def User {:id s/Int :name s/Str})
   (m/validate User {:id 1 :name \"John\"})
   (m/validate User {:id \"x\" :name \"John\"})
   ```

   **Result:** `true`, `false`.

   **Args:** `schema`, `value`, *optional* `registry`
   **Returns:** Boolean"
  ([schema :- SObject
    value :- s/Any]
   (validate schema value registry/default-malli-registry))
  ([schema :- SObject
    value :- s/Any
    reg :- (s/maybe s/Any)]
   (m/validate (p/convert schema) value {:registry (or reg registry/default-malli-registry)})))

(s/defn explain :- (s/maybe {s/Keyword s/Any})
  "Returns nil if value is valid, or a detailed error map if not.

   ## Examples

   ```clojure
   (s/def User {:id s/Int :name s/Str})
   (m/explain User {:id 1 :name \"John\"})
   (m/explain User {:id \"x\" :name \"John\"})
   ```

   **Result:** `nil` for the valid value; for the invalid value, an error map shaped like `{:schema [...] :value {...} :errors [...]}`.

   **Args:** `schema`, `value`, *optional* `registry`
   **Returns:** nil if valid, error map if invalid"
  ([schema :- SObject
    value :- s/Any]
   (explain schema value registry/default-malli-registry))
  ([schema :- SObject
    value :- s/Any
    reg :- (s/maybe s/Any)]
   (m/explain (p/convert schema) value {:registry (or reg registry/default-malli-registry)})))

(s/defn humanize :- (s/maybe {s/Any [s/Str]})
  "Returns human-readable error messages as a path -> messages map.
   Uses the same message generator as valued schemas (s/def :-).

   ## Examples

   ```clojure
   (s/def User {:id s/Int :name s/Str})
   (m/humanize User {:id 1 :name \"John\"})
   (m/humanize User {:id \"x\" :name \"John\"})

   (s/def PositiveAge {:age ^{:positive true} s/Int})
   (m/humanize PositiveAge {:age -5})
   ```

   **Result:** `nil` for the valid value, `{:id [\"should be an integer\"]}` for the invalid one, and `{:age [\"must be positive\"]}` for the constrained age.

   **Args:** `schema`, `value`, *optional* `registry`
   **Returns:** nil if valid, map of entry path -> [message] values if invalid"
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
   Inverse of decode. Constraints are *not* validated.

   ## Examples

   ```clojure
   (s/def User {:id s/Int :name s/Str})
   (m/encode User {:id 42 :name \"Bob\"})
   ```

   **Result:** `{:id \"42\" :name \"Bob\"}`.

   **Args:** `schema`, `value`, *optional* `registry`
   **Returns:** Encoded value"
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

   ## Examples

   ```clojure
   (def encode-user (m/encoder User))
   (encode-user {:id 42 :name \"Bob\"})
   ```

   **Result:** `{:id \"42\" :name \"Bob\"}`.

   **Args:** `schema`, *optional* `registry`
   **Returns:** Function [value] -> encoded-value"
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
   applies default values, and handles collections. Constraints are *not* validated.

   ## Examples

   ```clojure
   (s/def User {:id s/Int :name s/Str :age s/Int})
   (m/decode User {:id \"42\" :name \"Bob\" :age \"25\"})

   (s/def Event {:id s/Uuid :timestamp s/Inst})
   (m/decode Event {:id \"550e8400-e29b-41d4-a716-446655440000\" :timestamp \"2024-01-01T00:00:00Z\"})
   ```

   **Result:** `{:id 42 :name \"Bob\" :age 25}`, then `{:id #uuid \"550e8400-e29b-41d4-a716-446655440000\", :timestamp #object[java.time.Instant \"2024-01-01T00:00:00Z\"]}`.

   **Args:** `schema`, `value`, *optional* `registry`
   **Returns:** Decoded value (constraints *not* validated)"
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

   ## Examples

   ```clojure
   (def decode-user (m/decoder User))
   (decode-user {:id \"42\" :name \"Bob\"})
   ```

   **Result:** `{:id 42 :name \"Bob\"}`.

   **Args:** `schema`, *optional* `registry`
   **Returns:** Function [value] -> decoded-value"
  ([schema :- SObject]
   (decoder schema registry/default-malli-registry))
  ([schema :- SObject
    reg :- (s/maybe s/Any)]
   (let [malli-schema (p/convert schema)
         opts {:registry (or reg registry/default-malli-registry)}]
     (m/decoder malli-schema opts tc/default-malli-transformer))))

(s/defn coerce :- s/Any
  "Coerce (decode + validate) a value to match a Schemallic schema.
   Like `malli`'s coerce: transforms AND validates constraints, throws on failure.

   ## Examples

   ```clojure
   (s/def User {:id s/Int :name s/Str :age ^{:min 0} s/Int})
   (m/coerce User {:id \"42\" :name \"Bob\" :age \"25\"})
   (m/coerce User {:id \"invalid\" :name \"Bob\" :age \"25\"})
   ```

   **Result:** `{:id 42 :name \"Bob\" :age 25}`; the invalid input throws ExceptionInfo.

   **Args:** `schema`, `value`, *optional* `registry`
   **Returns:** Coerced and validated value
   **Throws:** ExceptionInfo if validation fails"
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
   Like `malli`'s coercer: creates a function that decodes AND validates, throws on failure.
   Create once at startup, call per-request for performance.

   ## Examples

   ```clojure
   (def coerce-user (m/coercer User))
   (coerce-user {:id \"42\" :name \"Bob\" :age \"25\"})
   (coerce-user {:id \"invalid\" :name \"Bob\"})
   ```

   **Result:** `{:id 42 :name \"Bob\" :age 25}`; the invalid input throws ExceptionInfo.

   **Args:** `schema`, *optional* `registry`
   **Returns:** Function [value] -> coerced-and-validated-value
   **Throws:** ExceptionInfo if validation fails"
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

   ## Examples

   ```clojure
   (s/def User {:id s/Int :name s/Str})
   (m/form User)
   ```

   **Result:** `[:map {:closed true} [:id :int] [:name :string]]`.

   **Args:** `schema`, *optional* `registry`
   **Returns:** Malli form vector"
  ([schema :- SObject]
   (form schema registry/default-malli-registry))
  ([schema :- SObject
    reg :- (s/maybe s/Any)]
   (m/form (p/convert schema) {:registry (or reg registry/default-malli-registry)})))

(s/defn type :- s/Keyword
  "Returns the Malli type of a schema.

   ## Examples

   ```clojure
   (s/def User {:id s/Int :name s/Str})
   (m/type User)
   (m/type s/Int)
   ```

   **Result:** `:map` and `:int`.

   **Args:** `schema`, *optional* `registry`
   **Returns:** Malli type keyword"
  ([schema :- SObject]
   (type schema registry/default-malli-registry))
  ([schema :- SObject
    reg :- (s/maybe s/Any)]
   (m/type (p/convert schema) {:registry (or reg registry/default-malli-registry)})))

(s/defn json-schema :- s/Any
  "Generate JSON Schema from a Schemallic schema.
   Useful for API documentation, client generation, etc.

   Constraint props are emitted using standard JSON Schema keywords where
   possible (`:min-length` -> `minLength`, `:positive` -> `exclusiveMinimum 0`),
   pattern/`not` hints for text and parity constraints, and an
   `x-schemallic-props` vendor extension (camelCase keys with humanized
   messages) for props with no standard equivalent. Runtime validation is
   unchanged.

   ## Examples

   ```clojure
   (s/def User {:id s/Int :name s/Str :email ^{:re #\"^.*@.*$\"} s/Str})
   (m/json-schema User)
   ```

   **Result:** `{\"type\" \"object\", \"properties\" {\"id\" {\"type\" \"integer\"}, ...}, \"required\" [\"id\" \"name\" \"email\"]}`.

   **Args:** `schema`, *optional* `registry`
   **Returns:** JSON Schema map"
  ([schema :- SObject]
   (json-schema schema registry/default-malli-registry))
  ([schema :- SObject
    reg :- (s/maybe s/Any)]
   (mjs/transform (p/convert schema) {:registry (or reg registry/default-malli-registry)})))
