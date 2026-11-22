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

[Unreleased]: https://github.com/imitelis/schemallic/compare/v0.9.1...HEAD
[0.9.1]: https://github.com/imitelis/schemallic/compare/v0.9.0...v0.9.1
[0.9.0]: https://github.com/imitelis/schemallic/releases/tag/v0.9.0
