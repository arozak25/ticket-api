# Concert Ticket Reservation Service

Spring Boot backend for searching concerts and booking tickets with concurrency-safe inventory updates. The booking flow validates the sales window using server time, applies an atomic inventory decrement in the database, and uses an idempotency key to make client retries safe.

## Stack

- Spring Boot
- Maven
- Spring Data JPA / Hibernate
- Flyway
- MySQL for runtime
- H2 for the isolated test profile
- OpenAPI via Swagger UI

## Run locally

Start MySQL:

```bash
docker compose up -d mysql
```

Run the API:

```bash
export DB_HOST=localhost
export DB_PORT=3306
export DB_NAME=ticket
export DB_USERNAME=ticket
export DB_PASSWORD=ticket
./mvnw spring-boot:run
```

Flyway migrations run automatically on startup from [src/main/resources/db/migration/V1__create_ticketing_schema.sql](/Users/abdulrozak/Developments/ticket-api/src/main/resources/db/migration/V1__create_ticketing_schema.sql) and [src/main/resources/db/migration/V2__seed_ticketing_data.sql](/Users/abdulrozak/Developments/ticket-api/src/main/resources/db/migration/V2__seed_ticketing_data.sql).

Swagger UI is available at [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html).

## Run tests

```bash
./mvnw -Dspring.profiles.active=test test
```

The test profile uses an in-memory H2 database in MySQL compatibility mode and runs the same Flyway migrations.

## Seed data

The seed migration inserts three concerts and four ticket types. Concert `1` has an always-open sale window (`2025-01-01T00:00:00Z` to `2099-12-31T23:59:59Z`) so it is useful for manual booking checks.

## API examples

Search concerts:

```bash
curl "http://localhost:8080/v1/concerts?q=jazz&city=jakarta&dateFrom=2026-06-01&dateTo=2026-06-30&page=0&size=10&sort=concertStartAt,asc"
```

Get concert detail:

```bash
curl "http://localhost:8080/v1/concerts/1"
```

Get availability:

```bash
curl "http://localhost:8080/v1/concerts/1/availability?ticketTypeId=1"
```

Create a booking:

```bash
curl -X POST "http://localhost:8080/v1/bookings" \
  -H "Content-Type: application/json" \
  -H "Idempotency-Key: demo-booking-001" \
  -d '{
    "concertId": 1,
    "ticketTypeId": 1,
    "quantity": 2
  }'
```

Get a booking:

```bash
curl "http://localhost:8080/v1/bookings/1"
```

## Booking behavior

- Sale windows are checked against server UTC time.
- Inventory uses a single atomic SQL update (`remaining = remaining - quantity`) guarded by `remaining >= quantity`.
- If the update affects zero rows, the API returns `SOLD_OUT`.
- Closed windows return `WINDOW_CLOSED`.
- Invalid payloads or missing headers return `INVALID_REQUEST`.
- Reusing an idempotency key with different payloads returns `DUPLICATE_REQUEST`.
