# schemallic
#### /SKEE-muh-lik/

A Clojure library that converts [Schema](https://github.com/plumatic/schema) definitions to [Malli](https://github.com/metosin/malli) schemas, enabling seamless migration between these validation libraries.

## Missing
### Hard:
  *  Tests for docstring, docmap, with-meta and mixed for models
  *  Tests for optional-key and with nested layers
  *  `(optional-key :actions) []` causing issues when converted
  *  `hooks/` validation warnings in coding time
  *  Soft / precise funcs validation, warnings when removing the `(str v)` like from some funcs
  *  schemallic.gen gen-data-with-seed func, valid and invalid flags
  *  `core.def` cases missing
  *  sporadic `gen.gen-data` failures

### Medium:
  *  Proper `readme.md` carefully written docs
  *  Double check the `{:optional true}` and flags in the operator
  *  operator.patch func and ensure they all work with schemallic
  *  Schemallic tests for ops.equiv and ops.equal
  *  check src/ args for `internals` and `operator`
  *  Library versioning, `CD` releasing, maven checkout
  *  See if `gen-schema` can be optimized after full `ops` module
  *  `gen-edn` shouldn't be generating values as `#{Int}`

### To Cursor:
  *  Revisit vars and args names both in `src/` and `test/`
  *  Revisit test scenarios, symmetric tests (comparer, converter, internals, transforms)
  *  Revisit comments quality, `src/`
  *  Revisit test notation and assertion naming
  *  Rename `_`s from funcs and tests, name the ignored vars
  *  Double check the `func*` notation for internal funcs
  *  Funcs in param :keys destructuring and tests
  *  When to place error msgs in their own files and tests?
  *  More symmetry for `lein ops` tests

## Features

  *  Multiplication table for unit and integration tests
  *  folder`s` for internals, single for external modules

## What Works



### What We Ignore



## General map



## Usage



## Testing



## Guidelines


## Contributing


## License

Copyright © David Saavedra (imitelis)

Distributed under the [Eclipse Public License 1.0](LICENSE).