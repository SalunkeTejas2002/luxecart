# 13. Best practices

## Architecture

- **Single responsibility per service** — resist merging cart and order even when convenient early on.
- **Database per service** — no shared tables; duplicate snapshots only at bounded context boundaries (order line items).
- **API-first** — define OpenAPI contract before implementation; review in PR.
- **Fail fast at gateway** — auth, rate limits, and malformed requests never reach overloaded domain services.

## Backend (Spring)

- Keep controllers thin; no business logic in `@RestController`.
- Use DTOs at API boundary — never expose entities directly.
- `@Transactional` only on service layer; read-only for queries.
- Validate with `jakarta.validation` on request DTOs + custom validators for domain rules.
- Use MapStruct for mapping — avoid manual field copy drift.
- Centralize exception handling; never return stack traces to clients.
- Propagate `X-Correlation-Id` in every Feign request via interceptor.
- Externalize all config via Config Server; secrets via env/vault injection.
- Flyway migrations immutable once applied to shared environments.
- Idempotency on all payment and checkout write endpoints.

## Security

- BCrypt for passwords; never log credentials or tokens.
- Short-lived access tokens; refresh rotation with reuse detection.
- Principle of least privilege on `@PreAuthorize`.
- Sanitize all user-generated content (reviews) before storage and render.
- PCI: never store CVV or full PAN; use payment provider tokens only.

## Frontend

- Container/presentational split: pages thin, features own data.
- Normalize API errors in Axios interceptor → user-friendly toasts.
- Lazy-load admin and heavy routes.
- Avoid storing refresh tokens in localStorage if httpOnly cookie path is available.
- Optimistic UI only where rollback is trivial (wishlist); not for payment.
- Accessibility: semantic HTML, keyboard nav, focus traps in modals.
- `prefers-reduced-motion` for Framer Motion.

## Testing

| Layer | Target |
|-------|--------|
| Unit | Service impl, mappers, reducers |
| Integration | `@WebMvcTest` controllers, Testcontainers repositories |
| Contract | Consumer-driven between order ↔ inventory |
| E2E | Playwright: login → add to cart → checkout (mock payment) |

Minimum 80% coverage on service layer for payment, order, inventory.

## DevOps

- One Dockerfile per deployable; multi-stage build (Maven + JRE).
- Health checks: liveness = process up; readiness = DB + Eureka registered.
- Tag images with git SHA, not `latest` in production.
- Feature flags for risky launches (config or LaunchDarkly later).

## Code review checklist

- [ ] No cross-service DB access
- [ ] Migration included if schema changed
- [ ] OpenAPI updated
- [ ] Security annotations on new endpoints
- [ ] Correlation ID logged on errors
- [ ] No hardcoded URLs or secrets

## Anti-patterns to avoid

- Distributed monolith (shared DB, shared entities jar with JPA annotations)
- Chatty Feign calls in loops (N+1 across services)
- Saga without compensation paths
- Caching without invalidation strategy
- Returning 200 with `success: false` (use proper HTTP status)

## Documentation

- ADRs in `docs/architecture/adr/` for significant decisions (format: context, decision, consequences)
- Runbook per service for on-call: dependencies, dashboards, common failures
