# schemallic
#### /SKEE-muh-lik/

A Clojure library that converts [Schema](https://github.com/plumatic/schema) definitions to [Malli](https://github.com/metosin/malli) schemas, enabling seamless migration between these validation libraries.

## Missing
### Hard:
  *  Tests for docstring and mixed for models
  *  Tests for optional-key and with nested layers
  *  Soft / precise funcs validation, warnings when removing the `(str v)` like from some funcs

### Medium:
  *  Proper `readme.md` carefully written docs
  *  Double check the `{:optional true}` and flags in the operator
  *  check src/ args for `internals` and `operator`
  *  Library versioning, `CD` releasing, maven checkout
  *  Check nested funcs and singular funcs need

## Features

### Closed Maps by Default

Maps default to closed (`:closed true`) — extra keys are rejected unless explicitly opted out:

```clojure
(s/def User {:id s/Int :name s/Str})

(m/validate User {:id 1 :name "Alice"})              ;; => true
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

**How it flows:**

The conversion from Schema map to Malli:
| Source | → | Malli |
|--------|---|-------|
| `^{:min 18} s/Int` | → | `[:int {:min 18}]` |
| `^{:positive true :even true} s/Int` | → | `[:and :int [:fn pos?] [:fn even?]]` |
| `^{:min 1 :max 50 :re #"^[A-Z]"} s/Str` | → | `[:and :string {:min 1 :max 50} [:fn #"^[A-Z]"]]` |
| `^{:doc "A name"} s/Str` | → | `[:string {:doc "A name"}]` |

## What Works



### What We Ignore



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
| `SchemaConverter` | `schemallic.protocol` | Schema.core → Malli conversion |
| `SchemaRegistry` | `internals.def-macro.registry` | Macro-time schema storage |

**Why protocols?**

Both protocols solve the same problem: internals depend on the interface, not on the concrete implementation. This prevents circular dependencies (`converter.core` implements `SchemaConverter`, `internals` consumes it - neither depends on the other) and enables custom backends without modifying the library.

- `SchemaConverter` - swap conversion strategies (e.g., stricter validation, logging)
- `SchemaRegistry` - swap storage backends (file-backed for AOT, in-memory for dev, distributed for multi-node)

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
| `unit/` | Module tests | 7 subdirs — checks, comparator, converter, generator, internals, operator, transforms | 1,310 |
| `integration/` | End-to-end | 4 subdirs — core, gen, malli, ops (mirrors src/) | 9,037 |
| `fixtures/models_*` | Schema variants | 7 plural-named dirs — data, failed, operated, performed, valued | — |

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
| `unit` *(all)* | `schemallic.unit` | all above | Full unit suite | **1,310** |

**Integration**

| Selector | Namespace filter | Mirrors src | Role | Assertions |
|----------|-----------------|-------------|------|-----------|
| `core` | `integration.schemallic.core` | `src/core` | Core e2e | — |
| `gen` | `integration.schemallic.gen` | `src/gen` | Generator e2e | — |
| `malli` | `integration.schemallic.malli` | `src/malli` | Malli output e2e | — |
| `ops` | `integration.schemallic.ops` | `src/ops` | Operator e2e | — |
| `integration` *(all)* | `schemallic.integration` | all above | Full integration suite | **9,037** |

## Guidelines

## Contributing


## License

Copyright © David Saavedra (imitelis)

Distributed under the [Eclipse Public License 1.0](LICENSE).