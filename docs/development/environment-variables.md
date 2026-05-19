# Environment variables

Templates live in:

| File | Scope |
|------|--------|
| `.env.example` | Root / Docker Compose |
| `config/environments/development.env.example` | Dev reference |
| `config/environments/production.env.example` | Prod reference |
| `backend/.env.example` | Spring services |
| `frontend/luxecart-web/.env.example` | Vite (client) |

## Backend (Spring Boot)

| Variable | Default | Description |
|----------|---------|-------------|
| `SPRING_PROFILES_ACTIVE` | `dev` | Active profiles |
| `EUREKA_HOST` | `localhost` | Eureka hostname |
| `CONFIG_SERVER_HOST` | `localhost` | Config server host |
| `CONFIG_SERVER_PORT` | `8888` | Config server port |
| `DB_HOST` | `localhost` | PostgreSQL host |
| `DB_PORT` | `5432` | PostgreSQL port |
| `DB_USERNAME` | `luxecart` | DB user |
| `DB_PASSWORD` | — | DB password |
| `DB_NAME` | per service | `luxecart_auth` / `luxecart_product` |
| `REDIS_HOST` | `localhost` | Redis (product-service) |
| `JWT_SECRET` | — | HMAC secret (256+ bits in prod) |

## Frontend (Vite — `VITE_` prefix required)

| Variable | Default | Description |
|----------|---------|-------------|
| `VITE_API_GATEWAY_URL` | `http://localhost:8080` | Public API base |
| `VITE_APP_NAME` | `LuxeCart` | Brand name in UI |
| `VITE_ENABLE_MOCK` | `false` | Mock homepage products |

## Security

- Never commit `.env` with real secrets
- Use CI secrets / vault for production
- Rotate `JWT_SECRET` and DB passwords per environment
