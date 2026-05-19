# 1. Enterprise folder structure

Complete scaffold for **LuxeCart**. Directories exist on disk; implementation files are added per development phase.

## Monorepo root

```
LuxeCart/
├── .github/workflows/          # CI/CD pipelines
├── docker/
│   ├── compose/                # docker-compose.*.yml (dev, staging, prod)
│   └── images/                 # Per-service Dockerfiles
├── docs/
│   ├── architecture/           # This documentation set
│   ├── api/contracts/          # OpenAPI specs per service
│   └── deployment/             # Runbooks, K8s manifests (future)
├── frontend/
│   └── luxecart-web/           # React SPA
├── backend/
│   ├── parent/                 # Maven parent POM
│   ├── infrastructure/         # Gateway, Eureka, Config
│   ├── shared/                 # common-lib, security-lib, event-contracts
│   └── services/               # Domain microservices
├── scripts/
│   ├── dev/                    # Local bootstrap scripts
│   └── ci/                     # Build & test automation
└── README.md
```

## Frontend — `frontend/luxecart-web`

```
luxecart-web/
├── public/
│   └── assets/{images,icons}
├── src/
│   ├── app/                    # App shell: providers, router, store
│   │   ├── providers/          # Redux, Theme, Auth context wrappers
│   │   ├── router/
│   │   │   ├── guards/         # ProtectedRoute, AdminRoute, GuestRoute
│   │   │   └── routes/         # Route config modules (customer, admin, auth)
│   │   ├── store/
│   │   │   ├── slices/         # auth, cart, catalog, checkout, orders, ui, user, wishlist
│   │   │   └── middleware/     # RTK listeners, logging
│   │   └── hooks/              # useAppDispatch, useAppSelector, domain hooks
│   ├── components/             # Presentational / shared UI (design system)
│   │   ├── ui/                 # Button, Input, Modal, Badge, Skeleton
│   │   ├── layout/             # Header, Footer, Sidebar, Container
│   │   ├── product/ cart/ checkout/ auth/ common/ admin/
│   ├── features/               # Smart modules (container + hooks per domain)
│   │   ├── auth/ catalog/ cart/ checkout/ orders/ wishlist/ reviews/
│   ├── layouts/                # Page shells
│   │   ├── customer/           # MainStoreLayout
│   │   ├── admin/              # AdminDashboardLayout
│   │   └── auth/               # AuthLayout (login/register)
│   ├── pages/                  # Route-level page components
│   │   ├── public/             # Home, ProductList, ProductDetail
│   │   ├── customer/           # Cart, Checkout, Profile, Orders
│   │   ├── admin/              # dashboard, products, orders, users, inventory
│   │   └── errors/             # 404, 403, 500
│   ├── services/               # API integration layer
│   │   ├── http/               # Axios instance, interceptors
│   │   ├── api/                # Per-domain API modules
│   │   └── auth/               # Token storage, refresh helpers
│   ├── utils/ constants/ helpers/ validators/
│   ├── styles/                 # Tailwind entry, global CSS
│   ├── types/                  # Shared TS interfaces
│   └── config/                 # env, feature flags, route paths
└── tests/{unit,integration,e2e}
```

## Backend — per microservice (uniform layout)

Example: `backend/services/product-service/`

```
product-service/
├── src/main/java/com/luxecart/product/
│   ├── ProductServiceApplication.java   # (Phase 1)
│   ├── controller/       # REST adapters (@RestController)
│   ├── service/
│   │   └── impl/         # Business logic (@Service)
│   ├── repository/       # JPA repositories
│   ├── entity/           # JPA entities (@Entity)
│   ├── dto/
│   │   ├── request/      # Incoming payloads
│   │   └── response/     # Outgoing payloads
│   ├── mapper/           # Entity ↔ DTO (MapStruct)
│   ├── config/           # Beans, OpenAPI, Redis, Feign
│   ├── security/         # Method security, local filters
│   ├── exception/        # @ControllerAdvice, custom exceptions
│   ├── util/             # Helpers
│   ├── validation/       # Custom validators
│   ├── client/           # Feign clients to other services
│   └── event/            # Producers/consumers (Kafka/Rabbit — Phase 4+)
├── src/main/resources/
│   ├── application.yml
│   └── db/migration/       # Flyway scripts
└── src/test/java/...
```

## Infrastructure services

```
backend/infrastructure/
├── api-gateway/
│   └── .../gateway/{config,filter,handler}/
├── discovery-server/
│   └── .../discovery/
└── config-server/
    └── .../config/
    └── resources/config/   # auth-service.yml, product-service.yml, ...
```

## Shared libraries

```
backend/shared/
├── common-lib/         # ApiResponse, ErrorCode, base exceptions
├── security-lib/       # JWT utils, SecurityContext helpers
└── event-contracts/    # OrderPlacedEvent, PaymentCompletedEvent, ...
```

## All microservices

| Service | Package root | Database (owned) |
|---------|--------------|------------------|
| auth-service | `com.luxecart.auth` | `luxecart_auth` |
| user-service | `com.luxecart.user` | `luxecart_user` |
| product-service | `com.luxecart.product` | `luxecart_product` |
| cart-service | `com.luxecart.cart` | `luxecart_cart` |
| order-service | `com.luxecart.order` | `luxecart_order` |
| payment-service | `com.luxecart.payment` | `luxecart_payment` |
| inventory-service | `com.luxecart.inventory` | `luxecart_inventory` |
| notification-service | `com.luxecart.notification` | `luxecart_notification` |
| review-service | `com.luxecart.review` | `luxecart_review` |
| wishlist-service | `com.luxecart.wishlist` | `luxecart_wishlist` |

Regenerate scaffold: `scripts/dev/create-structure.ps1`
