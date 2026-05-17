# Orders Event Driven

This repository contains two Spring Boot services that communicate through Kafka.

- `order-service`: exposes `POST /orders` and publishes an `orders.created` Kafka event.
- `inventory-service`: consumes `orders.created`, reserves inventory in H2, handles duplicate order events idempotently, and publishes an `inventory.reservations` result event.

## Run Everything With Docker

```bash
docker compose up --build
```

Create an order:

```bash
curl -X POST http://localhost:8080/orders \
  -H "Content-Type: application/json" \
  -d '{"orderId":"123","itemId":"Item-1","quantity":2}'
```

The order API responds immediately with an accepted status and correlation id. The inventory service then processes the Kafka event asynchronously.

Watch the inventory service logs:

```bash
docker compose logs -f inventory-service
```

The H2 console is available at:

```text
http://localhost:8081/h2-console
```

Use these settings:

- JDBC URL: `jdbc:h2:mem:inventorydb`
- User: `sa`
- Password: leave blank

Seeded inventory:

- `Item-1`: 10 available
- `Item-2`: 5 available
- `Item-3`: 0 available

## Kafka Topics

- `orders.created`: order events produced by `order-service`.
- `orders.created.DLT`: dead-letter topic for messages that still fail after retries.
- `inventory.reservations`: inventory result events with `RESERVED`, `REJECTED`, or `DUPLICATE` status.

## Resilience Features

- Inventory processing is transactional.
- Inventory rows use pessimistic locking plus optimistic versioning to protect stock updates.
- `orderId` is unique in the reservation table, making event handling idempotent.
- Kafka consumer failures are retried three times with backoff, then sent to a DLT.
- Both services expose Spring Boot Actuator health endpoints.
- Docker Compose includes health checks for Kafka and the services.

## Run Locally

Start Kafka through Docker:

```bash
docker compose up kafka
```

Then run the services in separate terminals:

```bash
mvn -pl order-service spring-boot:run
mvn -pl inventory-service spring-boot:run
```

## Build

```bash
mvn clean verify
```
