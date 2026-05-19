# 10. Recommended dependencies

> Versions managed in `backend/parent/pom.xml` BOM during implementation. Listed for planning only — no POM files generated yet.

## Maven parent (`backend/parent/pom.xml`)

```xml
<!-- Spring BOM -->
spring-boot-starter-parent: 3.2.x
spring-cloud-dependencies: 2023.0.x

<!-- Shared version properties -->
java.version: 17
mapstruct.version: 1.5.5.Final
flyway.version: (from Boot)
jjwt.version: 0.12.x
springdoc.version: 2.3.x
```

## Infrastructure modules

### api-gateway
- `spring-cloud-starter-gateway`
- `spring-cloud-starter-netflix-eureka-client`
- `spring-cloud-starter-config`
- `spring-boot-starter-data-redis-reactive` (rate limiting)
- `spring-boot-starter-actuator`
- `spring-boot-starter-oauth2-resource-server` (JWT validation)

### discovery-server
- `spring-cloud-starter-netflix-eureka-server`

### config-server
- `spring-cloud-config-server`
- `spring-cloud-starter-netflix-eureka-client`

## Shared libraries

### common-lib
- `spring-boot-starter-web` (provided scope for DTOs)
- `jakarta.validation-api`
- `jackson-annotations`
- `lombok` (optional)

### security-lib
- `spring-boot-starter-security`
- `jjwt-api`, `jjwt-impl`, `jjwt-jackson`

### event-contracts
- `jackson-databind`
- (future) `spring-kafka` event serializers

## Domain services (each)

**Core**
- `spring-boot-starter-web`
- `spring-boot-starter-data-jpa`
- `spring-boot-starter-validation`
- `spring-boot-starter-actuator`
- `spring-cloud-starter-netflix-eureka-client`
- `spring-cloud-starter-config`
- `spring-cloud-starter-openfeign`
- `spring-cloud-starter-loadbalancer`
- `postgresql` (runtime)
- `flyway-core`
- `lombok` (optional, provided)
- `mapstruct`, `mapstruct-processor`

**Security** (all except auth — lighter)
- `spring-boot-starter-security`
- `spring-boot-starter-oauth2-resource-server`
- `luxecart-security-lib`

**Docs**
- `springdoc-openapi-starter-webmvc-ui`

**Testing**
- `spring-boot-starter-test`
- `spring-security-test`
- `testcontainers` (postgresql, junit-jupiter)

## Service-specific additions

| Service | Extra dependencies |
|---------|-------------------|
| auth-service | `spring-boot-starter-data-redis`, BCrypt (included in security) |
| cart-service | `spring-boot-starter-data-redis` |
| product-service | `spring-boot-starter-data-redis`, `spring-boot-starter-cache` |
| payment-service | Provider SDK (Stripe Java), `spring-retry` |
| notification-service | `spring-boot-starter-mail`, (future) Twilio SDK |
| order-service | `spring-retry`, Resilience4j |

## Resilience (order, cart, payment)

- `spring-cloud-starter-circuitbreaker-resilience4j`
- `resilience4j-spring-boot3`

## Frontend (`package.json` — planned)

**dependencies**
```json
{
  "react": "^18.3.x",
  "react-dom": "^18.3.x",
  "react-router-dom": "^6.23.x",
  "@reduxjs/toolkit": "^2.2.x",
  "react-redux": "^9.1.x",
  "axios": "^1.7.x",
  "framer-motion": "^11.x",
  "clsx": "^2.x",
  "tailwind-merge": "^2.x"
}
```

**devDependencies**
```json
{
  "vite": "^5.x",
  "@vitejs/plugin-react": "^4.x",
  "tailwindcss": "^3.4.x",
  "postcss": "^8.x",
  "autoprefixer": "^10.x",
  "typescript": "^5.x",
  "@types/react": "^18.x",
  "eslint": "^9.x",
  "vitest": "^1.x",
  "@playwright/test": "^1.x"
}
```

## Docker base images (recommended)

| Image | Tag |
|-------|-----|
| Eclipse Temurin | `17-jre-alpine` (services) |
| Node | `20-alpine` (frontend build) |
| Nginx | `alpine` (frontend serve) |
| PostgreSQL | `16-alpine` |
| Redis | `7-alpine` |

## What we intentionally exclude (initial phases)

- Spring Data MongoDB (unless reviews need document store later)
- GraphQL (REST first for gateway simplicity)
- Keycloak (custom JWT in auth-service for learning/control)
