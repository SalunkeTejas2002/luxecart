# 12. Naming conventions

## Repository & modules

| Item | Convention | Example |
|------|------------|---------|
| Project name | PascalCase brand | LuxeCart |
| Repo folder | kebab-case | `luxecart` or `LuxeCart` |
| Maven artifactId | kebab-case | `product-service` |
| Java package | lowercase | `com.luxecart.product` |
| Spring app name | kebab-case | `product-service` (matches Eureka) |

## Java classes

| Type | Pattern | Example |
|------|---------|---------|
| Application | `{Domain}ServiceApplication` | `ProductServiceApplication` |
| Controller | `{Resource}Controller` | `ProductController` |
| Service interface | `{Resource}Service` | `ProductService` |
| Service impl | `{Resource}ServiceImpl` | `ProductServiceImpl` |
| Repository | `{Entity}Repository` | `ProductRepository` |
| Entity | singular PascalCase | `Product`, `OrderItem` |
| Request DTO | `{Action}{Resource}Request` | `CreateProductRequest` |
| Response DTO | `{Resource}Response` | `ProductResponse` |
| Mapper | `{Entity}Mapper` | `ProductMapper` |
| Exception | `{Reason}Exception` | `ProductNotFoundException` |
| Feign client | `{Service}Client` | `InventoryClient` |

## REST API

| Item | Convention | Example |
|------|------------|---------|
| Base path | `/api/v1` | `/api/v1/products` |
| Resources | plural kebab-case | `/order-items` (if not nested) |
| Path variables | camelCase or slug | `/products/{productId}` |
| Query params | camelCase | `?categoryId=1&pageSize=20` |
| HTTP verbs | Standard REST | GET list, POST create, PUT replace, PATCH partial, DELETE |
| Headers | `X-` prefix custom | `X-Correlation-Id`, `X-Guest-Session-Id` |

## Database

| Item | Convention | Example |
|------|------------|---------|
| Database name | snake_case | `luxecart_product` |
| Table name | snake_case plural | `products`, `order_items` |
| Column name | snake_case | `created_at`, `unit_price` |
| Primary key | `id` (UUID) | `id` |
| FK column | `{table_singular}_id` | `order_id` |
| Index | `idx_{table}_{columns}` | `idx_products_category_id` |
| Flyway script | `V{n}__{description}.sql` | `V1__create_products.sql` |

## Frontend

| Item | Convention | Example |
|------|------------|---------|
| React components | PascalCase file & export | `ProductCard.tsx` |
| Hooks | camelCase `use` prefix | `useCart.ts` |
| Redux slices | camelCase + `Slice` | `authSlice.ts` |
| API modules | camelCase | `productApi.ts` |
| Constants | SCREAMING_SNAKE | `API_BASE_URL` |
| CSS | Tailwind utilities; no BEM required | `className="flex gap-4"` |
| Routes | kebab-case paths | `/admin/orders` |
| Env vars | `VITE_` prefix | `VITE_API_GATEWAY_URL` |

## Docker & Git

| Item | Convention | Example |
|------|------------|---------|
| Image name | `luxecart/{service}` | `luxecart/product-service:1.0.0` |
| Compose file | `docker-compose.{env}.yml` | `docker-compose.dev.yml` |
| Branch | `feature/`, `fix/`, `release/` | `feature/cart-merge` |
| Commit | Conventional Commits | `feat(cart): add guest merge` |

## Events (async — future)

| Item | Convention | Example |
|------|------------|---------|
| Event name | PascalCase past tense | `OrderPlacedEvent` |
| Topic | kebab-case | `luxecart.order.placed` |

## Roles & permissions

| Role | Spring authority |
|------|------------------|
| Customer | `ROLE_CUSTOMER` |
| Admin | `ROLE_ADMIN` |
| Support | `ROLE_SUPPORT` |

## IDs

- **Public IDs**: UUID v4 string in API responses
- **Internal sequences**: avoid exposing BIGSERIAL to clients
