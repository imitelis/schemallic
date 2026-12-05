# Changelog
All notable changes to this project will be documented in this file. This change log follows the conventions of [keepachangelog.com](http://keepachangelog.com/).

## [Unreleased]

## [0.9.5] - 2026-12-05
### Added
- CI/CD pipeline overhaul: bump-gated Clojars deploy and targeted release tags
- Version and Clojars badges added to README

### Changed
- Namespaces renamed from kondo to macros_kondo; integration tests flattened to flat namespace structure
- clj-kondo arity and def fixes applied; clj-kondo config export DRY'd; CI/CD jobs reorganized with concurrency groups added
- Badges updated: version and Clojars badges refreshed for 0.9.5 release

## [0.9.4] - 2026-11-28
### Added
- Published the first Clojars release under `io.github.imitelis/schemallic`.

### Changed
- Published Maven coordinates are now `io.github.imitelis/schemallic`.
- Split CI/CD with bump-gated Clojars deploy and automatic tag/GitHub Release.

## [0.9.3] - 2026-11-28
### Changed
- Normalized numeric fixture names and cleaned fixture formatting/comments.
- Corrected docs and docstrings across source and tests.

## [0.9.2] - 2026-11-22
### Added
- Clojars deploy workflow for published GitHub releases.
- Library jar packaging in CI.

### Changed
- Split complex internal helpers across focused namespaces without changing behavior.
- Expanded focused unit coverage for argument parsing/validation, destructuring, collection generation, and schema operations.
- Documented test/fixture conventions and corrected public docstring examples.

### Fixed
- Fixed lingering lint formatting issues.

## [0.9.1] - 2026-11-21
### Added
- Test and fixture hardening across comparator, converter, generator, and operator suites.

## [0.9.0] - 2026-08-22
### Added
- Arrow-schema integration coverage.

## Release history

All tagged releases.

### 0.1.x

| Tag | Commit | Date | Scope |
|---|---|---|---|
| `v0.1.0` | [`c87b59f`](https://github.com/imitelis/schemallic/tree/v0.1.0) | 2025-11-15 | Initial Schema to Malli bridge |
| `v0.1.1` | [`fd3efbf`](https://github.com/imitelis/schemallic/tree/v0.1.1) | 2025-11-27 | Constrained schema support |

### 0.2.x

| Tag | Commit | Date | Scope |
|---|---|---|---|
| `v0.2.0` | [`d508cf2`](https://github.com/imitelis/schemallic/tree/v0.2.0) | 2025-11-30 | Generative and performance test coverage |
| `v0.2.1` | [`cb5269e`](https://github.com/imitelis/schemallic/tree/v0.2.1) | 2025-12-07 | Validated defn macro |
| `v0.2.2` | [`beb1c9a`](https://github.com/imitelis/schemallic/tree/v0.2.2) | 2025-12-20 | Generator and EDN data generation |

### 0.3.x

| Tag | Commit | Date | Scope |
|---|---|---|---|
| `v0.3.0` | [`eac3212`](https://github.com/imitelis/schemallic/tree/v0.3.0) | 2025-12-29 | Stabilized generator and converter coverage |
| `v0.3.1` | [`29d61ff`](https://github.com/imitelis/schemallic/tree/v0.3.1) | 2026-01-10 | Multi-arity and validated def values |
| `v0.3.2` | [`87a04f7`](https://github.com/imitelis/schemallic/tree/v0.3.2) | 2026-01-17 | Seeded gen-data |

### 0.4.x

| Tag | Commit | Date | Scope |
|---|---|---|---|
| `v0.4.0` | [`9c45e82`](https://github.com/imitelis/schemallic/tree/v0.4.0) | 2026-02-01 | Meta models and typed macro surface |
| `v0.4.1` | [`b54afba`](https://github.com/imitelis/schemallic/tree/v0.4.1) | 2026-03-02 | schemallic.malli namespace |
| `v0.4.2` | [`904df83`](https://github.com/imitelis/schemallic/tree/v0.4.2) | 2026-03-03 | Comparer API |
| `v0.4.3` | [`8d18379`](https://github.com/imitelis/schemallic/tree/v0.4.3) | 2026-03-04 | schemallic.ops module |
| `v0.4.4` | [`cfe03f3`](https://github.com/imitelis/schemallic/tree/v0.4.4) | 2026-03-04 | Optional-key conversion |
| `v0.4.5` | [`b9d16c0`](https://github.com/imitelis/schemallic/tree/v0.4.5) | 2026-03-07 | MalliFormatError type |

### 0.5.x

| Tag | Commit | Date | Scope |
|---|---|---|---|
| `v0.5.0` | [`12a5651`](https://github.com/imitelis/schemallic/tree/v0.5.0) | 2026-03-14 | Modular API restructure |
| `v0.5.1` | [`77bb880`](https://github.com/imitelis/schemallic/tree/v0.5.1) | 2026-05-24 | Operator patch and ops compatibility |
| `v0.5.2` | [`a7456d4`](https://github.com/imitelis/schemallic/tree/v0.5.2) | 2026-05-31 | Development hooks |

### 0.6.x

| Tag | Commit | Date | Scope |
|---|---|---|---|
| `v0.6.0` | [`3f98c1e`](https://github.com/imitelis/schemallic/tree/v0.6.0) | 2026-06-03 | Integration test module layout |
| `v0.6.1` | [`3b0755b`](https://github.com/imitelis/schemallic/tree/v0.6.1) | 2026-07-05 | Type system refactor |
| `v0.6.2` | [`1b502a6`](https://github.com/imitelis/schemallic/tree/v0.6.2) | 2026-07-05 | Shared def/defn registry |
| `v0.6.3` | [`b6cd62f`](https://github.com/imitelis/schemallic/tree/v0.6.3) | 2026-07-08 | Comparator naming |
| `v0.6.4` | [`69aefe4`](https://github.com/imitelis/schemallic/tree/v0.6.4) | 2026-07-08 | SchemaConverter protocol |

### 0.7.x

| Tag | Commit | Date | Scope |
|---|---|---|---|
| `v0.7.0` | [`94abc85`](https://github.com/imitelis/schemallic/tree/v0.7.0) | 2026-07-08 | Converter dispatch and dependency inversion |
| `v0.7.1` | [`c241c15`](https://github.com/imitelis/schemallic/tree/v0.7.1) | 2026-07-09 | Pydantic-style props |
| `v0.7.2` | [`e715066`](https://github.com/imitelis/schemallic/tree/v0.7.2) | 2026-07-11 | AtomRegistry protocol |
| `v0.7.3` | [`ea676d8`](https://github.com/imitelis/schemallic/tree/v0.7.3) | 2026-07-13 | fn-schema for s/=> |
| `v0.7.4` | [`bd5d073`](https://github.com/imitelis/schemallic/tree/v0.7.4) | 2026-07-16 | Malli humanize support |
| `v0.7.5` | [`663a4ab`](https://github.com/imitelis/schemallic/tree/v0.7.5) | 2026-07-19 | Full schema.core macro compatibility |
| `v0.7.6` | [`389ea38`](https://github.com/imitelis/schemallic/tree/v0.7.6) | 2026-07-20 | Props module |
| `v0.7.7` | [`0cdbbec`](https://github.com/imitelis/schemallic/tree/v0.7.7) | 2026-07-24 | Defn destructuring support |
| `v0.7.8` | [`38adba8`](https://github.com/imitelis/schemallic/tree/v0.7.8) | 2026-07-25 | Single public registry |

### 0.8.x

| Tag | Commit | Date | Scope |
|---|---|---|---|
| `v0.8.0` | [`b4fa68e`](https://github.com/imitelis/schemallic/tree/v0.8.0) | 2026-08-06 | Feature surface and performance coverage |
| `v0.8.1` | [`f24e1d9`](https://github.com/imitelis/schemallic/tree/v0.8.1) | 2026-08-06 | Recursive schemas |
| `v0.8.2` | [`2b0d575`](https://github.com/imitelis/schemallic/tree/v0.8.2) | 2026-08-07 | Standard and typed errors |
| `v0.8.3` | [`71480ee`](https://github.com/imitelis/schemallic/tree/v0.8.3) | 2026-08-09 | Compile-time return-type checker |
| `v0.8.4` | [`6762dde`](https://github.com/imitelis/schemallic/tree/v0.8.4) | 2026-08-11 | Isolated default registry |
| `v0.8.5` | [`23ce7bb`](https://github.com/imitelis/schemallic/tree/v0.8.5) | 2026-08-14 | Native Malli constraint messages |
| `v0.8.6` | [`a93eff7`](https://github.com/imitelis/schemallic/tree/v0.8.6) | 2026-08-15 | Decode and coerce modules |
| `v0.8.7` | [`77ca72d`](https://github.com/imitelis/schemallic/tree/v0.8.7) | 2026-08-16 | Rich error context |
| `v0.8.8` | [`6515208`](https://github.com/imitelis/schemallic/tree/v0.8.8) | 2026-08-17 | Serialization wrappers |

### 0.9.x

See detailed sections above: [0.9.4](#094---2026-11-28), [0.9.3](#093---2026-11-28), [0.9.2](#092---2026-11-22), [0.9.1](#091---2026-11-21), [0.9.0](#090---2026-08-22).

[Unreleased]: https://github.com/imitelis/schemallic/compare/v0.9.4...HEAD
[0.9.4]: https://github.com/imitelis/schemallic/compare/v0.9.3...v0.9.4
[0.9.3]: https://github.com/imitelis/schemallic/compare/v0.9.2...v0.9.3
[0.9.2]: https://github.com/imitelis/schemallic/compare/v0.9.1...v0.9.2
[0.9.1]: https://github.com/imitelis/schemallic/compare/v0.9.0...v0.9.1
[0.9.0]: https://github.com/imitelis/schemallic/releases/tag/v0.9.0
