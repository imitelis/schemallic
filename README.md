# schemallic <small>(/ https://github.com/imitelis/schemallic)</small> [![Project](https://img.shields.io/badge/project‑schemallic‑0e8a16?logo=github)](https://github.com/imitelis/schemallic)

[![Version](https://img.shields.io/badge/version-0.9.4-blue.svg)](https://github.com/imitelis/schemallic/releases/tag/v0.9.4)
[![CI](https://github.com/imitelis/schemallic/actions/workflows/ci.yml/badge.svg)](https://github.com/imitelis/schemallic/actions/workflows/ci.yml)
[![CD](https://github.com/imitelis/schemallic/actions/workflows/cd.yml/badge.svg)](https://github.com/imitelis/schemallic/actions/workflows/cd.yml)

`schemallic` = `schema` + `malli` + `pydantic`

Schemallic unifies `schema.core` contracts, `malli` machinery, and `pydantic`-like validations — plus *much more*.

Schemallic is a cross-ecosystem *schema* toolkit for Clojure: it keeps the `schema.core` syntax you already know, adds `pydantic`-style inline constraints, and runs validation, coercion and schema ops through `malli`. It generates random schemas and seeded data, compares and combines schemas, and offers *optional* `reitit` integration.

A *semantic bridge* between `schema.core` and `malli`.

## Installation

Leiningen:

```clojure
[io.github.imitelis/schemallic "0.9.4"]
```

`deps.edn`:

```clojure
io.github.imitelis/schemallic {:mvn/version "0.9.4"}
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
