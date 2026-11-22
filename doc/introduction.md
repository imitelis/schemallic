#  Introduction

## Why Schemallic?

Schemallic started as a way to keep *Schema.core* syntax while using Reitit's Malli ecosystem. It grew into a full Schema toolbox.

Schemallic can be used for:

- Schema validation and detailed error messages through Malli
- Schema coercion, encoding and decoding for HTTP params, JSON and config data
- Pydantic-like props on individual schema values
- Reitit routes, JSON Schema and OpenAPI integration
- Registry-backed named and recursive schemas
- Data generation and random schema generation
- Schema comparison, compatibility and composition
- Custom schema types and Malli introspection

The point is not "Schema vs Malli". The point is: use everything from Malli (and more), and still keep Schema syntax.

## Usage

### How it works

Schemallic converts one way: `schema.core` forms -> Malli forms. There is no reverse conversion.

The center is `SchemallicConverter` (`src/schemallic/converter/protocol.clj`). Its default implementation lives in `converter/core.clj`. `p/convert` delegates to a `resolve-type` multimethod: primitive, predicate, combinator, fn schema, regex, map/vector/set, recursive, or literal fallback. Handlers in `converter/handlers.clj` call the same dispatch for nested values, so conversion recurses through the whole schema. Maps become closed `[:map {:closed true} ...]` unless metadata opts out. Results are cached by object identity.

`s/def` captures reader metadata at macro time when needed, stores named schemas in the protocol-backed def-macro registry, and attaches the converted Malli form to the var. Props are split into Malli-native props, native `[:re]` schemas, `[:and ...]` constraints and gen-only hints. `s/recursive #'Name` produces `[:schema {:registry ...} key]`; self-references become `[:ref key]`. Custom `:inst` and `:number` live in a separate Malli registry passed as `{:registry ...}`.

`malli`, `gen` and `ops` all consume converted forms. Validation/coercion/introspection go through Malli with `CoercionTransformer` for encode/decode/coerce. `gen-data` builds data from the converted schema and retries generation failures; ops compare or compose Malli forms. Errors are `ex-info` with a machine-readable `:code`, and converter failures carry a trail through the schema tree.

### Basic usage

Schemallic re-exports everything you need from *Schema.core* -- you can use it without requiring *Schema.core* directly:

```clojure
(require '[schemallic.core :as s]
         '[schemallic.malli :as m])

;; Define schemas
(s/def User {:id s/Int :name s/Str})
(s/def CreateUserRequest {:name s/Str :email s/Str})

;; Validate variables
(s/def username :- s/Str "alice")

;; Define validated functions
(s/defn create-user :- User
  [req :- CreateUserRequest]
  {:id 1 :name (:name req)})

;; Validate with Malli
(m/validate User {:id 1 :name "Alice"})  ;; => true
```

All *Schema.core* types (`Int`, `Str`, `Bool`, etc.) and macros (`def`, `defn`, `optional-key`, etc.) are available under the `s/` alias.

### Across the ecosystem

The same schema then works across the rest of the ecosystem:

```clojure
(require '[schemallic.core :as s]
         '[schemallic.malli :as m]
         '[schemallic.ops :as o]
         '[schemallic.gen :as g])

(s/def User {:id s/Int :name s/Str})

(m/validate User {:id 1 :name "Alice"})        ; => true
(m/coerce User {:id "42" :name "Bob"})         ; => {:id 42 :name "Bob"}
(m/explain User {:id "bad" :name "Bob"})       ; => error details
(m/form User)                                  ; => [:map [:id :int] ...]

(g/gen-data User)                              ; => generated matching data
(o/equal User {:id s/Int :name s/Str})         ; => true
```

### Reitit integration

Schemallic schemas can be used directly in Reitit route `:parameters` and `:responses` with Malli coercion.

