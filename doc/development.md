# Development

## Source (src/)

### Protocols

Schemallic uses three protocols to decouple interface from implementation:

| Protocol | Namespace | Purpose |
|----------|-----------|---------|
| `SchemallicConverter` | `schemallic.converter.protocol` | Schema -> Malli conversion |
| `SchemallicRegistry` | `schemallic.internals.def-macro.protocol` | Macro-time schema storage |
| `CoercionTransformer` | `schemallic.transforms.coercion` | Malli encode/decode/coerce transformer |

**Why protocols?**

All three protocols decouple interface from implementation. `schemallic.converter.core` implements `SchemallicConverter` and `schemallic.internals.*` consumes it; the internals depend on the protocol, not the concrete implementation. `SchemallicRegistry` keeps macro-time storage behind an interface.

- `SchemallicConverter` - swap conversion strategies (e.g., stricter validation, logging)
- `SchemallicRegistry` - swap storage backends (default atom registry today; custom backends are possible)
- `CoercionTransformer` - swap the transformer used for encoding, decoding and coercion

Each protocol ships with a default implementation (`default-converter`, `default-registry`, `default-coercion-transformer`) and thin wrapper functions (`convert`, `store-schema`, `lookup-schema`, `build-coercion-transformer`) that operate on the default instance. Users interact through the wrappers; the protocols are there for extensibility.

## Functions Convention

| Suffix | Meaning | Examples |
|--------|---------|----------|
| `?`   | Predicate — returns boolean | `malli-schema?`, `map-of-schema?`, `literal-value?` |
| `*`   | Internal helper — not part of public API | `handle-map*`, `collect-leaf-types*`, `count-max-depth*` |
| `->`  | Conversion — transforms A to B | `schema->malli`, `key->depth`, `literal->malli` |
| `!`   | Mutation — side-effectful/destructive variant | `store!` in `converter/cache.clj` (cache-only mutation) |

### Folders Naming Convention

| Style | Folders | Role |
|-------|---------|------|
| **Plural** | `checks/`, `internals/`, `props/`, `transforms/`, `types/` | Foundational — collections of helpers, predicates and utilities consumed by the modules below |
| **Singular** | `comparator/`, `converter/`, `generator/`, `operator/` | Composed modules — each represents a single named capability, built on top of the plural layers |
| **Singular support** | `error/` | Shared error types, messages and trail helpers |

Plural names signal *"a bag of related tools"*. Singular names signal *"one cohesive thing you call by name"*.

### Predicate Placement

Not every `?` function belongs in `checks/`. Domain decides placement:

| Situation | Where it lives | Example |
|-----------|---------------|---------|
| Type/system predicates (Schema types, Malli shapes, base values) | `checks/` | `malli-schema?`, `schema-primitive?`, `atomic-value?` |
| Module-internal shape detection | inside that module | `regex-schema?` in `comparator/schema.clj`, `map-of-schema?` in `checks/schema.clj` |

`checks/` is organized by domain (`schema.clj`, `malli.clj`, `base.clj`) — predicates live there by what they check, not by how many consumers they have. Modules are free to define their own internal predicates for module-specific logic.

## Testing (test/)

### Test conventions

- Namespace says what it is: `schemallic.unit.*` = unit, `schemallic.integration.schemallic.*` = integration, `schemallic.performance.*` = performance. Selectors key off it.
- Files: `<topic>_test.clj`. Performance: `<module>_bench_test.clj`. Helpers go in `aux/` or `helpers/`.
- `deftest` names end in `-test`. Integration test names start with the module: `core-`, `gen-`, `malli-`, `ops-`. Property specs end `-prop-test`. Performance tests end `-perf-test`.
- Property specs pin `:num-tests` and `:seed`. Use `silent-fixture`.
- A fixture law is one vector row in a `delay` named `<family>-sample`. Label first. Column order is the contract.
- Drive tests with `doseq`. One `testing` block per label. Assert both sides: valid passes, invalid fails, form matches, overrides win.
- Mark skipped cases in place: `;; N/A [scope]: why`. Scopes: `form`, `macro`, `runtime`, `ops`, `fail`.
- `Cnn` tags mark coverage groups. Fixture aliases: `s` schema, `m` malli, `v` valid, `i` invalid, `f` function, `d` data.
- Integration assertions compare values directly: `(= nil x)`, `(= false x)`.
- Keep fixture data fixed: fixed instants, UUIDs and seeds.

### Testing Structure

| Directory | Type | Contents |
|-----------|------|----------|
| `unit/` | Module tests | 9 subdirs — aux, checks, comparator, converter, error, generator, internals, operator, transforms |
| `integration/` | End-to-end | 4 subdirs — core, gen, malli, ops (mirrors src/) |
| `performance/` | Performance tests | aux and perf suites |
| `fixtures/` | Test data | models*, functions*, fn_schemas, helpers |

### Test Selectors

Defined in `project.clj` via `:test-selectors`. Run with `lein test :<selector>` or directly as `lein <selector>` (e.g. `lein generator`, `lein core`, `lein unit`, `lein performance`):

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

**Performance**
| Selector | Namespace filter | Mirrors src | Role |
|----------|-----------------|-------------|------|
| `performance` | `schemallic.performance` | N/A | Performance tests |

## CI

GitHub Actions workflows live in `.github/workflows/`.

| Workflow | Trigger | Jobs | Purpose |
|----------|---------|------|---------|
| `ci.yml` | push/PR to `main` or `master` | `lint`, `test`, `assertion`, `compile`, `build`, `deploy` | Main pipeline; `assertion` runs after `test`; `deploy` runs on `master` push only |
| `lint.yml` | reusable | `cljfmt`, `eastwood` | `lein lint-fix` clean-tree check and `lein eastwood` |
| `test.yml` | reusable | `unit`, `integration`, `performance` | Run test suites separately |
| `assertion.yml` | reusable | `unit`, `integration`, `performance` | Run each suite 10 times and fail on assertion-count drift as a determinism check, since generated/gen-related tests have been sensitive to non-determinism in the past |
| `compile.yml` | reusable | `compile` | `lein compile` |
| `build.yml` | reusable | `jar` | `lein pom` and `lein jar` |
| `deploy.yml` | reusable/manual | `clojars` | Deploy to Clojars when version/tag is not already released; requires `CLOJARS_USERNAME` and `CLOJARS_PASSWORD` secrets |
