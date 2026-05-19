# Development setup

## Prerequisites

| Tool | Version |
|------|---------|
| JDK | 17 |
| Node.js | 20 LTS |
| Docker | 24+ (optional, recommended) |
| Git | 2.x |

## 1. Clone & environment files

```bash
git clone <repo-url> luxecart && cd luxecart
cp .env.example .env
cp backend/.env.example backend/.env
cp frontend/luxecart-web/.env.example frontend/luxecart-web/.env
```

See [environment-variables.md](./environment-variables.md) for all variables.

## 2. Infrastructure (Postgres + Redis)

```powershell
# Windows
.\scripts\dev\start-infra.ps1
```

```bash
# macOS / Linux
chmod +x scripts/dev/*.sh
./scripts/dev/start-infra.sh
```

## 3. Backend

```powershell
cd backend
.\mvnw.cmd clean package -DskipTests
.\scripts\dev\start-backend.ps1   # from repo root
```

Or Docker full stack:

```bash
docker compose -f docker/compose/docker-compose.dev.yml up --build
```

## 4. Frontend

```powershell
.\scripts\dev\start-frontend.ps1
```

Open http://localhost:5173 — API via gateway http://localhost:8080

## 5. Verify

| Check | URL |
|-------|-----|
| Eureka | http://localhost:8761 |
| Gateway health | http://localhost:8080/actuator/health |
| Auth Swagger | http://localhost:8081/swagger-ui.html |
| Product Swagger | http://localhost:8083/swagger-ui.html |

## Profiles

| Profile | Purpose |
|---------|---------|
| `dev` | Local development logging |
| `local` | Gateway without Redis (optional) |
| `docker` | Container networking |
| `prod` | Production logging & actuator exposure |

Activate: `SPRING_PROFILES_ACTIVE=dev,local`
