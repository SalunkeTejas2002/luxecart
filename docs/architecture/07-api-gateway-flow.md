# 7. API Gateway flow

## Role

The **api-gateway** (Spring Cloud Gateway) is the single north-south entry point: TLS termination, routing, authentication, rate limiting, CORS, and request logging.

## Request lifecycle

```mermaid
flowchart LR
    REQ[Client Request] --> CORS[CORS Filter]
    CORS --> LOG[Logging + Correlation ID]
    LOG --> RL[Rate Limiter]
    RL --> JWT[JWT Authentication Filter]
    JWT --> ROUTE[Route Predicate Match]
    ROUTE --> LB[LoadBalancer via Eureka]
    LB --> SVC[Target Microservice]
    SVC --> RES[Response]
    RES --> JWT
```

## Route configuration (conceptual)

| Path pattern | Target service | Auth required |
|--------------|----------------|---------------|
| `/api/v1/auth/**` | auth-service | Public (except `/me`) |
| `/api/v1/users/**` | user-service | USER |
| `/api/v1/products/**` | product-service | Public read; ADMIN write |
| `/api/v1/cart/**` | cart-service | USER or guest header |
| `/api/v1/orders/**` | order-service | USER |
| `/api/v1/payments/**` | payment-service | USER |
| `/api/v1/inventory/**` | inventory-service | ADMIN |
| `/api/v1/reviews/**` | review-service | Public read; USER write |
| `/api/v1/wishlist/**` | wishlist-service | USER |
| `/api/v1/notifications/**` | notification-service | USER (own) / ADMIN |

Routes defined in Config Server: `api-gateway.yml` for environment-specific URIs.

## Filter chain order

1. **GlobalFilter — CorrelationId**: generate or forward `X-Correlation-Id`
2. **CorsWebFilter**: allow frontend origin from config
3. **RequestRateLimiter**: Redis-backed per IP / per user (post-auth)
4. **AuthenticationFilter**:
   - Whitelist: `POST /api/v1/auth/login`, `register`, `refresh`, `GET /api/v1/products/**`
   - Extract `Authorization: Bearer`
   - Validate signature (RSA public key from auth-service JWKS)
   - Populate `X-User-Id`, `X-Roles` headers for downstream (optional; services still validate)
5. **RouteToRequestUrlFilter** → **ReactiveLoadBalancerClientFilter**

## Gateway ↔ Eureka

- Gateway registers as `api-gateway` (optional) or runs stateless behind K8s ingress
- `lb://product-service` resolves via Eureka `DiscoveryClient`

## Error handling at gateway

| Condition | Response |
|-----------|----------|
| No route match | 404 `ROUTE_NOT_FOUND` |
| Invalid/expired JWT | 401 `TOKEN_INVALID` |
| Rate limit exceeded | 429 `RATE_LIMIT_EXCEEDED` |
| Downstream timeout | 504 `SERVICE_UNAVAILABLE` |
| Circuit open | 503 `CIRCUIT_OPEN` |

## CORS policy

```
Allowed-Origin: ${FRONTEND_URL}
Allowed-Methods: GET, POST, PUT, PATCH, DELETE, OPTIONS
Allowed-Headers: Authorization, Content-Type, X-Correlation-Id, Idempotency-Key
Expose-Headers: X-Correlation-Id
```

## Security headers (response)

- `X-Content-Type-Options: nosniff`
- `X-Frame-Options: DENY`
- `Strict-Transport-Security` (production)

## Port & deployment

| Environment | Gateway port |
|-------------|----------------|
| Local | 8080 |
| Docker compose | 8080 published |
| Production | 443 via Ingress → gateway:8080 |

## Config Server integration

```yaml
# api-gateway.yml (in config-server)
spring:
  cloud:
    gateway:
      routes:
        - id: product-service
          uri: lb://product-service
          predicates:
            - Path=/api/v1/products/**
          filters:
            - StripPrefix=0
```

## Why gateway validates JWT

- Reject unauthenticated traffic before it hits domain services (cost + security)
- Centralize public vs protected path rules
- Services perform secondary checks for role-based operations

See [JWT authentication flow](08-jwt-authentication-flow.md).
