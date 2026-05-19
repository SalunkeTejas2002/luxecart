# 5. Database architecture

## Principle: database per service

Each microservice owns its PostgreSQL **database** (or dedicated schema in early dev). No cross-service foreign keys. References use **UUID** or **bigint** IDs only.

```mermaid
erDiagram
    AUTH_DB ||--o{ CREDENTIAL : owns
    USER_DB ||--o{ USER_PROFILE : owns
    PRODUCT_DB ||--o{ PRODUCT : owns
    CART_DB ||--o{ CART : owns
    ORDER_DB ||--o{ ORDER : owns
    PAYMENT_DB ||--o{ PAYMENT : owns
    INVENTORY_DB ||--o{ STOCK : owns
```

## Database inventory

| Database | Service | Primary tables |
|----------|---------|----------------|
| `luxecart_auth` | auth-service | users_auth, refresh_tokens, password_reset_tokens |
| `luxecart_user` | user-service | user_profiles, addresses, user_preferences |
| `luxecart_product` | product-service | products, categories, brands, product_images, product_attributes |
| `luxecart_cart` | cart-service | carts, cart_items |
| `luxecart_order` | order-service | orders, order_items, order_status_history |
| `luxecart_payment` | payment-service | payments, payment_attempts, refunds |
| `luxecart_inventory` | inventory-service | stock, stock_reservations |
| `luxecart_notification` | notification-service | notification_templates, notification_logs |
| `luxecart_review` | review-service | reviews, review_moderation |
| `luxecart_wishlist` | wishlist-service | wishlists, wishlist_items |

## Core entity relationships (within service boundaries)

### product-service

```
categories (1) ──< (N) products
brands (1) ──< (N) products
products (1) ──< (N) product_images
products (1) ──< (N) product_attributes
```

### order-service (denormalized snapshot)

```
orders (1) ──< (N) order_items
order_items: product_id, product_name, unit_price_at_purchase, sku  # snapshot at order time
orders (1) ──< (N) order_status_history
```

### inventory-service

```
stock: product_id (unique), quantity_available, quantity_reserved, version
stock_reservations: order_id, product_id, quantity, expires_at, status
```

### auth vs user split

- `auth.users_auth`: email, password_hash, enabled, locked_until
- `user.user_profiles`: user_id (same UUID as auth), first_name, phone, avatar_url

Created via **RegisterUserSaga**: auth creates ID → user-service creates profile (compensate delete on failure).

## Redis usage (not RDBMS)

| Key pattern | Service | TTL | Purpose |
|-------------|---------|-----|---------|
| `cart:{userId}` | cart-service | 7d | Active cart JSON |
| `cart:guest:{sessionId}` | cart-service | 24h | Guest cart |
| `product:{id}` | product-service | 1h | Product detail cache |
| `auth:blacklist:{jti}` | auth-service | token exp | Revoked access tokens |
| `idempotency:{key}` | payment-service | 24h | Duplicate webhook guard |

## Migration strategy

- **Flyway** per service: `src/main/resources/db/migration/V1__*.sql`
- Naming: `V{version}__{description}.sql`
- Never share migration folders across services

## Indexing guidelines

- All PKs: UUID `gen_random_uuid()` or BIGSERIAL per team standard (recommend UUID for public IDs)
- FK columns indexed: `order_items.order_id`, `cart_items.cart_id`
- Search: `products(name, slug)` unique; GIN index on `tags` JSONB if used
- Composite: `stock(product_id)`, `reviews(product_id, user_id)` unique

## Read replicas & scaling (production)

- Product catalog: read replica for search/list; write to primary
- Orders/payments: strong consistency on primary only
- Connection pooling: HikariCP per instance, max pool sized per container CPU

## Data consistency patterns

| Scenario | Pattern |
|----------|---------|
| Order + inventory | Reserve → pay → confirm; release on timeout |
| Cart merge on login | cart-service merges guest Redis cart into user DB cart |
| Product price change | order stores snapshot; historical orders unaffected |

## Backup & retention

- Daily automated backups per database
- PII in `luxecart_user`: GDPR export/delete orchestrated via user-service
- `notification_logs`: 90-day retention policy

## Dev environment

Single PostgreSQL instance, multiple databases created by `docker/compose` init script — not for production.
