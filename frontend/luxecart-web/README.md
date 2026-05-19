# LuxeCart Web

Premium luxury e-commerce storefront — **React 18**, **Vite**, **Redux Toolkit**, **Tailwind CSS**, **Framer Motion**.

## Prerequisites

- Node.js 20 LTS
- npm 10+
- API Gateway running at `http://localhost:8080` (for live data)

## Setup

```bash
cp .env.example .env
npm install
npm run dev
```

Open http://localhost:5173

## Environment

| Variable | Description | Default |
|----------|-------------|---------|
| `VITE_API_GATEWAY_URL` | Backend API base | `http://localhost:8080` |
| `VITE_APP_NAME` | App title in UI | `LuxeCart` |
| `VITE_ENABLE_MOCK` | Mock homepage products | `false` |

Templates:

- `.env.example` — standard local
- `.env.development.example` — dev overrides
- `.env.production.example` — CI/production build

Only `VITE_*` variables are exposed to the browser.

## Scripts

| Command | Description |
|---------|-------------|
| `npm run dev` | Vite dev server |
| `npm run build` | Production build → `dist/` |
| `npm run preview` | Preview production build |
| `npm run lint` | ESLint |

From repo root: `.\scripts\dev\start-frontend.ps1`

## Project structure

```
src/
├── app/           # Router, Redux store, providers
├── components/    # UI, layout, product cards
├── config/        # Routes, env
├── data/          # Mock catalog
├── layouts/       # Customer, auth, admin shells
├── pages/         # Route pages
├── services/      # HTTP client, API modules
└── theme/         # Dark/light theme
```

Path alias: `@/` → `src/` (see `vite.config.js`, `jsconfig.json`).

## API integration

All HTTP calls go through the gateway:

```js
import { authApi } from '@/services/api/authApi';
import { productApi } from '@/services/api/productApi';
```

Auth tokens stored in `sessionStorage` / `localStorage`; refresh handled in `setupInterceptors.js`.

## Build for production

```bash
# Set production API URL before build
export VITE_API_GATEWAY_URL=https://api.yourdomain.com
npm run build
```

Serve `dist/` with any static host (Nginx, S3, Vercel, etc.).

## CI

Frontend job in [../../.github/workflows/ci.yml](../../.github/workflows/ci.yml): `npm ci` + `npm run build`.

## Related docs

- [Development setup](../../docs/development/setup.md)
- [Environment variables](../../docs/development/environment-variables.md)
- [API documentation](../../docs/api/README.md)
