# 14. Development phases roadmap

## Overview

| Phase | Duration (est.) | Goal |
|-------|-----------------|------|
| 0 | Complete | Architecture & folder scaffold |
| 1 | 2–3 weeks | Platform foundation + auth + catalog browse |
| 2 | 2–3 weeks | Cart, checkout, orders (happy path) |
| 3 | 2 weeks | Payment, inventory, saga hardening |
| 4 | 1–2 weeks | Reviews, wishlist, notifications |
| 5 | 2 weeks | Admin dashboard, observability, Docker prod compose |
| 6 | Ongoing | K8s, search, analytics, performance |

---

## Phase 0 — Architecture & scaffolding ✅

**Deliverables**
- [x] Monorepo folder structure
- [x] Architecture documentation (this set)
- [x] Scaffold script

**Exit criteria**: Team aligned on boundaries, naming, and flows.

---

## Phase 1 — Platform foundation

**Order of implementation**

1. `backend/parent` — BOM, shared modules skeleton
2. `discovery-server` → `config-server` → `api-gateway`
3. `common-lib`, `security-lib`
4. `auth-service` (register, login, refresh, JWT)
5. `user-service` (profile CRUD)
6. `product-service` (categories, products read APIs)
7. `frontend` — Vite init, Tailwind, router, auth slice, login/register pages
8. `docker-compose.dev.yml` — Postgres, Redis, infrastructure services

**Milestones**
- User can register, login, browse product list/detail
- All services register with Eureka; gateway routes `/api/v1/auth`, `/products`

**Testing**: Auth integration tests; FE login e2e smoke.

---

## Phase 2 — Commerce core

**Services**
1. `cart-service` — guest + authenticated cart, Redis
2. `order-service` — create order draft, status machine (PENDING → PAID)
3. Frontend — cart page, checkout wizard, customer layout

**Milestones**
- Add to cart → checkout form → order created (payment stubbed)

**Testing**: Cart merge on login; order API contract tests.

---

## Phase 3 — Payment & inventory

**Services**
1. `inventory-service` — stock, reserve, release, confirm
2. `payment-service` — Stripe test mode, webhooks
3. `order-service` — saga orchestration, compensation

**Milestones**
- End-to-end checkout with real test payment
- Out-of-stock handling; idempotent payment webhook

**Testing**: Saga failure scenarios; Testcontainers for Postgres.

---

## Phase 4 — Engagement services

**Services**
1. `review-service` — CRUD reviews, moderation flag
2. `wishlist-service`
3. `notification-service` — order confirmation email
4. Message broker introduction + `event-contracts`

**Milestones**
- Order placed triggers email async
- User can review purchased products and manage wishlist

---

## Phase 5 — Admin & production readiness

**Deliverables**
1. Admin routes + `AdminLayout` + role guards
2. Admin pages: products, orders, users, inventory, dashboard KPIs
3. product/inventory write APIs (ADMIN only)
4. Actuator + Prometheus metrics
5. `docker-compose.prod.yml` skeleton
6. GitHub Actions: build, test, push images
7. OpenAPI published per service in `docs/api/contracts/`

**Milestones**
- Admin can update stock and view orders
- CI green on main branch

---

## Phase 6 — Scale & enhance (backlog)

- Kubernetes manifests / Helm charts
- Elasticsearch for product search
- API rate limiting tuning
- Multi-region DR drill
- A/B testing, recommendations service
- Mobile API versioning strategy (`/api/v2`)

---

## Service startup order (local dev)

```
1. PostgreSQL + Redis (Docker)
2. discovery-server
3. config-server
4. auth-service, user-service
5. product-service
6. api-gateway
7. cart-service, inventory-service, payment-service, order-service
8. notification-service, review-service, wishlist-service
9. frontend (Vite dev server)
```

## Team parallelization (suggested)

| Track A | Track B | Track C |
|---------|---------|---------|
| Infrastructure + Gateway | auth + user | Frontend shell + auth UI |
| product + catalog FE | cart + order | |
| inventory + payment saga | review + wishlist | Admin FE |

## Definition of Done (per feature)

- Code + unit tests
- Flyway migration if DB change
- OpenAPI snippet updated
- Manual test note in PR
- No secrets in repository

---

## Next step after Phase 0

Begin **Phase 1** with `backend/parent/pom.xml` and `discovery-server` implementation when ready.
