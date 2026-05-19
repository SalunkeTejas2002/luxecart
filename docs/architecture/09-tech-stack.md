# 9. Tech stack explanation

## Frontend

| Technology | Purpose in LuxeCart |
|------------|----------------------|
| **React 18** | Component-based UI; concurrent features for smooth catalog browsing |
| **Vite** | Fast dev server, optimized production bundles, native ESM |
| **Tailwind CSS** | Utility-first styling; consistent design tokens; small CSS output |
| **Redux Toolkit** | Predictable global state (auth, cart, checkout); DevTools debugging |
| **React Router v6** | Declarative routing, nested layouts, lazy-loaded admin routes |
| **Axios** | HTTP client with interceptors for JWT attach/refresh |
| **Framer Motion** | Page transitions, cart animations, polished luxury brand feel |
| **TypeScript** | Type safety across API DTOs and components (recommended) |

## Backend

| Technology | Purpose in LuxeCart |
|------------|----------------------|
| **Java 17** | LTS; records, sealed classes, performance |
| **Spring Boot 3** | Auto-config, production-ready defaults, native observability |
| **Spring Cloud** | Gateway, Eureka, Config, OpenFeign, LoadBalancer |
| **Spring Security** | Authentication filters, method security, CORS integration |
| **JWT (jjwt / Nimbus)** | Stateless access tokens between SPA and services |
| **PostgreSQL** | ACID relational store per service |
| **Hibernate/JPA** | ORM, migrations via Flyway companion |
| **Maven** | Multi-module builds, dependency BOM, CI reproducibility |
| **MapStruct** | Compile-time DTO mapping (no reflection overhead) |
| **Lombok** | Reduce boilerplate in entities/DTOs (optional) |
| **Flyway** | Versioned schema migrations |
| **OpenFeign** | Declarative REST clients between services |
| **Redis** | Cart cache, JWT blacklist, rate limits, product cache |

## Infrastructure

| Technology | Purpose in LuxeCart |
|------------|----------------------|
| **Spring Cloud Gateway** | Reactive edge router, filters, SSL offload partner |
| **Netflix Eureka** | Service registry and health-based discovery |
| **Spring Cloud Config** | Git/native-backed centralized YAML |
| **Docker** | Container images per service; compose for local stack |
| **Docker Compose** | Dev orchestration: Postgres, Redis, all services |
| **GitHub Actions** | CI build, test, image push (planned) |

## Future additions (roadmap)

| Technology | When | Why |
|------------|------|-----|
| Kafka / RabbitMQ | Phase 4 | Async domain events |
| Kubernetes + Helm | Phase 5 | Production orchestration |
| Prometheus + Grafana | Phase 5 | Metrics dashboards |
| Elasticsearch | Phase 6 | Full-text product search |
| Stripe / Adyen SDK | Phase 3 | Payment provider |

## Stack cohesion

- **SPA ↔ Gateway**: REST/JSON only; no direct service URLs exposed to browser
- **Gateway ↔ Services**: HTTP + Eureka `lb://` — same stack as Feign internal calls
- **Config + Discovery**: Services boot with `spring.application.name` and pull config before accepting traffic

## Version alignment (target)

| Component | Version |
|-----------|---------|
| Java | 17 |
| Spring Boot | 3.2.x |
| Spring Cloud | 2023.0.x (Kilburn) |
| PostgreSQL | 16 |
| Redis | 7 |
| Node (frontend) | 20 LTS |