```clojure
(require '[reitit.ring :as ring]
         '[reitit.coercion.malli :as malli-coercion]
         '[reitit.ring.coercion :as coercion])

(s/def CreateUserRequest {:name s/Str :email s/Str})
(s/def UserResponse {:id s/Int :name s/Str :email s/Str})

(def router
  (ring/router
   [["/api"
     ["/users" {:post {:parameters {:body CreateUserRequest}
                       :responses {200 {:body UserResponse}}
                       :handler create-user-handler}}]]]
   {:coercion malli-coercion/coercion}))

(def app
  (ring/ring-handler
   router
   (ring/create-default-handler)
   {:middleware [coercion/coerce-exceptions-middleware
                 coercion/coerce-request-middleware
                 coercion/coerce-response-middleware]}))
```

### Choosing the right API

- Use `m/validate` for quick true/false checks.
- Use `m/explain` for detailed error analysis in development.
- Use `m/humanize` for user-facing error messages.
- Use `m/decode` for config loading and preprocessing.
- Use `m/coerce` for HTTP request validation.
- Use `m/encoder`, `m/decoder` and `m/coercer` for hot paths — create once, call many.
- Use `m/json-schema` for API documentation and client generation.
- Use `m/form` for runtime schema introspection.

### Use cases

- Property-based testing with `g/gen-data`.
- API fuzzing with generated requests.
- Development sample data.
- Request/response compatibility checks.
- Schema migration and API evolution checks.
- Testing schema relationships with `o/equal` and `o/equiv`.

## Features

### Closed Maps by Default

Maps default to closed (`:closed true`) — extra keys are rejected unless explicitly opted out:

```clojure
(s/def User {:id s/Int :name s/Str})

(m/validate User {:id 1 :name "Alice"})               ;; => true
(m/validate User {:id 1 :name "Alice" :role "admin"}) ;; => false (extra key)

;; Opt out when needed
(s/def FlexibleUser ^{:closed false} {:id s/Int :name s/Str})
(m/validate FlexibleUser {:id 1 :name "Alice" :role "admin"}) ;; => true
```

**Why closed by default?**

- **Silent bugs from typos** — `{id: 1, naem: "Alice"}` passes validation with open maps. Closed maps catch this immediately.
- **API safety** — extra keys in requests/responses often indicate a mismatch between client and server. Rejecting them early prevents hard-to-debug integration issues.
- **Matches Prismatic Schema's behavior** — if you're migrating from Schema, closed-by-default means your existing validation semantics stay the same.
- **Explicit over implicit** — opting into openness (`^{:closed false}`) is a deliberate choice. Opting out of strictness should require intent, not be the default.

Nested maps are individually closed as well — the `handle-map*` converter enforces this at every level.

### Pydantic-like Validation

Reader metadata on schema entry values becomes inline validation, similar to Python's Pydantic `Field(...)`:

```clojure
(s/def User
  {:id   ^{:min 1 :positive true}           s/Int
   :name ^{:min 1 :max 50 :re #"^[A-Z]"}    s/Str
   :age  ^{:min 0 :max 150}                 s/Int})

(m/validate User {:id 1 :name "Alice" :age 30})   ;; => true
(m/validate User {:id -5 :name "Alice" :age 30})   ;; => false
```

### Supported Metadata Props

