# Contributing

## PR Guidelines

- Keep it small. Keep it obvious. Keep the docs updated.
- README stays short. Deep material goes in `doc/`.
- No new dependency unless it is actually used.
- Prefer behavior-preserving changes. If behavior changes, say so in the commit and changelog.
- Use `fix:` for fixes, not `chore:`. Keep commit messages lowercase and boring: `fix:`, `feat:`, `docs:`, `refactor:`, `test:`.
- Pure helpers go in `checks/`, `props/` or `types/`. Error-raising macro helpers stay in `internals/defn_macro/`.
- Every new helper gets tests. Two focused test blocks are fine. Do not pad counts or assertions.
- One PR = one idea. Do not mix docs, refactors and behavior changes unless they belong together.
- Run `lein test` before opening a PR.
- For focused work, use selectors: `lein internals`, `lein checks`, `lein generator`, `lein operator`, etc.
- Run `lein lint-fix` and commit the formatting changes.
- Open the PR against `master` and let CI pass.
