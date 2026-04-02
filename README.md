# schemallic
#### /SKEE-muh-lik/

A Clojure library that converts [Schema](https://github.com/plumatic/schema) definitions to [Malli](https://github.com/metosin/malli) schemas, enabling seamless migration between these validation libraries.

## Missing
  *  Proper `readme.md` carefully written docs
  *  Remove `_`s from funcs and tests, name the ignored vars
  *  Double check the `func*` notation for internal funcs
  *  Double check the `{:optional true}` and flags in the operator
  *  operator.patch func and ensure they all work with schemallic
  *  schemallic.internals.defn-macro strongly typed
  *  Double check internals.def-macro.error types
  *  Tests for docstring, docmap, with-meta and mixed for models
  *  Tests for optional-key and with nested layers
  *  Funcs in param :keys destructuring and tests
  *  `(optional-key :actions) []` causing issues when converted
  *  `operators/` and new operator funcs with tests
  *  Schemallic tests for ops.equiv and ops.equal
  *  some gen tests sporadically failing `lein gen` and `lein generator`, ensure deterministic tests cases (same number of assertions)
  *  `hooks/` validation warnings in coding time
  *  Soft / precise funcs validation, warnings when removing the `(str v)` like from some funcs
  *  schemallic.gen gen-data-with-seed func, valid and invalid flags
  *  Library versioning, `CD` releasing, maven checkout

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