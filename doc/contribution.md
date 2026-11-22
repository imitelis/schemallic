# Contribution

## PR Guidelines

- Keep it small. Keep it obvious. Keep doc updated.
- README stays short. Deep stuff goes in `doc/`.
- No new dependency unless it is actually used.
- Prefer behavior-preserving commits. If behavior changes, say it in the commit and changelog.
- Pure helpers go in `checks/` or `types/`. Error-raising macro helpers stay in `internals/defn_macro/`.
- Every new helper gets tests. Two focused test blocks are fine. Don't pad counts or assertions.
- Commit messages stay lowercase and boring: `fix:`, `feat:`, `docs:`, `refactor:`, `test:`.

## Contributing

- Run `lein test` before opening a PR.
- For focused work, use selectors: `lein internals`, `lein checks`, `lein generator`, `lein operator`, etc.
- Run `lein lint-fix` and commit the formatting changes.
- Add tests with the change. No fake tests to make numbers look nice.
- One PR = one idea. Don't mix docs, refactors, and behavior changes unless they belong together.
- Open the PR against the `master` branch and let CI pass.
