# LuxeCart Auth Service

Authentication microservice: registration, login, JWT access tokens, refresh token rotation, password reset structure, and role-based security.

## Ports & discovery

| Property | Value |
|----------|-------|
| Port | `8081` |
| Eureka name | `auth-service` |
| Database | `luxecart_auth` (PostgreSQL) |

## API base path

Public API (via **API Gateway**): `http://localhost:8080/api/v1/auth`  
Direct service (dev): `http://localhost:8081/api/v1/auth`

> Gateway routes use `/api/v1/auth/**` (not `/api/auth/**`).

## Endpoints

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| POST | `/register` | Public | Create account + issue tokens |
| POST | `/login` | Public | Login + issue tokens |
| POST | `/refresh` | Public | Rotate refresh token |
| POST | `/logout` | Bearer | Revoke refresh tokens |
| GET | `/me` | Bearer | Current user profile |
| POST | `/forgot-password` | Public | Password reset request (structure) |
| POST | `/reset-password` | Public | Reset password with token |

## Roles

- `ROLE_USER` — default on registration  
- `ROLE_ADMIN` — assign manually in DB or future admin API  

## Sample responses

### Register / Login (201 / 200)

```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
    "refreshToken": "kR3fX9...",
    "tokenType": "Bearer",
    "expiresIn": 900,
    "accessTokenExpiresAt": "2026-05-18T13:15:00Z",
    "refreshTokenExpiresAt": "2026-05-25T13:00:00Z",
    "user": {
      "id": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
      "email": "user@luxecart.com",
      "emailVerified": false,
      "roles": ["ROLE_USER"],
      "createdAt": "2026-05-18T12:00:00Z"
    }
  },
  "timestamp": "2026-05-18T12:00:00Z"
}
```

### GET /me (200)

```json
{
  "success": true,
  "data": {
    "id": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
    "email": "user@luxecart.com",
    "emailVerified": false,
    "roles": ["ROLE_USER"],
    "createdAt": "2026-05-18T12:00:00Z"
  }
}
```

### Validation error (400)

```json
{
  "success": false,
  "code": "VALIDATION_ERROR",
  "message": "Validation failed",
  "data": {
    "password": "Password must contain uppercase, lowercase, digit, and special character"
  }
}
```

## Run locally

**Prerequisites:** PostgreSQL with database `luxecart_auth`, Eureka `8761`, Config Server `8888` (optional but recommended).

```bash
# Create database
createdb luxecart_auth   # or via psql

cd backend
mvn -pl services/auth-service spring-boot:run
```

Swagger UI: http://localhost:8081/swagger-ui.html

## Docker (full stack)

```bash
docker compose -f docker/compose/docker-compose.dev.yml up --build
```

Test via gateway: `http://localhost:8080/api/v1/auth/login`

## Postman

Import: [`docs/api/postman/LuxeCart-Auth-Service.postman_collection.json`](../../../docs/api/postman/LuxeCart-Auth-Service.postman_collection.json)

Set collection variables: `gatewayUrl`, `accessToken`, `refreshToken`.

## Frontend integration

```javascript
// Store after login
const { accessToken, refreshToken, expiresIn, user } = response.data;
// Authorization header
headers: { Authorization: `Bearer ${accessToken}` }
// Refresh before expiry (expiresIn is seconds)
```

## Security notes

- Passwords: BCrypt strength 12  
- Refresh tokens: stored as SHA-256 hash only  
- Refresh rotation with reuse detection (family revoke)  
- JWT HS256 — set `JWT_SECRET` ≥ 32 bytes in production  
- Forgot-password always returns generic message (no email enumeration)
