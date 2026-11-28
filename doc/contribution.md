# Contributing

## PR Guidelines

- Keep it small. Keep it obvious. Keep the docs updated.
- README stays short. Deep material goes in `doc/`.
- No new dependency unless it is actually used.
- Prefer behavior-preserving changes. If behavior changes, say so in the commit.
- Use `fix:` for fixes, not `chore:`. Keep commit messages lowercase and boring: `fix:`, `feat:`, `docs:`, `refactor:`, `test:`.
- Pure helpers go in `checks/`, `props/` or `types/`. Error-raising macro helpers stay in `internals/defn_macro/`.
- Every new helper gets tests. Two focused test blocks are fine. Do not pad counts or assertions.
- One PR = one idea. Do not mix docs, refactors and behavior changes unless they belong together.
- Run `lein test` before opening a PR.
- For focused work, use selectors: `lein internals`, `lein checks`, `lein generator`, `lein operator`, etc.
- Run `lein lint-fix` and commit the formatting changes.
- Open the PR against `master` and let CI pass.
- Do not change `project.clj` or `CHANGELOG.md` in a regular PR. Changelog entries are written when a version is cut.

## CI

GitHub Actions workflows live in `.github/workflows/`.

| Workflow | Trigger | Jobs | Purpose |
|----------|---------|------|---------|
| `ci.yml` | push/PR to `master` | `lint`, `test`, `assertion`, `compile`, `build` | Main pipeline; `assertion` runs after `test`; never deploys |
| `lint.yml` | reusable | `cljfmt`, `drift`, `eastwood` | `lein lint-fix` clean-tree check, drift guard and `lein eastwood` |
| `test.yml` | reusable | `unit`, `integration`, `performance` | Run test suites separately |
| `assertion.yml` | reusable | `unit`, `integration`, `performance` | Run each suite 10 times and fail on assertion-count drift as a determinism check, since generated/gen-related tests have been sensitive to non-determinism in the past |
| `compile.yml` | reusable | `compile` | `lein compile` |
| `build.yml` | reusable | `jar` | `lein pom` and `lein jar` |
| `release.yml` | push to `master` | `guard`, `lint`, `test`, `assertion`, `compile`, `build`, `deploy` | Deploys only when the head commit starts with `bump:` and changes only the release files |
| `deploy.yml` | reusable | `clojars` | Deploy to Clojars when version/tag is not already released; requires `CLOJARS_USERNAME` and `CLOJARS_PASSWORD` secrets |

## Releases

One release covers any number of merged PRs. Versions are cut in a separate release PR that contains no code and changes only:

- `project.clj`: the version on the first line, exactly one step above the previous version
- `CHANGELOG.md`: a dated `## [X.Y.Z]` section with change categories and entries, its link reference, and an updated `[Unreleased]` compare link
- `README.md`: every version reference

Title the PR `bump: patch`, `bump: minor` or `bump: major` (`bump: fix` is an alias for patch) and squash-merge it into `master`. A merge commit loses the prefix and will not deploy.

`release.yml` runs on pushes to `master`. Commits without the `bump:` prefix skip every job but the guard. A `bump:` commit is validated, then reruns lint, tests and build before publishing to Clojars. An invalid bump fails CI and publishes nothing. Tags and GitHub Releases are not created yet; `deploy.yml` only checks that the version is not already released.
