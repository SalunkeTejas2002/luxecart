# 8. JWT authentication flow

## Token model

| Token | Lifetime | Storage (SPA) | Claims |
|-------|----------|---------------|--------|
| **Access Token** | 15 minutes | Memory / sessionStorage | `sub`, `email`, `roles`, `jti`, `exp` |
| **Refresh Token** | 7 days | httpOnly cookie (preferred) or secure storage | `sub`, `tokenFamily`, `exp` |

Algorithm: **RS256** (auth-service holds private key; gateway & services use public key / JWKS).

## Login flow

```mermaid
sequenceDiagram
    participant FE as React SPA
    participant GW as API Gateway
    participant AUTH as auth-service
    participant REDIS as Redis

    FE->>GW: POST /api/v1/auth/login {email, password}
    GW->>AUTH: forward (no JWT)
    AUTH->>AUTH: verify BCrypt password
    AUTH->>AUTH: issue access + refresh JWT
    AUTH->>REDIS: store refresh family / session metadata
    AUTH-->>FE: { accessToken, expiresIn } + Set-Cookie refresh
    FE->>FE: store access in memory; dispatch authSlice
```

## Authenticated API call

```mermaid
sequenceDiagram
    participant FE as React SPA
    participant GW as API Gateway
    participant SVC as Domain Service

    FE->>GW: GET /api/v1/orders + Bearer access
    GW->>GW: validate JWT signature & exp
    GW->>GW: check Redis blacklist jti (optional)
    GW->>SVC: forward + X-User-Id, X-Roles
    SVC->>SVC: @PreAuthorize or manual check
    SVC-->>FE: 200 data
```

## Refresh flow

```mermaid
sequenceDiagram
    participant FE as React SPA
    participant GW as API Gateway
    participant AUTH as auth-service

    FE->>GW: POST /api/v1/auth/refresh (cookie or body)
    GW->>AUTH: refresh
    AUTH->>AUTH: validate refresh token, rotation
    Note over AUTH: Invalidate old refresh (reuse detection)
    AUTH-->>FE: new accessToken (+ new refresh cookie)
```

**Refresh token rotation**: each refresh issues a new refresh token; reuse of old token revokes entire family (breach detection).

## Logout flow

1. FE calls `POST /api/v1/auth/logout`
2. auth-service adds access `jti` to Redis blacklist (TTL = remaining exp)
3. Invalidates refresh token family in DB/Redis
4. FE clears local access token and auth slice

## Registration flow

1. `POST /api/v1/auth/register` → auth-service creates credentials
2. auth-service calls user-service to create profile (same `userId`)
3. Optional: auto-login returns tokens (product decision)

## Password reset (outline)

1. `POST /auth/forgot-password` → email via notification-service (async)
2. Token stored hashed in `password_reset_tokens` with expiry
3. `POST /auth/reset-password` with token + new password

## Gateway JWT validation steps

1. Parse `Authorization` header
2. Load JWKS from `auth-service/.well-known/jwks.json` (cached 1h)
3. Verify signature, `iss`, `aud`, `exp`, `nbf`
4. Extract roles → route authorization rules
5. Forward request or return 401

## Service-level authorization

```java
@PreAuthorize("hasRole('ADMIN')")
@PostMapping("/api/v1/products")
```

Roles: `ROLE_CUSTOMER`, `ROLE_ADMIN`, `ROLE_SUPPORT` (future).

## Guest cart flow

- No JWT required for `GET/POST /api/v1/cart` with header `X-Guest-Session-Id` (UUID generated client-side)
- On login: `POST /api/v1/cart/merge` merges guest → user cart

## Security checklist

- [ ] Short access token TTL
- [ ] Refresh rotation + reuse detection
- [ ] BCrypt strength 12+
- [ ] Rate limit login endpoint
- [ ] No sensitive claims in JWT payload
- [ ] HTTPS only in production
- [ ] CORS restricted to frontend origin
