# 6. Communication flow between services

## Communication matrix

| From → To | Protocol | Pattern | Example |
|-----------|----------|---------|---------|
| Browser → Gateway | HTTPS/REST | Sync | `GET /api/v1/products` |
| Gateway → Any service | HTTP (load-balanced via Eureka) | Sync | Routed by path prefix |
| order → inventory | Feign REST | Sync | Reserve stock |
| order → payment | Feign REST | Sync | Create payment intent |
| order → product | Feign REST | Sync | Validate SKU, fetch snapshot |
| order → user | Feign REST | Sync | Fetch shipping address |
| auth → user | Feign REST | Sync | Create profile on register |
| cart → product | Feign REST | Sync | Enrich line items with price/title |
| * → notification | Message queue (Phase 4) | Async | Order confirmation email |
| payment → order | Webhook + internal API | Async callback | Payment succeeded |

## Synchronous flows (checkout — critical path)

```mermaid
sequenceDiagram
    participant FE as Frontend
    participant GW as API Gateway
    participant CART as cart-service
    participant ORD as order-service
    participant INV as inventory-service
    participant PAY as payment-service
    participant PROD as product-service

    FE->>GW: POST /api/v1/orders/checkout
    GW->>ORD: forward (JWT)
    ORD->>CART: GET cart by userId
    ORD->>PROD: validate products & prices
    ORD->>INV: POST reserve
    alt reservation failed
        ORD-->>FE: 409 OUT_OF_STOCK
    end
    ORD->>PAY: POST payment intent
    ORD-->>FE: 201 Order PENDING_PAYMENT
    FE->>GW: confirm payment (client SDK)
    PAY->>ORD: webhook / internal callback
    ORD->>INV: confirm reservation
    ORD->>CART: clear cart
```

## Registration flow

```mermaid
sequenceDiagram
    participant FE as Frontend
    participant GW as API Gateway
    participant AUTH as auth-service
    participant USER as user-service

    FE->>GW: POST /api/v1/auth/register
    GW->>AUTH: register
    AUTH->>AUTH: persist credentials
    AUTH->>USER: POST /internal/profiles
    alt user-service fails
        AUTH->>AUTH: compensate delete credentials
    end
    AUTH-->>FE: tokens + userId
```

## Service discovery resolution

1. Feign client uses service name: `http://product-service/api/v1/...`
2. Ribbon/Spring Cloud LoadBalancer queries Eureka for healthy instances
3. Round-robin (or weighted) to pod/instance

## Internal vs public APIs

| Visibility | Path prefix | Auth |
|------------|-------------|------|
| Public | `/api/v1/**` | JWT via Gateway |
| Internal | `/internal/v1/**` | Service-to-service token or network policy |

Internal endpoints: not exposed through gateway routes.

## Event-driven flows (Phase 4+)

```mermaid
flowchart LR
    ORD[order-service] -->|OrderPlacedEvent| BUS[(Message Bus)]
    BUS --> NOTIF[notification-service]
    BUS --> INV[inventory-service]
    BUS --> ANALYTICS[future analytics]
```

**Outbox pattern** in order-service: write event to `outbox` table in same TX as order → poller publishes → marks sent.

## Resilience

| Mechanism | Application |
|-----------|-------------|
| Timeout | Feign connect 2s, read 5s (tune per call) |
| Retry | Idempotent GET only; never blind retry POST payment |
| Circuit breaker | Resilience4j on product-service calls from cart |
| Fallback | Cart shows cached product title if product-service down |
| Bulkhead | Separate thread pool for payment client in order-service |

## Idempotency

- **order-service**: `Idempotency-Key` header on checkout → stored 24h
- **payment-service**: provider event ID unique constraint
- **inventory-service**: reservation keyed by `orderId`

## API contract ownership

OpenAPI specs live in `docs/api/contracts/{service}.yaml`. Consumer-driven contract tests in CI (Phase 3).
