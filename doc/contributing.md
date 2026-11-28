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
- Open the PR against `master` and let CI pass. `master` is protected: changes land only through PRs with the CI checks green.
- Do not change `project.clj` or `CHANGELOG.md` in a regular PR. Changelog entries are written when a version is cut.

## CI/CD

GitHub Actions workflows live in `.github/workflows/`. CI checks PRs; CD checks master pushes and owns releasing. Both reuse the same check workflows.

| Workflow | Trigger | Jobs | Purpose |
|----------|---------|------|---------|
| `ci.yml` | PR to `master` | `lint`, `test`, `assertion`, `compile`, `build`, `guard` | Checks always run; `guard` validates `bump:` PRs only; never deploys |
| `cd.yml` | push to `master` | `lint`, `test`, `assertion`, `compile`, `build`, `guard`, `deploy`, `release` | Checks first; `guard` and `deploy` only when the head commit starts with `bump:`; `release` calls `release.yml` after deploy succeeds |
| `guard.yml` | reusable | `check` | Validates the bump commit and outputs `release` and `version` |
| `lint.yml` | reusable | `cljfmt`, `drift`, `eastwood` | `lein lint-fix` clean-tree check, drift guard and `lein eastwood` |
| `test.yml` | reusable | `unit`, `integration`, `performance` | Run test suites separately |
| `assertion.yml` | reusable | `unit`, `integration`, `performance` | Run each suite 10 times and fail on assertion-count drift as a determinism check, since generated/gen-related tests have been sensitive to non-determinism in the past |
| `compile.yml` | reusable | `compile` | `lein compile` |
| `build.yml` | reusable | `jar` | `lein pom` and `lein jar` |
| `deploy.yml` | reusable | `clojars` | Deploy to Clojars when version/tag is not already released; requires `CLOJARS_USERNAME` and `CLOJARS_PASSWORD` secrets; outputs `version` |
| `release.yml` | reusable | `release` | Create a `vX.Y.Z` tag and GitHub Release from the bump commit; idempotent |

## Releases

One release covers any number of merged PRs. Versions are cut in a separate release PR that contains no code and changes only:

- `project.clj`: the version on the first line, exactly one step above the previous version
- `CHANGELOG.md`: a dated `## [X.Y.Z]` section with change categories and entries, its link reference, and an updated `[Unreleased]` compare link
- `README.md`: every version reference

Title the PR `bump: patch`, `bump: minor` or `bump: major` (`bump: fix` is an alias for patch) and squash-merge it into `master`. A merge commit loses the prefix and will not deploy.

### Which bump?

| Title | From `1.4.2` | Use when |
|-------|--------------|----------|
| `bump: fix` / `bump: patch` | `1.4.3` | Backwards-compatible bug fix or internal change |
| `bump: minor` | `1.5.0` | Backwards-compatible feature |
| `bump: major` | `2.0.0` | Incompatible API change or first stable release |

Major version zero is unstable by SemVer: during `0.x`, `minor` is commonly used for API changes too. `guard.yml` enforces only the arithmetic — the exact next step from the previous version — not the reason for the choice.

`ci.yml` runs the checks on every PR to `master`, then calls `guard.yml` when the PR title starts with `bump:`. PR guard is validation only: PRs never deploy, and non-bump PRs skip it without failing. `cd.yml` runs the checks again on master pushes, then calls `guard.yml` when the head commit starts with `bump:` before deploying. A valid bump publishes to Clojars; an invalid one fails CI/CD and publishes nothing. Once the deploy job succeeds, `cd.yml` calls `release.yml` with the deployed version to create a `vX.Y.Z` tag and GitHub Release from the bump commit; the step is idempotent and skips when the release already exists. `deploy.yml` checks the tag and Clojars version before publishing.