| Prop | Types | Description | Example |
|------|-------|-------------|---------|
| `:min` | Numeric | Minimum value (Malli native) | `^{:min 0} s/Int` |
| `:max` | Numeric | Maximum value (Malli native) | `^{:max 100} s/Int` |
| `:gt` | Numeric | Greater than | `^{:gt 0} s/Int` |
| `:lt` | Numeric | Less than | `^{:lt 100} s/Int` |
| `:multiple-of` | Numeric | Must be a multiple of | `^{:multiple-of 5} s/Int` |
| `:positive` | Numeric | Must be positive | `^{:positive true} s/Int` |
| `:negative` | Numeric | Must be negative | `^{:negative true} s/Int` |
| `:even` | Numeric | Must be even | `^{:even true} s/Int` |
| `:odd` | Numeric | Must be odd | `^{:odd true} s/Int` |
| `:min-length` | String | Minimum character count | `^{:min-length 3} s/Str` |
| `:max-length` | String | Maximum character count | `^{:max-length 50} s/Str` |
| `:re` | String | Regex pattern match | `^{:re #"^[A-Z]"} s/Str` |
| `:starts-with` | String | Prefix match | `^{:starts-with "AB-"} s/Str` |
| `:ends-with` | String | Suffix match | `^{:ends-with ".clj"} s/Str` |
| `:lower-case` | String | Must be lowercase | `^{:lower-case true} s/Str` |
| `:upper-case` | String | Must be uppercase | `^{:upper-case true} s/Str` |
| `:non-blank` | String | Must not be blank | `^{:non-blank true} s/Str` |
| `:min-count` | Collection | Minimum element count | `^{:min-count 1} [s/Int]` |
| `:max-count` | Collection | Maximum element count | `^{:max-count 5} [s/Keyword]` |
| `:non-empty` | String, Collection | Must have elements | `^{:non-empty true} [s/Int]` |
| `:empty` | String, Collection | Must be empty | `^{:empty true} s/Str` |
| `:distinct` | Collection | Must have distinct elements | `^{:distinct true} [s/Int]` |
| `:sorted` | Collection | Must be sorted ascending | `^{:sorted true} [s/Int]` |
| `:sorted-desc` | Collection | Must be sorted descending | `^{:sorted-desc true} [s/Int]` |
| `:contains` | String, Collection | Substring (string) or element (collection) | `^{:contains "admin"} s/Str` |
| `:pred` | Any | Custom predicate | `^{:pred odd?} s/Int` |

**Note:** `:min`/`:max` are *Malli* native props applied directly to the type node. String constraints (`:starts-with`, `:ends-with`, `:contains`) on string types become *Malli* `[:re]` schemas (single validation, generation-friendly, with a custom error message). All other props become `[:fn]` constraints with custom error messages.

### Bare Predicates

Schemallic accepts bare predicate fns anywhere a schema is expected. They become opaque `[:fn pred]` schemas:

```clojure
(s/def GameCharacterSettings {:id uuid?})   ;; -> [:map [:id [:fn uuid?]]]
```

When a native *Schema.core* type exists, prefer it — it maps to a first-class *Malli* type with richer error messages and coercion support:

```clojure
(s/def GameCharacterSettings {:id s/Uuid})  ;; -> [:map [:id :uuid]]
```

