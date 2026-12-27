# Tomato Live

Tomato Live is a Spring Boot food-ordering backend. It uses MongoDB for domain data,
Redis for locations/offers/rate limiting, and Kafka for order outbox events.

## Run locally

1. Install JDK 17 and Maven or use `./mvnw`.
2. Start infrastructure: `docker compose up -d`.
3. Start MongoDB (the compose file currently provides Redis and Kafka/Redpanda; add MongoDB or set `MONGODB_URI`).
4. Run: `./mvnw spring-boot:run` (Windows: `mvnw.cmd spring-boot:run`).

Set `JWT_SECRET`, `ADMIN_BOOTSTRAP_TOKEN`, and `app.payment.webhook-secret` in production.

## Main API groups

- `/app/customer/register`, `/app/restaurant/register`, `/app/rider/register`, `/app/admin/bootstrap`
- `/app/api/login`
- `/api/orders`
- `/api/riders/location`
- `/api/dispatch/orders/{orderId}/accept`
- `/api/tracking/{orderId}` and `/api/tracking/{orderId}/stream`
- `/api/payments/webhook`
- `/api/support/ask`

The API uses JWT bearer authentication. Errors use:

```json
{"timestamp":"...","status":409,"code":"CONFLICT","message":"..."}
```

## Tests

```text
./mvnw test
```

The environment currently needs a valid JDK 17 installation; `JAVA_HOME` must point to it.

## Load/simulator script

```text
python scripts/simulate.py http://localhost:8080
```

It creates 100 riders and 200 orders and sends initial rider locations.

## Payment webhook

The signed provider payload is `eventId:orderId:status`, signed as HMAC-SHA256 and Base64 encoded
in `X-Payment-Signature`. Events are stored in MongoDB and processed once.
