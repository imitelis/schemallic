# schemallic

[![Clojars](https://img.shields.io/clojars/v/io.github.imitelis/schemallic)](https://clojars.org/io.github.imitelis/schemallic)
[![Version](https://img.shields.io/badge/version-0.9.5-blue.svg)](https://github.com/imitelis/schemallic/releases/tag/v0.9.5)

[![Pronunciation](https://img.shields.io/badge/pronunciation-%2FSKEE--muh--lik%2F-0e8a16)](https://github.com/imitelis/schemallic)
[![License](https://img.shields.io/badge/license-EPL_1.0-0e8a16.svg)](https://opensource.org/licenses/EPL-1.0)
[![Language](https://img.shields.io/badge/language-Clojure-ff69b4.svg)](https://clojure.org)
[![Ecosystem](https://img.shields.io/badge/ecosystem-Schema%20%7C%20Malli%20%7C%20Reitit-8A2BE2)](https://github.com/imitelis/schemallic)
[![Inspired by](https://img.shields.io/badge/inspired%20by-Pydantic-e92063)](https://github.com/pydantic/pydantic)

[![GitHub](https://img.shields.io/badge/GitHub-imitelis%2Fschemallic-181717?logo=github)](https://github.com/imitelis/schemallic)
[![CI](https://github.com/imitelis/schemallic/actions/workflows/ci.yml/badge.svg)](https://github.com/imitelis/schemallic/actions/workflows/ci.yml)
[![CD](https://github.com/imitelis/schemallic/actions/workflows/cd.yml/badge.svg)](https://github.com/imitelis/schemallic/actions/workflows/cd.yml)
[![Last Commit](https://img.shields.io/github/last-commit/imitelis/schemallic)](https://github.com/imitelis/schemallic/commits)
[![Issues](https://img.shields.io/github/issues/imitelis/schemallic)](https://github.com/imitelis/schemallic/issues)
[![Contributors](https://img.shields.io/github/contributors/imitelis/schemallic)](https://github.com/imitelis/schemallic/graphs/contributors)
[![Stars](https://img.shields.io/github/stars/imitelis/schemallic)](https://github.com/imitelis/schemallic/stargazers)

`schemallic` = `schema` + `malli` + `pydantic`

Schemallic unifies `schema.core` contracts, `malli` machinery, and `pydantic`-like validations — plus *much more*.

Schemallic is a cross-ecosystem *schema* toolkit for Clojure: it keeps the `schema.core` syntax you already know, adds `pydantic`-style inline constraints, and runs validation, coercion and schema ops through `malli`. It generates random schemas and seeded data, compares and combines schemas, and offers *optional* `reitit` integration.

A *semantic bridge* between `schema.core` and `malli`.

## Installation

Leiningen:

```clojure
[io.github.imitelis/schemallic "0.9.5"]
```

`deps.edn`:

```clojure
io.github.imitelis/schemallic {:mvn/version "0.9.5"}
```

## Documentation

- [Introduction](doc/introduction.md)
- [Compatibility](doc/compatibility.md)
- [Development](doc/development.md)
- [Contributing](doc/contributing.md)
- [Changelog](CHANGELOG.md)

## License

Copyright © David Saavedra (imitelis)

Distributed under the [Eclipse Public License 1.0](LICENSE).
