## Source (/src)

### Protocols

Schemallic uses two protocols to decouple interface from implementation:

| Protocol | Namespace | Purpose |
|----------|-----------|---------|
| `SchemallicConverter` | `schemallic.converter.protocol` | Schema.core -> Malli conversion |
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

| Directory | Type | Contents |
|-----------|------|----------|
| `unit/` | Module tests | 7 subdirs — checks, comparator, converter, generator, internals, operator, transforms |
| `integration/` | End-to-end | 4 subdirs — core, gen, malli, ops (mirrors src/) |
| `fixtures/models_*` | Schema variants | 7 plural-named dirs — constraint, data, failed, operated, transform, valued |

### Test Selectors

Defined in `project.clj` via `:test-selectors`. Run with `lein test :<selector>` or directly as `lein <selector>` (e.g. `lein generator`, `lein core`, `lein unit`):

**Unit**

| Selector | Namespace filter | Source module | Role |
|----------|-----------------|---------------|------|
| `checks` | `unit.checks` | `src/checks` | Predicate / shape detection |
| `internals` | `unit.internals` | `src/internals` | Internal helpers |
| `transforms` | `unit.transforms` | `src/transforms` | Data transformation |
| `comparator` | `unit.comparator` | `src/comparator` | Comparison module |
| `converter` | `unit.converter` | `src/converter` | Conversion module |
| `generator` | `unit.generator` | `src/generator` | Generator module |
| `operator` | `unit.operator` | `src/operator` | Operator module |
| `unit` | `schemallic.unit` | all above | *(all)* |

**Integration**

| Selector | Namespace filter | Mirrors src | Role |
|----------|-----------------|-------------|------|
| `core` | `integration.schemallic.core` | `src/core` | Core e2e |
| `gen` | `integration.schemallic.gen` | `src/gen` | Generator e2e |
| `malli` | `integration.schemallic.malli` | `src/malli` | Malli output e2e |
| `ops` | `integration.schemallic.ops` | `src/ops` | Operator e2e |
| `integration` | `schemallic.integration` | all above | *(all)* |

## Guidelines

## Contributing
