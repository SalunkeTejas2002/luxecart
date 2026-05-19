# LuxeCart Backend

Production-ready **Spring Boot 3** microservices (Java 17, Maven Wrapper).

## Services

| Service | Port | Description |
|---------|------|-------------|
| discovery-server | 8761 | Eureka service registry |
| config-server | 8888 | Central configuration (native) |
| api-gateway | 8080 | Spring Cloud Gateway, JWT filter |
| auth-service | 8081 | Authentication, JWT, PostgreSQL |
| product-service | 8083 | Catalog, search, Redis cache |

## Prerequisites

- JDK 17
- PostgreSQL 16 (`luxecart_auth`, `luxecart_product`)
- Redis 7 (product-service)
- Docker (optional)

## Environment

```bash
cp .env.example .env
# Or export variables from config/environments/development.env.example
```

Key variables: `DB_*`, `JWT_SECRET`, `EUREKA_HOST`, `CONFIG_SERVER_HOST`, `REDIS_HOST`.

See [../docs/development/environment-variables.md](../docs/development/environment-variables.md).

## Build

```powershell
.\mvnw.cmd clean package -DskipTests
```

```bash
./mvnw clean verify
```

## Run locally (order matters)

1. Postgres + Redis: `..\scripts\dev\start-infra.ps1`
2. `.\mvnw.cmd -pl discovery-server spring-boot:run`
3. `.\mvnw.cmd -pl config-server spring-boot:run`
4. `.\mvnw.cmd -pl api-gateway spring-boot:run "-Dspring-boot.run.profiles=local"`
5. `.\mvnw.cmd -pl auth-service spring-boot:run`
6. `.\mvnw.cmd -pl product-service spring-boot:run`

Or: `docker compose -f ../docker/compose/docker-compose.dev.yml up --build`

## Profiles

| Profile | Usage |
|---------|--------|
| `dev` | Debug logging (config-server `application-dev.yml`) |
| `prod` | Production logging & actuator |
| `docker` | Container hostnames |
| `local` | Gateway without Redis (optional) |

`SPRING_PROFILES_ACTIVE=dev,docker`

## Logging

- Shared levels: `config-server/src/main/resources/config/application-dev.yml` / `application-prod.yml`
- Reference Logback XML: [config/logging/logback-spring.xml](config/logging/logback-spring.xml) (copy into `src/main/resources` per service if file logging is needed)

## API (via gateway)

All clients use **http://localhost:8080**

- `/api/v1/auth/**`
- `/api/v1/products/**`, `/api/v1/categories/**`

Swagger: auth `:8081/swagger-ui.html`, product `:8083/swagger-ui.html`

## Docker

Each service has a multi-stage `Dockerfile`. Build context: `backend/`.

```bash
docker build -f discovery-server/Dockerfile .
```

`.dockerignore` at `docker/.dockerignore` (used when context is `backend/`).

## CI

GitHub Actions runs `./mvnw clean verify` on push/PR — see [../.github/workflows/ci.yml](../.github/workflows/ci.yml).
