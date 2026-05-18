# schemallic
#### /SKEE-muh-lik/

A Clojure library that converts [Schema](https://github.com/plumatic/schema) definitions to [Malli](https://github.com/metosin/malli) schemas, enabling seamless migration between these validation libraries.

## Missing
### Hard:
  *  Tests for docstring, docmap, with-meta and mixed for models
  *  Tests for optional-key and with nested layers
  *  Funcs in param :keys destructuring and tests
  *  `(optional-key :actions) []` causing issues when converted
  *  some gen tests sporadically failing `lein gen`, ensure deterministic tests cases (same number of assertions)
  *  `hooks/` validation warnings in coding time
  *  Soft / precise funcs validation, warnings when removing the `(str v)` like from some funcs
  *  schemallic.gen gen-data-with-seed func, valid and invalid flags
  *  After major `src.generator` refactor `schemallic.gen.models-schema-test`
 not starting
  *  `core.def` cases missing
  *  sporadic `models-data-generated-validation-test` failures

### Medium:
  *  Proper `readme.md` carefully written docs
  *  Double check the `{:optional true}` and flags in the operator
  *  operator.patch func and ensure they all work with schemallic
  *  `operators/` and new operator funcs with tests
  *  Schemallic tests for ops.equiv and ops.equal
  *  check src/ args for `internals` and `operator`
  *  Library versioning, `CD` releasing, maven checkout

### To Cursor:
  *  Revisit vars and args names both in `src/` and `test/`
  *  Revisit test scenarios, symmetric tests
  *  Revisit comments quality, `src/`
  *  Revisit test notation and assertion naming
  *  Rename `_`s from funcs and tests, name the ignored vars
  *  Double check the `func*` notation for internal funcs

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