# Contributing to LuxeCart

Thank you for contributing. This project uses a lightweight, industry-standard workflow.

## Getting started

1. Read [docs/development/setup.md](docs/development/setup.md)
2. Copy `.env.example` files — never commit secrets
3. Create a branch from `develop`: `feature/<issue>-<short-description>`

## Commits

Follow [docs/COMMIT_CONVENTIONS.md](docs/COMMIT_CONVENTIONS.md) (Conventional Commits).

## Pull requests

- Keep PRs focused and small when possible
- Fill out the [PR template](.github/PULL_REQUEST_TEMPLATE.md)
- Ensure CI passes (backend Maven + frontend build)
- Update docs if you change APIs, env vars, or ports

## Code standards

- **Backend:** Java 17, Spring Boot 3, REST under `/api/v1/`
- **Frontend:** React 18, JSX, Redux Toolkit, Tailwind
- Run formatters/linters before pushing

## Questions

Open a GitHub issue with the `question` label for architecture or setup help.
