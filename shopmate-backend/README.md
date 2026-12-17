# ShopMate Backend

Spring Boot 3 modular monolith: MySQL, Redis, Kafka, JWT.

## Run (Docker only)

    cp .env.example .env      # fill in JWT_SECRET and ADMIN_PASSWORD
    docker compose up --build

- API: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui.html
- Health: http://localhost:8080/actuator/health

## Run from an IDE (Java 17+, Maven)

    docker compose up -d mysql redis kafka
    export DB_PASSWORD=... JWT_SECRET=...   # plus ADMIN_EMAIL, ADMIN_PASSWORD, SEED_DEMO_DATA if wanted
    mvn spring-boot:run

Tests: `mvn test` (unit tests; no infrastructure needed).

## API

| Area | Endpoints |
|---|---|
| Auth | `POST /api/auth/register`, `POST /api/auth/login`, `GET, PUT /api/auth/me` |
| Catalog | `GET /api/products`, `/search`, `/{id}`, `POST /api/products/compare`, `GET /api/categories`, `/{id}/products` |
| Cart | `GET, DELETE /api/cart`, `POST /api/cart/items`, `PUT, DELETE /api/cart/items/{cartItemId}` |
| Orders | `POST /api/orders`, `GET /api/orders/my`, `/{id}`, `/{id}/track`, `POST /{id}/cancel` |
| Admin | `/api/admin/products`, `/categories`, `/orders`, `/customers`, `/dashboard`, `/analytics/sales` |

Added beyond the original contract: profile update, order cancel, admin routes.

`POST /api/orders` takes `{"shippingAddress": "...", "confirmed": true}` and an optional `Idempotency-Key`
header, so a retried request (for example from the AI agent) cannot create a second order.
Orders are built from the server-side cart; client prices and user ids are never accepted.
`sortBy`: `newest`, `price_asc`, `price_desc`, `rating`, `name`.

## Design notes

- **No overselling:** checkout locks product rows (`SELECT ... FOR UPDATE`, in id order) and never reads cached stock.
- **Transactional outbox:** events are saved with the business change, then published by a scheduler.
  Delivery is at-least-once; consumers de-duplicate by `eventId`. Failures go to `<topic>.DLT`.
- **Stock and Kafka:** stock is reserved synchronously. The inventory consumer only does follow-up work.
- **Caching:** product 10 min, search 2 min, categories 1 h; evicted after commit. Redis failures fall back to MySQL.
- **Rate limits:** login/register 10 per minute per IP, orders 5 per minute per user.
- **Payments:** there is no gateway; an admin records payment, which emits `PaymentCompleted`.
- **Notifications:** logged only.

## Production

Set `DB_URL`, `REDIS_URL` (`rediss://` for TLS), `KAFKA_BOOTSTRAP_SERVERS` plus SASL properties,
`CORS_ALLOWED_ORIGINS`, `SEED_DEMO_DATA=false`. Replace `ddl-auto=update` with Flyway migrations and set
`JPA_DDL_AUTO=validate`. Behind a reverse proxy set `SERVER_FORWARD_HEADERS_STRATEGY=native`
so rate limiting sees client IPs.
