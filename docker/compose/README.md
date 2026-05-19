# Docker Compose

| File | Purpose |
|------|---------|
| `docker-compose.infra.yml` | **Ready** — Eureka, Config Server, API Gateway, Redis |
| `docker-compose.dev.yml` | Planned — adds Postgres + domain services |
| `docker-compose.prod.yml` | Planned — production-like stack (Phase 5) |

## Run infrastructure

From repository root:

```bash
docker compose -f docker/compose/docker-compose.infra.yml up --build
```

See [backend/README.md](../../backend/README.md) for ports, health checks, and startup order.
