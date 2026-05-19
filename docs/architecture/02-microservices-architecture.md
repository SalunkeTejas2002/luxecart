# 2. Microservices architecture

## System context

LuxeCart decomposes the e-commerce domain into **bounded contexts**, each deployed as an independent Spring Boot service. Clients never call services directly; all traffic enters through the **API Gateway**.

```mermaid
flowchart TB
    subgraph Clients
        WEB[React SPA]
        ADMIN[Admin Dashboard]
    end

    subgraph Edge
        GW[API Gateway]
    end

    subgraph Platform
        EUREKA[Eureka Discovery]
        CONFIG[Config Server]
        REDIS[(Redis)]
    end

    subgraph DomainServices
        AUTH[auth-service]
        USER[user-service]
        PROD[product-service]
        CART[cart-service]
        ORD[order-service]
        PAY[payment-service]
        INV[inventory-service]
        NOTIF[notification-service]
        REV[review-service]
        WISH[wishlist-service]
    end

    subgraph Data
        PG[(PostgreSQL per service)]
    end

    WEB --> GW
    ADMIN --> GW
    GW --> EUREKA
    GW --> AUTH & USER & PROD & CART & ORD & PAY & INV & NOTIF & REV & WISH
    AUTH & USER & PROD & CART & ORD & PAY & INV & NOTIF & REV & WISH --> EUREKA
    AUTH & USER & PROD & CART & ORD & PAY & INV & NOTIF & REV & WISH --> CONFIG
    CART & AUTH & PROD --> REDIS
    AUTH & USER & PROD & CART & ORD & PAY & INV & NOTIF & REV & WISH --> PG
```

## Service responsibilities

| Service | Responsibility | Key aggregates |
|---------|------------------|----------------|
| **discovery-server** | Service registry; health-aware routing | — |
| **config-server** | Centralized externalized configuration | — |
| **api-gateway** | Routing, rate limiting, JWT validation, CORS | — |
| **auth-service** | Login, register, refresh, token issuance, password reset | Credential, RefreshToken |
| **user-service** | Profiles, addresses, preferences, roles (read) | UserProfile, Address |
| **product-service** | Catalog, categories, brands, pricing, search metadata | Product, Category, Brand |
| **cart-service** | Guest & user carts, line items, promos (session) | Cart, CartItem |
| **order-service** | Checkout orchestration, order lifecycle, saga coordinator | Order, OrderItem |
| **payment-service** | Payment intents, provider webhooks, refunds | Payment, Transaction |
| **inventory-service** | Stock levels, reservations, release on cancel | Stock, Reservation |
| **notification-service** | Email/SMS/push templates & delivery | NotificationLog |
| **review-service** | Product reviews, ratings, moderation | Review |
| **wishlist-service** | Saved items per user | Wishlist, WishlistItem |

## Bounded context boundaries

- **Catalog vs commerce**: `product-service` is read-heavy and cache-friendly; `cart-service` and `order-service` reference products by ID only (no embedded product duplication except denormalized snapshots on orders).
- **Auth vs user**: `auth-service` owns credentials and tokens; `user-service` owns PII and profile data. Registration triggers an async or synchronous call to create a profile.
- **Order saga**: `order-service` orchestrates `inventory-service` (reserve) → `payment-service` (charge) → confirm or compensate.

## Deployment units

Each service = **one JVM process**, **one PostgreSQL schema/database**, **one Docker image**, independently versioned and scaled.

## Cross-cutting platform services

| Concern | Where handled |
|---------|---------------|
| Authentication | Gateway (JWT parse) + auth-service (issue/validate) |
| Authorization | Gateway (route rules) + services (method-level `@PreAuthorize`) |
| Configuration | Config Server + Spring Cloud Bus (optional) |
| Discovery | Eureka client in every service |
| Caching | Redis at gateway (optional), cart, product, auth sessions |
| Observability | Micrometer + Prometheus, distributed tracing (Zipkin/Jaeger) — Phase 5 |

## Why this decomposition

- **Independent scaling**: Product catalog and cart traffic spike differently than payment.
- **Team ownership**: Teams can own 2–3 services with clear APIs.
- **Failure isolation**: Payment outage does not take down product browsing.
- **Technology flexibility**: Notification service can later adopt a queue-heavy stack without touching catalog.

See also: [Service communication](06-service-communication.md), [API Gateway flow](07-api-gateway-flow.md).
