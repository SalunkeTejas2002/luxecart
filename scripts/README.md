# LuxeCart Scripts

| Script | Description |
|--------|-------------|
| `dev/start-infra.ps1` / `.sh` | Docker: Postgres + Redis |
| `dev/start-backend.ps1` / `.sh` | Local Spring Boot services |
| `dev/start-frontend.ps1` / `.sh` | Vite dev server |

## Recommended local flow

1. `cp .env.example .env` (repository root)
2. `./scripts/dev/start-infra.ps1`
3. `./scripts/dev/start-backend.ps1` (Windows) or follow printed Maven commands
4. `./scripts/dev/start-frontend.ps1`
