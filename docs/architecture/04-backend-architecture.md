# 4. Backend architecture

## Platform stack

Java 17 · Spring Boot 3.x · Spring Cloud 2023.x · Maven multi-module · PostgreSQL · JPA/Hibernate · Spring Security + JWT

## Layered architecture (per service)

```mermaid
flowchart TB
    subgraph API
        CTRL[Controller]
        DTO_REQ[DTO Request]
        DTO_RES[DTO Response]
        VAL[Validation @Valid]
    end

    subgraph Application
        SVC[Service Interface]
        SVC_IMPL[Service Impl]
        MAP[Mapper]
    end

    subgraph Domain
        ENT[Entity]
        REPO[Repository]
    end

    subgraph Integration
        CLIENT[Feign Client]
        EVT[Event Publisher]
        REDIS[(Redis)]
    end

    CTRL --> VAL --> SVC_IMPL
    SVC_IMPL --> MAP --> ENT
    SVC_IMPL --> REPO
    SVC_IMPL --> CLIENT
    SVC_IMPL --> EVT
    SVC_IMPL --> REDIS
    REPO --> DB[(PostgreSQL)]
```

## Package conventions (example: order-service)

| Package | Contents |
|---------|----------|
| `controller` | REST endpoints, `@RequestMapping`, OpenAPI annotations |
| `service` | Interfaces defining use cases |
| `service.impl` | Transactions, orchestration, saga steps |
| `repository` | `JpaRepository`, custom `@Query` |
| `entity` | JPA entities, enums, embeddables |
| `dto.request` / `dto.response` | Records or Lombok DTOs |
| `mapper` | MapStruct mappers |
| `config` | Security, Feign, Redis, Jackson |
| `security` | `SecurityFilterChain` overrides if needed |
| `exception` | `GlobalExceptionHandler`, `BusinessException` |
| `util` | Date/money helpers |
| `validation` | `@Constraint` custom validators |
| `client` | `@FeignClient` interfaces |
| `event` | Domain events publish/subscribe |

## Maven multi-module layout

```
backend/parent/pom.xml          # Spring Boot parent, dependencyManagement, modules
backend/shared/common-lib/
backend/shared/security-lib/
backend/shared/event-contracts/
backend/infrastructure/*/
backend/services/*/
```

Each service `pom.xml` depends on:
- `spring-boot-starter-web`
- `spring-boot-starter-data-jpa`
- `spring-cloud-starter-netflix-eureka-client`
- `spring-cloud-starter-config`
- `spring-boot-starter-validation`
- `common-lib`, `security-lib` (as needed)

## API design standards

- Base path: `/api/v1/{resource}`
- Version in URL path (not header) for gateway routing clarity
- Standard envelope from `common-lib`:

```json
{
  "success": true,
  "data": { },
  "message": null,
  "timestamp": "2026-05-18T12:00:00Z",
  "correlationId": "uuid"
}
```

- Errors: RFC 7807-style `ProblemDetail` or custom `ApiError` with `code`, `fieldErrors`

## Transaction boundaries

- **Write operations**: `@Transactional` on service impl methods only
- **Read operations**: `@Transactional(readOnly = true)` for list/detail queries
- **Cross-service**: no distributed transactions; use saga + eventual consistency

## Security model (service level)

- Gateway validates JWT signature and expiry
- Services trust gateway-forwarded headers **only after** mTLS or internal network policy (production)
- Alternative: services re-validate JWT using shared public key from `security-lib`
- Method security: `@PreAuthorize("hasRole('ADMIN')")` on admin endpoints

## Exception handling

Central `GlobalExceptionHandler` in each service (or inherited pattern from `common-lib`):

| Exception | HTTP | Code |
|-----------|------|------|
| `ResourceNotFoundException` | 404 | `RESOURCE_NOT_FOUND` |
| `ValidationException` | 400 | `VALIDATION_ERROR` |
| `BusinessRuleException` | 409 | `BUSINESS_RULE_VIOLATION` |
| `UnauthorizedException` | 401 | `UNAUTHORIZED` |
| `AccessDeniedException` | 403 | `FORBIDDEN` |

## Inter-service communication

| Pattern | Use case |
|---------|----------|
| **Sync REST (OpenFeign)** | Get product price during checkout; validate user exists |
| **Async events** (Phase 4) | Order placed → notification, inventory commit |
| **Redis** | Cart cache, idempotency keys, rate limit counters |

## Config & profiles

| Profile | Purpose |
|---------|---------|
| `local` | Embedded/dev DB URLs, Eureka localhost |
| `docker` | Service hostnames from compose |
| `staging` / `prod` | Config Server + secrets manager |

## Observability hooks (planned)

- Spring Actuator: `/actuator/health`, `/actuator/prometheus`
- Correlation ID: `X-Correlation-Id` propagated Feign + logged in MDC
- Structured JSON logging (Logback)

## Service-specific notes

| Service | Special patterns |
|---------|------------------|
| auth-service | BCrypt, refresh token rotation, Redis session blacklist |
| cart-service | Redis primary for hot path; periodic DB sync |
| order-service | Saga state machine, outbox table for events |
| payment-service | Webhook idempotency, PCI scope minimization (no raw card storage) |
| inventory-service | Optimistic locking on stock rows |
| notification-service | Template engine, retry with DLQ |