This applies inside `s/def`/`s/defn` annotations. (If you define schemas with *Schema.core's* own `s/def` instead, bare predicates are rejected by *Schema.core* itself — use `s/Uuid` there.)

### Metadata Placement

Schema definitions and validated variables handle metadata differently:

| Form | Metadata target | Result |
|------|----------------|--------|
| `(s/def Name schema)` | Schema value | Becomes Malli properties (`:closed`, `:examples`, etc.) |
| `(s/def Name ^{:closed true} schema)` | Schema value | `[:map {:closed true} ...]` |
| `(s/def name :- schema value)` | Symbol (var) | Preserved as Clojure var metadata |

*Schema* metadata (on the value) -> *Malli* properties via `apply-meta`:
```clojure
(s/def StrictUser ^{:closed true} {:id s/Int :name s/Str})
;; => [:map {:closed true} [:id :int] [:name :string]]
```

Var metadata (on the symbol) -> Clojure tooling (`meta`, `doc`):
```clojure
(s/def ^{:doc {:summary "A user"}} user :- StrictUser {:id 1 :name "Alice"})
;; (doc #'user) => {:summary "A user"}
```

`:doc`, `:author`, `:version` on a schema definition are stripped from the *Malli* form
(they belong on the var, not in the schema). Use a schema definition with metadata on
the schema value, then reference it in a validated variable to get both.

Element-level metadata also works on values inside vectors and sets:
```clojure
(s/def Order {:lines ^{:min-count 1} [^{:gt 0} s/Int]})
;; => [:map [:lines [:and [:vector [:and :int [:fn #(> % 0)]]] [:fn #(>= (count %) 1)]]]]
```

Each element's `^{}` is applied to that element's type at conversion time — including
nested containers (`[[^{:gt 0} s/Int]]`), set elements (`#{^{:min 1} s/Int}`), and
tuples (`[^{:gt 0} s/Int s/Str]`).

### Data Generation

All metadata props work with `gen-data` — constraints are enforced during generation. Collection props get gen-only hints attached to the base schema so generation produces good data directly instead of retry-based such-that:

- `:min-count`/`:max-count`/`:non-empty`/`:empty` on vector-like types use a native `:min`/`:max` gen schema
- `:sorted`/`:sorted-desc` sort generated data (vectors, and sorted-sets/sorted-maps for sets and maps)
- `:contains` appends the value when the generated collection misses it

Use the `^{:prop value}` reader macro to attach metadata to schema entries:

```clojure
(s/def User {:id   ^{:gt 0 :max 999999} s/Int
             :name ^{:min-length 3 :max-length 20} s/Str
             :email ^{:re #"^[a-z]+@[a-z]+\.[a-z]+$"} s/Str})

(g/gen-data User)
;; => {:id 42, :name "abc", :email "user@example.com"}

(g/gen-data User {:id 99})  ;; with seed
;; => {:id 99, :name "xyz", :email "test@domain.com"}
```

**How it flows:**

The conversion from Schema map to Malli:
| Source | -> | Malli |
|--------|---|-------|
| `^{:min 18} s/Int` | -> | `[:int {:min 18}]` |
| `^{:positive true :even true} s/Int` | -> | `[:and :int [:fn pos?] [:fn even?]]` |
| `^{:min 1 :max 50 :re #"^[A-Z]"} s/Str` | -> | `[:and :string {:min 1 :max 50} [:fn #"^[A-Z]"]]` |
| `^{:doc "A name"} s/Str` | -> | `[:string {:doc "A name"}]` |

### Function Schema (`=>`)

`s/=>` produces *Malli* `[:-> ...]` schemas directly — no Prismatic `FnSchema` pass-through. Two ways to use it:

### Standalone function schemas

Define a function contract without defining a function:

```clojure
;; Single arity: last arg is return type, rest are arg types
(s/=> s/Int s/Int s/Int)
;; => [:-> :int :int :int]

;; Multi-arity: each inner form is (=> Ret Arg...)
(s/=> (=> s/Str s/Str)
      (=> s/Str s/Str s/Int))
;; => [:function [:-> :string :string] [:-> :string :int :string]]

;; Name a function schema for reuse
(s/def AddFn (s/=> s/Int s/Int s/Int))
(s/def TransformFn (s/=> (=> s/Str s/Str)
                         (=> s/Str s/Str s/Int)))
```

### In `s/defn` definitions

`s/defn` attaches `:malli/schema` var metadata using `=>` under the hood:

```clojure
(s/defn add :- s/Int
  [a :- s/Int b :- s/Int]
  (+ a b))

(:malli/schema (meta #'add))
;; => [:-> :int :int :int]

(s/defn greet
  ([name :- s/Str] (str "Hello, " name))
  ([name :- s/Str greeting :- s/Str] (str greeting ", " name)))

(:malli/schema (meta #'greet))
;; => [:function
;;     [:-> :string :string]
;;     [:-> :string :string :string]]
```

Primitives (`s/Int`, `s/Str`, etc.) are resolved at macro time. Complex types emit runtime `(schemallic.converter.protocol/convert ...)` forms.

### Limitations

- Return schema must be on the function name, not the arg vector
- Schema metadata only processed on top-level arguments

### Destructuring

`s/defn` supports destructuring in arg vectors — map, vector, mixed, nested, and rest args — with full validation at every level.

**Map destructuring:**

```clojure
(s/defn greet :- s/Str
  [{:keys [name greeting]} :- {:name s/Str :greeting s/Str}]
  (str greeting ", " name))

(greet {:name "Alice" :greeting "Hello"})  ;; => "Hello, Alice"
(greet {:name 123 :greeting "Hello"})      ;; => throws
```

**Vector destructuring:**

```clojure
(s/defn sum-coords :- s/Int
  [[x y] :- [s/Int s/Int]]
  (+ x y))

(sum-coords [1 2])   ;; => 3
(sum-coords ["a" "b"]) ;; => throws
```

**Mixed (map with nested vector):**

```clojure
(s/defn format-location :- s/Str
  [{:keys [city [lat lng]]} :- {:city s/Str :coords [s/Num s/Num]}]
  (str city " (" lat ", " lng ")"))
```

**Rest args:**

```clojure
(s/defn sum-all :- s/Int
  [x :- s/Int & {:keys [y z]} :- {:y s/Int :z s/Int}]
  (+ x (or y 0) (or z 0)))

(sum-all 1 :y 2 :z 3)  ;; => 6
```

Rest args receive raw sequences at runtime — schemallic converts them to maps/vectors before validation, then destructures as usual.

**`:or` defaults:**

Keys listed in `:or` are automatically marked `{:optional true}` in the *Malli* schema, so omitted keys use their default value without failing validation:

```clojure
(s/defn greet :- s/Str
  [{:keys [name greeting] :or {greeting "Hello"}} :- {:name s/Str :greeting s/Str}]
  (str greeting ", " name))

(greet {:name "Alice"})              ;; => "Hello, Alice"
(greet {:name "Alice" :greeting "Hi"}) ;; => "Hi, Alice"
```

`:or` works at any nesting level, including inside rest args:

```clojure
(s/defn greet-opts :- s/Str
  [name :- s/Str & {:keys [greeting prefix] :or {greeting "Hello" prefix "Mr."}} :- {:greeting s/Str :prefix s/Str}]
  (str prefix " " name ", " greeting))
```

**`:syms` destructuring:**

Symbol-based destructuring works the same way as `:keys`, but with quoted symbols as keys in the schema:

```clojure
(s/defn get-user :- s/Str
  [{user-name 'name user-age 'age} :- {'name s/Str 'age s/Int}]
  (str user-name " is " user-age))
```

**Multi-arity with destructuring:**

```clojure
(s/defn greet
  ([{:keys [name]} :- {:name s/Str}]
   (str "Hello, " name))
  ([{:keys [name greeting]} :- {:name s/Str :greeting s/Str}]
   (str greeting ", " name)))
```

Any map form in arg position triggers map destructuring; any vector form triggers vector destructuring. Works identically to `schema.core/defn`.

### `s/def`: One Macro, Three Behaviors

`s/def` dispatches on its argument shape:

| Form | Kind | Behavior |
|------|------|----------|
| `(s/def Name schema)` | Schema definition | Registers a reusable schema; value metadata -> Malli properties |
| `(s/def name :- Schema value)` | Validated variable | Validates `value` against `Schema` at definition time; throws on failure |
| `(s/def name value)` | Regular variable | Plain `def`, no validation |

**Warning:** the third form — `(s/def x 42)` — is a *plain* `def`. It validates **nothing**. If you mean to validate a value against a schema you must use the `:-` form:

```clojure
(s/def x 42)              ;; regular var — no validation
(s/def x :- s/Int 42)     ;; validated var — ok
(s/def x :- s/Int "nope") ;; => throws ExceptionInfo
```

Forgetting the `:-` is easy when migrating from an un-annotated `def`; it fails **silently** (you get a plain var instead of a validation error), so check the arg shape when a validated variable doesn't seem to be enforcing anything.
