# LuxeCart Product Service

Catalog microservice: products, categories, variants, inventory, search, filtering, and Redis caching.

## Port & discovery

| Property | Value |
|----------|-------|
| Port | `8083` |
| Eureka | `product-service` |
| Database | `luxecart_product` |

## API base paths

| Via Gateway | Direct |
|-------------|--------|
| `http://localhost:8080/api/v1/products` | `http://localhost:8083/api/v1/products` |
| `http://localhost:8080/api/v1/categories` | `http://localhost:8083/api/v1/categories` |

> Public URLs use **`/api/v1/products`** (gateway-aligned), not `/api/products`.

## Endpoints

| Method | Path | Access |
|--------|------|--------|
| POST | `/api/v1/products` | ADMIN |
| PUT | `/api/v1/products/{id}` | ADMIN |
| DELETE | `/api/v1/products/{id}` | ADMIN (soft delete) |
| GET | `/api/v1/products` | Public |
| GET | `/api/v1/products/{id}` | Public |
| GET | `/api/v1/products/search?q=` | Public |
| GET | `/api/v1/products/category/{slug}` | Public |
| GET | `/api/v1/products/featured` | Public |
| GET | `/api/v1/products/trending` | Public |
| GET | `/api/v1/products/best-sellers` | Public |
| GET | `/api/v1/products/{id}/related` | Public |
| GET | `/api/v1/categories` | Public |

### Query parameters (list/search)

| Param | Description |
|-------|-------------|
| `page`, `size` | Pagination (default size 20) |
| `sort` | e.g. `price,asc` `rating,desc` `createdAt,desc` |
| `search` | Keyword (title, brand, sku, description) |
| `categorySlug` | Filter by category |
| `brand` | Brand filter |
| `minPrice`, `maxPrice` | Price range |
| `minRating` | Minimum rating |
| `featured`, `trending`, `bestSeller` | Boolean flags |

## Sample product JSON (create)

```json
{
  "title": "Royal Oak Chronograph",
  "slug": "royal-oak-chronograph",
  "shortDescription": "Luxury stainless steel chronograph",
  "description": "Premium Audemars Piguet inspired timepiece with sapphire crystal.",
  "brand": "LuxeCart Atelier",
  "categoryId": "REPLACE_WITH_CATEGORY_UUID",
  "price": 24999.00,
  "discountPrice": 22999.00,
  "stockQuantity": 15,
  "sku": "LC-WATCH-001",
  "thumbnail": "https://cdn.luxecart.com/products/watch-001-thumb.jpg",
  "featured": true,
  "trending": true,
  "bestSeller": false,
  "images": [
    {
      "url": "https://cdn.luxecart.com/products/watch-001-1.jpg",
      "altText": "Front view",
      "sortOrder": 0,
      "primaryImage": true
    }
  ],
  "variants": [
    {
      "sku": "LC-WATCH-001-BLK",
      "name": "Black Dial",
      "attributes": { "color": "black", "size": "42mm" },
      "price": 24999.00,
      "stockQuantity": 8
    }
  ]
}
```

## Sample API responses

### Product detail (GET `/api/v1/products/{id}`)

```json
{
  "success": true,
  "data": {
    "id": "3fa85f64-5717-4562-b3fc-2c963f66afa6",
    "title": "Royal Oak Chronograph",
    "slug": "royal-oak-chronograph",
    "shortDescription": "Luxury stainless steel chronograph",
    "description": "Premium timepiece...",
    "brand": "LuxeCart Atelier",
    "category": {
      "id": "7c9e6679-7425-40de-944b-e07fc1f90ae7",
      "name": "Luxury Watches",
      "slug": "luxury-watches"
    },
    "price": 24999.00,
    "discountPrice": 22999.00,
    "stockQuantity": 15,
    "sku": "LC-WATCH-001",
    "thumbnail": "https://cdn.luxecart.com/products/watch-001-thumb.jpg",
    "featured": true,
    "trending": true,
    "bestSeller": false,
    "active": true,
    "reviewSummary": {
      "averageRating": 4.80,
      "totalReviews": 124
    },
    "images": [],
    "variants": [],
    "inventory": []
  }
}
```

### Paginated list

```json
{
  "success": true,
  "data": {
    "content": [],
    "page": 0,
    "size": 20,
    "totalElements": 42,
    "totalPages": 3,
    "first": true,
    "last": false
  }
}
```

## Security

- **Public**: all `GET` product/category endpoints
- **ADMIN**: `POST`, `PUT`, `DELETE` — requires JWT with `ROLE_ADMIN` from auth-service
- Same `JWT_SECRET` and issuer as auth-service

## Redis caches

| Cache | TTL (default) |
|-------|----------------|
| `products` | 10 min |
| `product-detail` | 30 min |
| `product-featured` | 10 min |
| `product-trending` | 10 min |
| `product-best-sellers` | 10 min |

Caches are evicted on product create/update/delete.

## Run

```bash
cd backend
mvn -pl services/product-service spring-boot:run
```

Swagger: http://localhost:8083/swagger-ui.html

Postman: `docs/api/postman/LuxeCart-Product-Service.postman_collection.json`
