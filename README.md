# schemallic
#### /SKEE-muh-lik/

[![Version](https://img.shields.io/badge/version-0.9.1-blue.svg)](https://github.com/imitelis/schemallic/releases/tag/v0.9.1)
[![CI](https://github.com/imitelis/schemallic/actions/workflows/ci.yml/badge.svg)](https://github.com/imitelis/schemallic/actions/workflows/ci.yml)

Schema typed models, functions, data generation and operations for Clojure. Schema.core syntax in, Malli ecosystem out. And a semantic bridge between [Schema](https://github.com/plumatic/schema) and [Malli](https://github.com/metosin/malli), seamless migration between these validation libraries.

## Descriptions

### One-liners

- Schema definition, validation, and composition for Clojure. Schema.core syntax in, Malli ecosystem out.
- Define schemas with Schema.core. Validate, compose, and generate with Malli.
- Schema.core syntax. Malli power. One toolkit.

### Capability-forward

- Define, validate, compose, compare, and generate schemas for Clojure — all powered by Malli under the hood.
- Schema definitions, typed functions, validation, composition, and test data generation for Clojure. Schema.core syntax in, Malli ecosystem out.

### Ecosystem-forward

- Schema.core frontend, Malli backend. Validate, compose, and generate test data from a single schema definition.
- Write once in Schema.core syntax, use everywhere in the Malli ecosystem — Reitit, coercion, JSON Schema, OpenAPI.
- Bridge your Schema.core code to Malli. Then compose, compare, and generate from the schemas you already have.

### Pydantic-style (reader metadata as constraints)

- Define schemas with Pydantic-style constraints via reader metadata. Validate with Malli.
- Schema definitions with inline validation constraints — `^{:min 0 :max 150}` on your types, enforced at runtime.
- Clojure schemas with Pydantic-like field constraints, powered by Malli.

### Short/punchy for project.clj

- Schema validation and composition toolkit for Clojure
- Schema definition, validation, and structural composition
- Schemas with constraints, composition, and test data generation

### What it actually does in one breath

- Define schemas with Schema.core syntax and reader metadata constraints, validate data against Malli, compose schemas with structural operations, and generate conforming test data.

## Version history

Current version: `0.9.1`.

### 0.1.x

| Tag | Commit | Date | Scope |
|---|---|---|---|
| `v0.1.0` | [`1517244`](https://github.com/imitelis/schemallic/commit/1517244621f3f8ab560bb06058f8007069238ef0) | 2025-11-15 | Initial schema.core to Malli bridge |
| `v0.1.1` | [`89d1f1e`](https://github.com/imitelis/schemallic/commit/89d1f1eca5bbb02c9d5587084661c8482df4a981) | 2025-11-27 | Constrained schema support |

### 0.2.x

| Tag | Commit | Date | Scope |
|---|---|---|---|
| `v0.2.0` | [`3448241`](https://github.com/imitelis/schemallic/commit/3448241071204228c0c8c53722d797c3df127be4) | 2025-11-30 | Generative and performance test coverage |
| `v0.2.1` | [`ade7215`](https://github.com/imitelis/schemallic/commit/ade72152d7f5907059efd3e2cbff27fc4f7ff7c4) | 2025-12-07 | Validated defn macro |
| `v0.2.2` | [`95a47e1`](https://github.com/imitelis/schemallic/commit/95a47e10a611135b8a18b2104ea92e0edcebf569) | 2025-12-20 | Generator and EDN data generation |

### 0.3.x

| Tag | Commit | Date | Scope |
|---|---|---|---|
| `v0.3.0` | [`961500a`](https://github.com/imitelis/schemallic/commit/961500a7a6fdddec3a5a0daed0b7c9b912ed260a) | 2025-12-29 | Stabilized generator and converter coverage |
| `v0.3.1` | [`1a67c4e`](https://github.com/imitelis/schemallic/commit/1a67c4ef10c644ce41d63e9bb504556e9a2efcc5) | 2026-01-10 | Multi-arity and validated def values |
| `v0.3.2` | [`f30ce1e`](https://github.com/imitelis/schemallic/commit/f30ce1e5cfedd43b2c9df41879278246a9c53847) | 2026-01-17 | Seeded gen-data |

### 0.4.x

| Tag | Commit | Date | Scope |
|---|---|---|---|
| `v0.4.0` | [`c983e21`](https://github.com/imitelis/schemallic/commit/c983e21b1cebf98fd66e34eb65c7d7b84a9da0b7) | 2026-02-01 | Meta models and typed macro surface |
| `v0.4.1` | [`a5478f5`](https://github.com/imitelis/schemallic/commit/a5478f5cae0e9d4bb24c7b2c87385eb0a5b56d44) | 2026-03-02 | schemallic.malli namespace |
| `v0.4.2` | [`8c3dd45`](https://github.com/imitelis/schemallic/commit/8c3dd4564082a158ccbb37403d8a024d47047652) | 2026-03-03 | Comparer API |
| `v0.4.3` | [`5391063`](https://github.com/imitelis/schemallic/commit/5391063c4d629f0350ca263e6770036804edea90) | 2026-03-04 | schemallic.ops module |
| `v0.4.4` | [`5ae5598`](https://github.com/imitelis/schemallic/commit/5ae5598c3138a104238a8e54191269e5f79f556f) | 2026-03-04 | Optional-key conversion |
| `v0.4.5` | [`0bdea32`](https://github.com/imitelis/schemallic/commit/0bdea328476b26f8614c6de95d669703820baf3f) | 2026-03-07 | MalliFormatError type |

### 0.5.x

| Tag | Commit | Date | Scope |
|---|---|---|---|
| `v0.5.0` | [`2ce5211`](https://github.com/imitelis/schemallic/commit/2ce521195347d4d94d8d2d61f598c93b3c995e82) | 2026-03-14 | Modular API restructure |
| `v0.5.1` | [`f2980ff`](https://github.com/imitelis/schemallic/commit/f2980ff58a15b54c1a93fab266a7c5c2ad8b8160) | 2026-05-24 | Operator patch and ops compatibility |
| `v0.5.2` | [`4c3ab29`](https://github.com/imitelis/schemallic/commit/4c3ab29fcbd0e219295245f0a063b796b5839ca9) | 2026-05-31 | Development hooks |

### 0.6.x

| Tag | Commit | Date | Scope |
|---|---|---|---|
| `v0.6.0` | [`16ae0a5`](https://github.com/imitelis/schemallic/commit/16ae0a57b7d97c604fa4cfe17145080e9ff5dc5a) | 2026-06-03 | Integration test module layout |
| `v0.6.1` | [`a0434f4`](https://github.com/imitelis/schemallic/commit/a0434f492f25ae5edcb439c96ae27b069a984c63) | 2026-07-05 | Type system refactor |
| `v0.6.2` | [`db360a1`](https://github.com/imitelis/schemallic/commit/db360a1544c56809aa4744614bb3ee0023910a1e) | 2026-07-05 | Shared def/defn registry |
| `v0.6.3` | [`5a9891e`](https://github.com/imitelis/schemallic/commit/5a9891ef5c8135e37ac55e1440f34729357768e2) | 2026-07-08 | Comparator naming |
| `v0.6.4` | [`d4481dc`](https://github.com/imitelis/schemallic/commit/d4481dc9b4a9ebddf3fddc3a295a399b58d9402a) | 2026-07-08 | SchemaConverter protocol |

### 0.7.x

| Tag | Commit | Date | Scope |
|---|---|---|---|
| `v0.7.0` | [`035f6ab`](https://github.com/imitelis/schemallic/commit/035f6abfe97fcba4468d8f5ab98ebb3a88afb01e) | 2026-07-08 | Converter dispatch and dependency inversion |
| `v0.7.1` | [`2887454`](https://github.com/imitelis/schemallic/commit/288745481c0955bc0ffada52ce0edb31fda4419c) | 2026-07-09 | Pydantic-style props |
| `v0.7.2` | [`668df16`](https://github.com/imitelis/schemallic/commit/668df168701b249715f755b37a7ea82d70971c26) | 2026-07-11 | AtomRegistry protocol |
| `v0.7.3` | [`d91759d`](https://github.com/imitelis/schemallic/commit/d91759d8ba8fda76227452a5482d87f4c449265e) | 2026-07-13 | fn-schema for s/=> |
| `v0.7.4` | [`6d2dc21`](https://github.com/imitelis/schemallic/commit/6d2dc214d00043ffddb4873dd99eb1275060afdc) | 2026-07-16 | Malli humanize support |
| `v0.7.5` | [`123af4e`](https://github.com/imitelis/schemallic/commit/123af4ebae9b2dee17fe7e3f23d1d47440a54d35) | 2026-07-19 | Full schema.core macro compatibility |
| `v0.7.6` | [`da8f595`](https://github.com/imitelis/schemallic/commit/da8f5951144029f5d07671e49932cba8cf17dc8c) | 2026-07-20 | Props module |
| `v0.7.7` | [`4ba417c`](https://github.com/imitelis/schemallic/commit/4ba417cfd0498f2f13d0812e58a9443af75e5298) | 2026-07-24 | Defn destructuring support |
| `v0.7.8` | [`868c5e1`](https://github.com/imitelis/schemallic/commit/868c5e1f740eb3d3e5b9b4adca98d81d35abaa3b) | 2026-07-25 | Single public registry |

### 0.8.x

| Tag | Commit | Date | Scope |
|---|---|---|---|
| `v0.8.0` | [`6a28fd3`](https://github.com/imitelis/schemallic/commit/6a28fd3e16128f91ab81a9e7d85e686ad66fb3bf) | 2026-08-06 | Feature surface and performance coverage |
| `v0.8.1` | [`c7b751d`](https://github.com/imitelis/schemallic/commit/c7b751dceabdde2840e7f44b00cc8ba59e4f1c89) | 2026-08-06 | Recursive schemas |
| `v0.8.2` | [`5425332`](https://github.com/imitelis/schemallic/commit/54253321d75329dfb6fe6c39d6a69ea02ba62fff) | 2026-08-07 | Standard and typed errors |
| `v0.8.3` | [`471732b`](https://github.com/imitelis/schemallic/commit/471732b3b05f9659cc58e20dba81899eb65b2004) | 2026-08-09 | Compile-time return-type checker |
| `v0.8.4` | [`24c31a7`](https://github.com/imitelis/schemallic/commit/24c31a795df6a7d79ced49510081f570b3b569aa) | 2026-08-11 | Isolated default registry |
| `v0.8.5` | [`e50ed5a`](https://github.com/imitelis/schemallic/commit/e50ed5a27c8ebe284905cb47833aea8d03ec1556) | 2026-08-14 | Native Malli constraint messages |
| `v0.8.6` | [`c409af6`](https://github.com/imitelis/schemallic/commit/c409af60a7a7615fc18c689dff1f9f978dd75613) | 2026-08-15 | Decode and coerce modules |
| `v0.8.7` | [`0bfd660`](https://github.com/imitelis/schemallic/commit/0bfd6606cfd8e094cc89c980cdda01804d442f0f) | 2026-08-16 | Rich error context |
| `v0.8.8` | [`0995430`](https://github.com/imitelis/schemallic/commit/09954303dd54c34c7a95326f2f2157b0b07d1d8c) | 2026-08-17 | Serialization wrappers |

### 0.9.x

| Tag | Commit | Date | Scope |
|---|---|---|---|
| `v0.9.0` | [`7f42075`](https://github.com/imitelis/schemallic/commit/7f42075b2153c62742ad0888bbdf56de04a595ad) | 2026-08-22 | Arrow-schema integration coverage |
| `v0.9.1` | [`04e93d4`](https://github.com/imitelis/schemallic/commit/04e93d4b07ef31b28b35abedb0cdb2e5419e2b95) | 2026-11-21 | Test and fixture hardening |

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

## Pydantic-like Validation

Reader metadata on schema entry values becomes inline validation, similar to Python's Pydantic `Field(...)`:

```clojure
(s/def User
  {:id   ^{:min 1 :positive true}           s/Int
   :name ^{:min 1 :max 50 :re #"^[A-Z]"}   s/Str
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

**Note:** `:min`/`:max` are Malli native props applied directly to the type node. String constraints (`:starts-with`, `:ends-with`, `:contains`) on string types become Malli `[:re]` schemas (single validation, generation-friendly, with a custom error message). All other props become `[:fn]` constraints with custom error messages.

### Bare Predicates

Schemallic accepts bare predicate fns anywhere a schema is expected. They become opaque `[:fn pred]` schemas:

```clojure
(s/def GameCharacterSettings {:id uuid?})   ;; -> [:map [:id [:fn uuid?]]]
```

When a native schema.core type exists, prefer it — it maps to a first-class Malli type with richer error messages and coercion support:

```clojure
(s/def GameCharacterSettings {:id s/Uuid})  ;; -> [:map [:id :uuid]]
```

This applies inside `s/def`/`s/defn` annotations. (If you define schemas with schema.core's own `s/def` instead, bare predicates are rejected by schema.core itself — use `s/Uuid` there.)

### Metadata Placement

Schema definitions and validated variables handle metadata differently:

| Form | Metadata target | Result |
|------|----------------|--------|
| `(s/def Name schema)` | Schema value | Becomes Malli properties (`:closed`, `:examples`, etc.) |
| `(s/def Name ^{:closed true} schema)` | Schema value | `[:map {:closed true} ...]` |
| `(s/def name :- schema value)` | Symbol (var) | Preserved as Clojure var metadata |

Schema metadata (on the value) → Malli properties via `apply-meta`:
```clojure
(s/def StrictUser ^{:closed true} {:id s/Int :name s/Str})
;; => [:map {:closed true} [:id :int] [:name :string]]
```

Var metadata (on the symbol) → Clojure tooling (`meta`, `doc`):
```clojure
(s/def ^{:doc {:summary "A user"}} user :- StrictUser {:id 1 :name "Alice"})
;; (doc #'user) => {:summary "A user"}
```

`:doc`, `:author`, `:version` on a schema definition are stripped from the Malli form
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
| Source | → | Malli |
|--------|---|-------|
| `^{:min 18} s/Int` | → | `[:int {:min 18}]` |
| `^{:positive true :even true} s/Int` | → | `[:and :int [:fn pos?] [:fn even?]]` |
| `^{:min 1 :max 50 :re #"^[A-Z]"} s/Str` | → | `[:and :string {:min 1 :max 50} [:fn #"^[A-Z]"]]` |
| `^{:doc "A name"} s/Str` | → | `[:string {:doc "A name"}]` |

## Function Schema (`=>`)

`s/=>` produces Malli `[:-> ...]` schemas directly — no Prismatic `FnSchema` pass-through. Two ways to use it:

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

Keys listed in `:or` are automatically marked `{:optional true}` in the Malli schema, so omitted keys use their default value without failing validation:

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


## What Works

| Schema.core | Malli | Example |
|-------------|-------|---------|
| Primitives (`s/Int`, `s/Str`, `s/Bool`, `s/Keyword`, `s/Num`) | `:int`, `:string`, `:boolean`, `:keyword`, `:number` | `(s/def x :- s/Int 42)` |
| `s/maybe` | `[:maybe ...]` | `(s/maybe s/Str)` -> `[:maybe [:string]]` |
| `s/eq` | `[:= val]` | `(s/eq 42)` -> `[:= 42]` |
| `s/enum` | `[:enum ...]` | `(s/enum :a :b)` -> `[:enum :a :b]` |
| `s/either` | `[:or ...]` | `(s/either s/Str s/Int)` -> `[:or [:string] [:int]]` |
| `s/both` | `[:and ...]` | `(s/both s/Str (s/pred pos?))` -> `[:and [:string] [:fn pos?]]` |
| `s/conditional` | `[:or ...]` | `(s/conditional odd? s/Int even? s/Str)` |
| `s/cond-pre` | `[:or ...]` | `(s/cond-pre odd? s/Int even? s/Str)` |
| `s/constrained` | `[:and ...]` | `(s/constrained s/Int pos? even?)` |
| `s/pred` | `[:fn ...]` | `(s/pred pos?)` -> `[:fn pos?]` |
| `s/=>` / `s/defn` return types | `[:-> ...]` or `[:function ...]` | `(s/defn f [x :- s/Int] :- s/Str ...)` |
| Map destructuring | Validates whole map arg | `(s/defn f [{:keys [n]} :- {:n s/Int}] ...)` |
| Vector destructuring | Validates vector arg | `(s/defn f [[x y] :- [s/Int s/Int]] ...)` |
| Nested destructuring | Recursive validation | `(s/defn f [{:keys [a] {:keys [b]} :inner} :- ...] ...)` |
| Rest args (`&`) | Seq-to-map/vec conversion + validation | `(s/defn f [x :- s/Int & {:keys [y]} :- ...] ...)` |
| `:or` defaults | `{:optional true}` on defaulted keys | `(s/defn f [{:keys [n] :or {n 0}} :- {:n s/Int}] ...)` |
| `:syms` destructuring | Schema keys as quoted symbols | `(s/defn f [{x 'x} :- {'x s/Int}] ...)` |
| Maps | `[:map ...]` | `{:name s/Str}` -> `[:map [:name [:string]]]` |
| Nested maps | `[:map ...]` (recursive) | `{:user {:id s/Int}}` |
| Vectors | `[:vector ...]` or `[:tuple ...]` | `[s/Int]` -> `[:vector [:int]]` |
| Sets | `[:set ...]` | `#{s/Int}` -> `[:set [:int]]` |
| `s/map-of` | `[:map-of ...]` | `{s/Int s/Str}` -> `[:map-of [:int] [:string]]` |
| `s/optional-key` | `{:optional true}` | `{(s/optional-key :age) s/Int}` |
| Regex patterns | `[:re ...]` | `#"^[A-Z]"` -> `[:re #"^[A-Z]"]` |
| `s/if` | `[:or ...]` | `(s/if string? s/Str s/Int)` |
| `s/recursive` | `[:schema {:registry ...}]` with `[:ref ...]` | `(s/def Tree {:value s/Int :children [(s/recursive #'Tree)]})` |
| `^{:min 1}` metadata | `[:int {:min 1}]` | Pydantic-style validation |

**Note:** `s/either` and `s/both` are deprecated in Schema.core (replaced by `s/conditional` and `s/constrained`), but schemallic supports them fully. If you're migrating legacy code that uses them, they'll convert cleanly.

### Conditional Schemas (`cond-pre`, `conditional`)

`s/cond-pre` and `s/conditional` both convert to `[:or ...]` with each branch wrapped in `[:and [:fn pred] schema]`:

```clojure
;; Prismatic
(s/cond-pre integer? s/Int #(contains? % :a) {:a s/Str})

;; Malli
[:or [:and [:fn integer?] [:int]]
     [:and [:fn #(contains? % :a)] [:map {:closed true} [:a [:string]]]]]
```

The `[:and [:fn pred] schema]` representation preserves the original predicate for inspection and error reporting. Each branch requires **both** the predicate and schema to pass — the predicate acts as a type discriminator, and the schema validates the structure.

**Important:** Predicates must be **type discriminators**, not value comparators. The `[:fn pred]` is applied to the raw value, so the predicate must handle the actual value type:

| Predicates that work | Predicates that break |
|---------------------|----------------------|
| `integer?`, `string?`, `map?` | `#(>= % 2000)` on a map value |
| `#(contains? % :key)` | `#(= % :specific-value)` on a non-matching type |
| `pos?`, `even?` on numbers | — |

If you need value-based branching inside a schema field, use `s/constrained` instead:

```clojure
;; Instead of this (breaks):
(s/conditional #(>= % 2000) {:value s/Int} #(< % 2000) s/Int)

;; Do this (works):
(s/constrained s/Int #(>= % 2000))
```

### Recursive Schemas (`s/recursive`)

`s/recursive` self-references (tree structures, linked lists, etc.) convert to a self-contained Malli `[:schema {:registry ...}]` form. The first occurrence of a recursive var wraps its converted body in a registry; self-references inside the body become `[:ref key]`:

```clojure
;; Prismatic
(s/def Tree {:value s/Int
             :children [(s/recursive #'Tree)]})

;; Malli
[:map {:closed true}
 [:value [:int]]
 [:children
  [:vector
   [:schema
    {:registry {:my.ns/Tree [:map {:closed true}
                             [:value [:int]]
                             [:children [:vector [:ref :my.ns/Tree]]]]}}
    :my.ns/Tree]]]]
```

The registry key is derived from the referenced var's namespace and name, so recursive references resolve locally without a global registry. `s/recursive` must reference a var (e.g. `#'Tree`); passing a non-var derefable throws.

### Custom Malli Types

Schema.core's `s/Inst` and `s/Num` have no built-in Malli equivalent, so Schemallic registers `:inst` and `:number` as custom types on top of Malli's default registry:

| Schema.core | Malli | Registered? |
|---|---|---|
| `s/Inst` | `:inst` | yes (custom) |
| `s/Num` | `:number` | yes (custom) |

`schemallic.types.registry` exposes `default-malli-registry`, a live composite built with `malli.registry/composite-registry` over Malli's current default registry (which is dereferenced on every lookup, so it never goes stale). It does **not** mutate Malli's global registry — pass it explicitly as the `{:registry ...}` option to `m/validate`, `m/explain`, and `malli.generator/generator`. If you prefer to keep these types out of your registry entirely, build your own composite:

```clojure
(require '[malli.core :as m]
         '[malli.registry :as mr])

(def my-registry
  (mr/composite-registry
   {:inst   (m/-simple-schema {:type :inst   :pred inst?})
    :number (m/-simple-schema {:type :number :pred number?})}
   (mr/schemas m/default-registry)))

(m/validate [:map [:x :number]] {:x 1} {:registry my-registry})
```

### What We Ignore

These Schema.core features are **not converted** and will throw:

| Feature | Reason |
|---------|--------|
| `s/defrecord` (record schemas) | Malli has its own record support |
| `s/protocol` (protocol schemas) | Not a validation concern |
| Java classes (`Color`, `File`, `Thread`) | Not a validation pattern |
| Protocol interfaces (`IFn`, `ISeq`) | Not a validation pattern |
| Mixed sets (`#{s/Bool s/Uuid s/Inst}`) | Use `:or` instead |
| Mixed vectors with literals (`[s/Str "foo" 42]`) | Use `:tuple` or `:or` |
| Custom `reify` schemas | No Malli equivalent |
| `s/Coercion` | Schemallic doesn't do coercion |

## `s/def`: One Macro, Three Behaviors

`s/def` dispatches on its argument shape:

| Form | Kind | Behavior |
|------|------|----------|
| `(s/def Name schema)` | Schema definition | Registers a reusable schema; value metadata → Malli properties |
| `(s/def name :- Schema value)` | Validated variable | Validates `value` against `Schema` at definition time; throws on failure |
| `(s/def name value)` | Regular variable | Plain `def`, no validation |

**Warning:** the third form — `(s/def x 42)` — is a *plain* `def`. It validates **nothing**. If you mean to validate a value against a schema you must use the `:-` form:

```clojure
(s/def x 42)              ;; regular var — no validation
(s/def x :- s/Int 42)     ;; validated var — ok
(s/def x :- s/Int "nope") ;; => throws ExceptionInfo
```

Forgetting the `:-` is easy when migrating from an un-annotated `def`; it fails **silently** (you get a plain var instead of a validation error), so check the arg shape when a validated variable doesn't seem to be enforcing anything.

## General map



## Usage

Schemallic re-exports everything you need from schema.core -- you can use it without requiring schema.core directly:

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

All schema.core types (`Int`, `Str`, `Bool`, etc.) and macros (`def`, `defn`, `optional-key`, etc.) are available under the `s/` alias.

## Source (/src)

### Protocols

Schemallic uses two protocols to decouple interface from implementation:

| Protocol | Namespace | Purpose |
|----------|-----------|---------|
| `SchemallicConverter` | `schemallic.converter.protocol` | Schema.core → Malli conversion |
| `SchemallicRegistry` | `internals.def-macro.protocol` | Macro-time schema storage |

**Why protocols?**

Both protocols solve the same problem: internals depend on the interface, not on the concrete implementation. This prevents circular dependencies (`converter.core` implements `SchemallicConverter`, `internals` consumes it - neither depends on the other) and enables custom backends without modifying the library.

- `SchemallicConverter` - swap conversion strategies (e.g., stricter validation, logging)
- `SchemallicRegistry` - swap storage backends (file-backed for AOT, in-memory for dev, distributed for multi-node)

Each protocol ships with a default implementation (`default-converter`, `default-registry`) and thin wrapper functions (`schema->malli`, `store-schema`, `lookup-schema`) that operate on the default instance. Users interact through the wrappers; the protocol is there for extensibility.

## Functions Convention

| Suffix | Meaning | Usage in lib | Examples |
|--------|---------|-------------|---------|
| `?`   | Predicate — returns boolean | type checks, shape detection, equality predicates | `malli-schema?`, `map-of-schema?`, `literal-value?` |
| `*`   | Internal helper — not part of public API | 21 — handler dispatchers, tree collectors, depth counters | `handle-map*`, `collect-leaf-types*`, `count-max-depth*` |
| `->`  | Conversion — transforms A to B | 10 — schema converters, key/depth resolvers, type mappers | `schema->malli`, `key->depth`, `literal->malli` |
| `!`   | Mutation — side-effectful/destructive variant | 0 — no mutation needed (pure functions throughout) | (not used in this lib) |

### Folders Naming Convention

| Style | Folders | Role |
|-------|---------|------|
| **Plural** | `checks/`, `internals/`, `transforms/`, `types/` | Foundational — collections of helpers, predicates and utilities consumed by the modules below |
| **Singular** | `comparator/`, `converter/`, `generator/`, `operator/` | Composed modules — each represents a single named capability, built on top of the plural layers |

Plural names signal *"a bag of related tools"*. Singular names signal *"one cohesive thing you call by name"*.

### Predicate Placement

Not every `?` function belongs in `checks/`. Domain decides placement:

| Situation | Where it lives | Example |
|-----------|---------------|---------|
| Type/system predicates (Schema types, Malli shapes, base values) | `checks/` | `malli-schema?`, `schema-primitive?`, `atomic-value?` |
| Module-internal shape detection | inside that module | `regex-schema?` in `comparator/schema.clj`, `map-of-schema?` in `checks/schema.clj` |

`checks/` is organized by domain (`schema.clj`, `malli.clj`, `base.clj`) — predicates live there by what they check, not by how many consumers they have. Modules are free to define their own internal predicates for module-specific logic.

## Testing (/test)

### Testing Structure

| Directory | Type | Contents | Assertions |
|-----------|------|----------|-----------|
| `unit/` | Module tests | 7 subdirs — checks, comparator, converter, generator, internals, operator, transforms | 2,998 |
| `integration/` | End-to-end | 4 subdirs — core, gen, malli, ops (mirrors src/) | 25,013 |
| `fixtures/models_*` | Schema variants | 7 plural-named dirs — constraint, data, failed, operated, transform, valued | — |

### Test Selectors

Defined in `project.clj` via `:test-selectors`. Run with `lein test :<selector>` or directly as `lein <selector>` (e.g. `lein generator`, `lein core`, `lein unit`):

**Unit**

| Selector | Namespace filter | Source module | Role | Assertions |
|----------|-----------------|---------------|------|-----------|
| `checks` | `unit.checks` | `src/checks` | Predicate / shape detection | — |
| `internals` | `unit.internals` | `src/internals` | Internal helpers | — |
| `transforms` | `unit.transforms` | `src/transforms` | Data transformation | — |
| `comparator` | `unit.comparator` | `src/comparator` | Comparison module | — |
| `converter` | `unit.converter` | `src/converter` | Conversion module | — |
| `generator` | `unit.generator` | `src/generator` | Generator module | — |
| `operator` | `unit.operator` | `src/operator` | Operator module | — |
| `unit` *(all)* | `schemallic.unit` | all above | Full unit suite | **2,998** |

**Integration**

| Selector | Namespace filter | Mirrors src | Role | Assertions |
|----------|-----------------|-------------|------|-----------|
| `core` | `integration.schemallic.core` | `src/core` | Core e2e | — |
| `gen` | `integration.schemallic.gen` | `src/gen` | Generator e2e | — |
| `malli` | `integration.schemallic.malli` | `src/malli` | Malli output e2e | — |
| `ops` | `integration.schemallic.ops` | `src/ops` | Operator e2e | — |
| `integration` *(all)* | `schemallic.integration` | all above | Full integration suite | **25,013** |

## Guidelines

## Contributing


## License

Copyright © David Saavedra (imitelis)

Distributed under the [Eclipse Public License 1.0](LICENSE).