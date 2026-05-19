# LuxeCart

Enterprise-grade luxury e-commerce platform — **Spring Boot 3 microservices** backend and **React (Vite)** storefront.

[![CI](https://github.com/YOUR_ORG/luxecart/actions/workflows/ci.yml/badge.svg)](https://github.com/YOUR_ORG/luxecart/actions/workflows/ci.yml)

## Repository structure

```
LuxeCart/
├── .github/workflows/       # CI/CD (Maven + Vite)
├── backend/                 # Spring Cloud microservices
│   ├── discovery-server/    # Eureka :8761
│   ├── config-server/       # Config :8888
│   ├── api-gateway/         # Gateway :8080
│   ├── auth-service/        # Auth :8081
│   └── product-service/     # Catalog :8083
├── frontend/luxecart-web/   # React SPA :5173
├── docker/compose/          # Dev, infra, prod compose files
├── config/environments/     # Env templates (dev / prod)
├── docs/                    # Architecture, API, development guides
└── scripts/dev/             # Local startup helpers
```

## Quick start

```bash
# 1. Environment
cp .env.example .env
cp frontend/luxecart-web/.env.example frontend/luxecart-web/.env

# 2. Full stack (Docker)
docker compose -f docker/compose/docker-compose.dev.yml up --build

# 3. Frontend only (API must be reachable)
cd frontend/luxecart-web && npm install && npm run dev
```

**Scripts (Windows):** `.\scripts\dev\start-infra.ps1` → `start-backend.ps1` → `start-frontend.ps1`

## URLs (local)

| Service | URL |
|---------|-----|
| Storefront | http://localhost:5173 |
| API Gateway | http://localhost:8080 |
| Eureka | http://localhost:8761 |

## Documentation

| Topic | Link |
|-------|------|
| Local setup | [docs/development/setup.md](docs/development/setup.md) |
| Environment variables | [docs/development/environment-variables.md](docs/development/environment-variables.md) |
| API & Postman | [docs/api/README.md](docs/api/README.md) |
| Commit conventions | [docs/COMMIT_CONVENTIONS.md](docs/COMMIT_CONVENTIONS.md) |
| Contributing | [CONTRIBUTING.md](CONTRIBUTING.md) |
| Backend | [backend/README.md](backend/README.md) |
| Frontend | [frontend/luxecart-web/README.md](frontend/luxecart-web/README.md) |
| Architecture | [docs/architecture/](docs/architecture/) |

## Tech stack

- **Backend:** Java 17, Spring Boot 3.3, Spring Cloud, PostgreSQL, Redis, JWT
- **Frontend:** React 18, Vite, Redux Toolkit, Tailwind CSS, Framer Motion
- **Ops:** Docker Compose, GitHub Actions, Eureka, Spring Cloud Config

## License

Proprietary — LuxeCart. All rights reserved.
