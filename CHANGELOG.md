# Change Log
All notable changes to this project will be documented in this file. This change log follows the conventions of [keepachangelog.com](http://keepachangelog.com/).

## [Unreleased]
### Added
- Clojars deploy workflow for published GitHub releases.
- Library jar packaging in CI.

### Changed
- Split complex internal helpers across focused namespaces without changing behavior.
- Expanded focused unit coverage for argument parsing/validation, destructuring, collection generation, and schema operations.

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
| `v0.1.0` | [`1517244`](https://github.com/imitelis/schemallic/commit/1517244621f3f8ab560bb06058f8007069238ef0) | 2025-11-15 | Initial Schema to Malli bridge |
| `v0.1.1` | [`89d1f1e`](https://github.com/imitelis/schemallic/commit/89d1f1eca5bbb02c9d5587084661c8482df4a981) | 2025-11-27 | Constrained schema support |

### 0.2.x

| Tag | Commit | Date | Scope |
|---|---|---|---|
| `v0.2.0` | [`3448241`](https://github.com/imitelis/schemallic/commit/3448241071204228c0c8c53722d797c3df127be4) | 2025-11-30 | Generative and performance test coverage |
| `v0.2.1` | [`ade7215`](https://github.com/imitelis/schemallic/commit/ade72152d7f5907059efd3e2cbff27fc4f7ff7c4) | 2025-12-07 | Validated defn macro |
| `v0.2.2` | [`95a47e1`](https://github.com/imitelis/schemallic/commit/95a47e10a611135b8a18b2104ea92e0edcebf569) | 2025-12-20 | Generator and EDN data generation |

### 0.3.x

| Tag | Commit | Date | Scope |
|---|---|---|---|
| `v0.3.0` | [`961500a`](https://github.com/imitelis/schemallic/commit/961500a7a6fdddec3a5a0daed0b7c9b912ed260a) | 2025-12-29 | Stabilized generator and converter coverage |
| `v0.3.1` | [`1a67c4e`](https://github.com/imitelis/schemallic/commit/1a67c4ef10c644ce41d63e9bb504556e9a2efcc5) | 2026-01-10 | Multi-arity and validated def values |
| `v0.3.2` | [`f30ce1e`](https://github.com/imitelis/schemallic/commit/f30ce1e5cfedd43b2c9df41879278246a9c53847) | 2026-01-17 | Seeded gen-data |

### 0.4.x

| Tag | Commit | Date | Scope |
|---|---|---|---|
| `v0.4.0` | [`c983e21`](https://github.com/imitelis/schemallic/commit/c983e21b1cebf98fd66e34eb65c7d7b84a9da0b7) | 2026-02-01 | Meta models and typed macro surface |
| `v0.4.1` | [`a5478f5`](https://github.com/imitelis/schemallic/commit/a5478f5cae0e9d4bb24c7b2c87385eb0a5b56d44) | 2026-03-02 | schemallic.malli namespace |
| `v0.4.2` | [`8c3dd45`](https://github.com/imitelis/schemallic/commit/8c3dd4564082a158ccbb37403d8a024d47047652) | 2026-03-03 | Comparer API |
| `v0.4.3` | [`5391063`](https://github.com/imitelis/schemallic/commit/5391063c4d629f0350ca263e6770036804edea90) | 2026-03-04 | schemallic.ops module |
| `v0.4.4` | [`5ae5598`](https://github.com/imitelis/schemallic/commit/5ae5598c3138a104238a8e54191269e5f79f556f) | 2026-03-04 | Optional-key conversion |
| `v0.4.5` | [`0bdea32`](https://github.com/imitelis/schemallic/commit/0bdea328476b26f8614c6de95d669703820baf3f) | 2026-03-07 | MalliFormatError type |

### 0.5.x

| Tag | Commit | Date | Scope |
|---|---|---|---|
| `v0.5.0` | [`2ce5211`](https://github.com/imitelis/schemallic/commit/2ce521195347d4d94d8d2d61f598c93b3c995e82) | 2026-03-14 | Modular API restructure |
| `v0.5.1` | [`f2980ff`](https://github.com/imitelis/schemallic/commit/f2980ff58a15b54c1a93fab266a7c5c2ad8b8160) | 2026-05-24 | Operator patch and ops compatibility |
| `v0.5.2` | [`4c3ab29`](https://github.com/imitelis/schemallic/commit/4c3ab29fcbd0e219295245f0a063b796b5839ca9) | 2026-05-31 | Development hooks |

### 0.6.x

| Tag | Commit | Date | Scope |
|---|---|---|---|
| `v0.6.0` | [`16ae0a5`](https://github.com/imitelis/schemallic/commit/16ae0a57b7d97c604fa4cfe17145080e9ff5dc5a) | 2026-06-03 | Integration test module layout |
| `v0.6.1` | [`a0434f4`](https://github.com/imitelis/schemallic/commit/a0434f492f25ae5edcb439c96ae27b069a984c63) | 2026-07-05 | Type system refactor |
| `v0.6.2` | [`db360a1`](https://github.com/imitelis/schemallic/commit/db360a1544c56809aa4744614bb3ee0023910a1e) | 2026-07-05 | Shared def/defn registry |
| `v0.6.3` | [`5a9891e`](https://github.com/imitelis/schemallic/commit/5a9891ef5c8135e37ac55e1440f34729357768e2) | 2026-07-08 | Comparator naming |
| `v0.6.4` | [`d4481dc`](https://github.com/imitelis/schemallic/commit/d4481dc9b4a9ebddf3fddc3a295a399b58d9402a) | 2026-07-08 | SchemaConverter protocol |

### 0.7.x

| Tag | Commit | Date | Scope |
|---|---|---|---|
| `v0.7.0` | [`035f6ab`](https://github.com/imitelis/schemallic/commit/035f6abfe97fcba4468d8f5ab98ebb3a88afb01e) | 2026-07-08 | Converter dispatch and dependency inversion |
| `v0.7.1` | [`2887454`](https://github.com/imitelis/schemallic/commit/288745481c0955bc0ffada52ce0edb31fda4419c) | 2026-07-09 | Pydantic-style props |
| `v0.7.2` | [`668df16`](https://github.com/imitelis/schemallic/commit/668df168701b249715f755b37a7ea82d70971c26) | 2026-07-11 | AtomRegistry protocol |
| `v0.7.3` | [`d91759d`](https://github.com/imitelis/schemallic/commit/d91759d8ba8fda76227452a5482d87f4c449265e) | 2026-07-13 | fn-schema for s/=> |
| `v0.7.4` | [`6d2dc21`](https://github.com/imitelis/schemallic/commit/6d2dc214d00043ffddb4873dd99eb1275060afdc) | 2026-07-16 | Malli humanize support |
| `v0.7.5` | [`123af4e`](https://github.com/imitelis/schemallic/commit/123af4ebae9b2dee17fe7e3f23d1d47440a54d35) | 2026-07-19 | Full *Schema.core* macro compatibility |
| `v0.7.6` | [`da8f595`](https://github.com/imitelis/schemallic/commit/da8f5951144029f5d07671e49932cba8cf17dc8c) | 2026-07-20 | Props module |
| `v0.7.7` | [`4ba417c`](https://github.com/imitelis/schemallic/commit/4ba417cfd0498f2f13d0812e58a9443af75e5298) | 2026-07-24 | Defn destructuring support |
| `v0.7.8` | [`868c5e1`](https://github.com/imitelis/schemallic/commit/868c5e1f740eb3d3e5b9b4adca98d81d35abaa3b) | 2026-07-25 | Single public registry |

### 0.8.x

| Tag | Commit | Date | Scope |
|---|---|---|---|
| `v0.8.0` | [`6a28fd3`](https://github.com/imitelis/schemallic/commit/6a28fd3e16128f91ab81a9e7d85e686ad66fb3bf) | 2026-08-06 | Feature surface and performance coverage |
| `v0.8.1` | [`c7b751d`](https://github.com/imitelis/schemallic/commit/c7b751dceabdde2840e7f44b00cc8ba59e4f1c89) | 2026-08-06 | Recursive schemas |
| `v0.8.2` | [`5425332`](https://github.com/imitelis/schemallic/commit/54253321d75329dfb6fe6c39d6a69ea02ba62fff) | 2026-08-07 | Standard and typed errors |
| `v0.8.3` | [`471732b`](https://github.com/imitelis/schemallic/commit/471732b3b05f9659cc58e20dba81899eb65b2004) | 2026-08-09 | Compile-time return-type checker |
| `v0.8.4` | [`24c31a7`](https://github.com/imitelis/schemallic/commit/24c31a795df6a7d79ced49510081f570b3b569aa) | 2026-08-11 | Isolated default registry |
| `v0.8.5` | [`e50ed5a`](https://github.com/imitelis/schemallic/commit/e50ed5a27c8ebe284905cb47833aea8d03ec1556) | 2026-08-14 | Native Malli constraint messages |
| `v0.8.6` | [`c409af6`](https://github.com/imitelis/schemallic/commit/c409af60a7a7615fc18c689dff1f9f978dd75613) | 2026-08-15 | Decode and coerce modules |
| `v0.8.7` | [`0bfd660`](https://github.com/imitelis/schemallic/commit/0bfd6606cfd8e094cc89c980cdda01804d442f0f) | 2026-08-16 | Rich error context |
| `v0.8.8` | [`0995430`](https://github.com/imitelis/schemallic/commit/09954303dd54c34c7a95326f2f2157b0b07d1d8c) | 2026-08-17 | Serialization wrappers |

### 0.9.x

| Tag | Commit | Date | Scope |
|---|---|---|---|
| `v0.9.0` | [`7f42075`](https://github.com/imitelis/schemallic/commit/7f42075b2153c62742ad0888bbdf56de04a595ad) | 2026-08-22 | Arrow-schema integration coverage |
| `v0.9.1` | [`04e93d4`](https://github.com/imitelis/schemallic/commit/04e93d4b07ef31b28b35abedb0cdb2e5419e2b95) | 2026-11-21 | Test and fixture hardening |

[Unreleased]: https://github.com/imitelis/schemallic/compare/v0.9.1...HEAD
[0.9.1]: https://github.com/imitelis/schemallic/compare/v0.9.0...v0.9.1
[0.9.0]: https://github.com/imitelis/schemallic/releases/tag/v0.9.0
