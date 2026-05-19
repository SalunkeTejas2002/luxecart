# API documentation

Public API surface is exposed through the **API Gateway** at `/api/v1/*`.

## Base URLs

| Environment | URL |
|-------------|-----|
| Local | http://localhost:8080 |
| Production | `https://api.<your-domain>` |

## Collections

| Resource | Postman collection |
|----------|-------------------|
| Auth | [postman/LuxeCart-Auth-Service.postman_collection.json](./postman/LuxeCart-Auth-Service.postman_collection.json) |
| Products | [postman/LuxeCart-Product-Service.postman_collection.json](./postman/LuxeCart-Product-Service.postman_collection.json) |

Import into Postman and set `baseUrl` = gateway URL.

## OpenAPI / Swagger (per service)

| Service | Port | Swagger UI |
|---------|------|--------------|
| auth-service | 8081 | http://localhost:8081/swagger-ui.html |
| product-service | 8083 | http://localhost:8083/swagger-ui.html |

Gateway-routed paths (preferred for clients):

- `POST /api/v1/auth/register`
- `POST /api/v1/auth/login`
- `POST /api/v1/auth/refresh`
- `GET  /api/v1/auth/me`
- `GET  /api/v1/products`
- `GET  /api/v1/products/{id}`
- `GET  /api/v1/categories`

## Contracts (OpenAPI specs)

Service-level OpenAPI 3 YAML files: [contracts/](./contracts/README.md)

Generate from running services:

```bash
curl http://localhost:8081/api-docs -o docs/api/contracts/auth-service.openapi.json
curl http://localhost:8083/api-docs -o docs/api/contracts/product-service.openapi.json
```

## Authentication

Bearer JWT on protected routes:

```
Authorization: Bearer <access_token>
```

Obtain tokens via `POST /api/v1/auth/login` or `/register`.
