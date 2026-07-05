# schemallic
#### /SKEE-muh-lik/

A Clojure library that converts [Schema](https://github.com/plumatic/schema) definitions to [Malli](https://github.com/metosin/malli) schemas, enabling seamless migration between these validation libraries.

## Missing
### Hard:
  *  Tests for docstring, docmap, with-meta and mixed for models
  *  Tests for optional-key and with nested layers
  *  Soft / precise funcs validation, warnings when removing the `(str v)` like from some funcs
  *  `core.def` define metadata case

### Medium:
  *  Proper `readme.md` carefully written docs
  *  Double check the `{:optional true}` and flags in the operator
  *  check src/ args for `internals` and `operator`
  *  Library versioning, `CD` releasing, maven checkout
  *  Check nested funcs and singular funcs need

## Features

  *  Multiplication table for unit and integration tests
  *  folder`s` for internals, single for external modules

## What Works



### What We Ignore



## General map



## Usage

## Testing



## Function Conventions

| Suffix | Meaning | Usage in lib | Examples |
|--------|---------|-------------|---------|
| `?`   | Predicate — returns boolean | 35 — type checks, shape detection, equality predicates | `malli-schema?`, `map-of-schema?`, `literal-value?` |
| `*`   | Internal helper — not part of public API | 21 — handler dispatchers, tree collectors, depth counters | `handle-map*`, `collect-leaf-types*`, `count-max-depth*` |
| `->`  | Conversion — transforms A to B | 10 — schema converters, key/depth resolvers, type mappers | `schema->malli`, `key->depth`, `literal->malli` |
| `!`   | Mutation — side-effectful/destructive variant | 0 — no mutation needed (pure functions throughout) | (not used in this lib) |

## Guidelines

## Contributing


## License

Copyright © David Saavedra (imitelis)

Distributed under the [Eclipse Public License 1.0](LICENSE).