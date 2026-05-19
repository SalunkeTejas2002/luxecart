# 3. Frontend architecture

## Stack

React 18 + Vite · Tailwind CSS · Redux Toolkit · React Router v6 · Axios · Framer Motion

## Layered model

```mermaid
flowchart TB
    subgraph Presentation
        PAGES[pages/]
        LAYOUTS[layouts/]
        COMPONENTS[components/ + features/]
    end

    subgraph Application
        ROUTER[app/router]
        STORE[app/store]
        GUARDS[route guards]
    end

    subgraph Infrastructure
        SERVICES[services/api]
        HTTP[services/http - Axios]
        CONFIG[config/env]
    end

    PAGES --> LAYOUTS --> COMPONENTS
    PAGES --> ROUTER --> GUARDS
    PAGES --> STORE
    COMPONENTS --> STORE
    STORE --> SERVICES --> HTTP --> API[API Gateway]
```

## Directory roles

| Layer | Location | Responsibility |
|-------|----------|----------------|
| **Pages** | `src/pages/**` | One component per route; compose features; minimal logic |
| **Layouts** | `src/layouts/**` | Shell: nav, sidebar, outlet for nested routes |
| **Features** | `src/features/**` | Domain smart components + hooks (data fetching orchestration) |
| **Components** | `src/components/**` | Reusable dumb UI; no direct API calls |
| **App** | `src/app/**` | Router, Redux store, global providers |
| **Services** | `src/services/**` | HTTP client, API functions, token handling |

## Redux store structure

```
store/
├── index.ts              # configureStore
├── rootReducer.ts        # combineReducers
├── middleware/
│   └── listenerMiddleware.ts
└── slices/
    ├── authSlice.ts      # user, tokens, isAuthenticated, roles
    ├── cartSlice.ts      # items, totals, guestCartId
    ├── catalogSlice.ts   # filters, categories, product list cache
    ├── checkoutSlice.ts  # steps, shipping, billing
    ├── ordersSlice.ts    # order history, current order
    ├── userSlice.ts      # profile, addresses
    ├── wishlistSlice.ts
    └── uiSlice.ts        # modals, toasts, theme, loading flags
```

**Async data**: RTK Query optional (Phase 2) — start with `createAsyncThunk` in slices calling `services/api/*`.

**State rules**:
- Server state (products, orders) → fetch on mount or RTK Query cache; normalize by ID where lists are large.
- Client-only state (UI, wizard step) → `uiSlice` / `checkoutSlice`.
- Cart: sync with backend when authenticated; localStorage fallback for guests.

## Routing & protected routes

```
routes/
├── index.tsx           # createBrowserRouter root
├── publicRoutes.tsx    # /, /products, /products/:slug
├── customerRoutes.tsx  # /cart, /checkout, /account/*  (ProtectedRoute)
├── adminRoutes.tsx     # /admin/*                     (AdminRoute)
└── authRoutes.tsx      # /login, /register            (GuestRoute)
```

**Guards** (`app/router/guards/`):

| Guard | Condition | Redirect |
|-------|-----------|----------|
| `ProtectedRoute` | `auth.isAuthenticated` | `/login?redirect=` |
| `AdminRoute` | authenticated + `ROLE_ADMIN` | `/403` |
| `GuestRoute` | not authenticated | `/` |

JWT access token in memory (or httpOnly cookie if BFF added later); refresh via `services/auth/tokenManager`.

## Layout structure

| Layout | Used by | Contains |
|--------|---------|----------|
| `CustomerLayout` | Storefront pages | Top nav, search, cart icon, footer, `<Outlet />` |
| `AdminLayout` | `/admin/*` | Sidebar, breadcrumbs, admin header |
| `AuthLayout` | Login/register | Centered card, branding |

## Admin dashboard structure

```
pages/admin/
├── dashboard/     # KPIs: orders today, revenue, low stock alerts
├── products/      # CRUD table, bulk import placeholder
├── orders/        # Status filters, detail drawer
├── users/         # Read-only user list, role display
└── inventory/     # Stock levels, adjust actions
```

Admin routes lazy-loaded (`React.lazy`) to keep initial bundle small.

## Component design

- **Atomic UI** in `components/ui/` — variant-driven (size, intent) with Tailwind `cva` pattern.
- **Domain components** in `components/product/` etc. — product card, price display, rating stars.
- **Features** own data: `features/catalog/hooks/useProducts.ts` dispatches thunks / calls API.

## Animation (Framer Motion)

- Page transitions: `AnimatePresence` on layout outlet.
- Micro-interactions: cart add flyout, modal enter/exit.
- Respect `prefers-reduced-motion`.

## API integration

Single Axios instance (`services/http/client.ts`):

- Base URL: `VITE_API_GATEWAY_URL`
- Request interceptor: attach `Authorization: Bearer`
- Response interceptor: 401 → refresh flow → retry once → logout

Per-domain modules: `productApi.ts`, `cartApi.ts`, `orderApi.ts` — thin wrappers returning typed DTOs.

## Environment

| Variable | Purpose |
|----------|---------|
| `VITE_API_GATEWAY_URL` | Gateway base (e.g. `http://localhost:8080`) |
| `VITE_APP_NAME` | LuxeCart branding |
| `VITE_ENABLE_MOCK` | Dev mock layer (optional) |

## Build & quality

- Vite code-splitting per route
- ESLint + Prettier + TypeScript strict
- Vitest (unit), Playwright (e2e) in `tests/`
