# Commit conventions

LuxeCart follows [Conventional Commits](https://www.conventionalcommits.org/) for readable history and automated changelogs.

## Format

```
<type>(<scope>): <short description>

[optional body]

[optional footer]
```

## Types

| Type | Use for |
|------|---------|
| `feat` | New feature |
| `fix` | Bug fix |
| `docs` | Documentation only |
| `style` | Formatting, no logic change |
| `refactor` | Code change without feature/fix |
| `perf` | Performance improvement |
| `test` | Tests |
| `build` | Build / Maven / npm |
| `ci` | GitHub Actions, pipelines |
| `chore` | Tooling, deps, misc |
| `revert` | Revert a commit |

## Scopes (examples)

- `frontend`, `gateway`, `auth`, `product`, `discovery`, `config`
- `docker`, `docs`, `deps`

## Examples

```
feat(auth): add refresh token rotation
fix(gateway): correct product route predicate spacing
docs(readme): update local startup instructions
ci: add Maven cache to backend workflow
chore(deps): bump spring boot to 3.3.5
```

## Rules

- Subject line ≤ 72 characters, imperative mood ("add" not "added")
- Reference issues in footer: `Closes #42`
- One logical change per commit when possible
- Do not commit `.env`, secrets, or `target/` / `node_modules/`

## Branch naming

| Pattern | Purpose |
|---------|---------|
| `main` | Production-ready |
| `develop` | Integration |
| `feature/<ticket>-<slug>` | Features |
| `fix/<ticket>-<slug>` | Bug fixes |
| `chore/<slug>` | Maintenance |
