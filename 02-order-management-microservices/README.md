# Order Management System (Spring Boot Microservices)

Four Spring Boot services that work together: an API gateway that checks JWT tokens, a user service
for registration and login, an inventory service for products and stock, and an order service.
Orders and stock updates talk to each other asynchronously through Apache Kafka.

## Architecture
```
                         +--> user-service (8081)      -> users_db
Client --> api-gateway --+--> inventory-service (8082) -> inventory_db
          (8080, JWT)    +--> order-service (8083)     -> orders_db

order-service --[order-placed]--> Kafka --> inventory-service (reserves stock)
order-service <--[inventory-result]-- Kafka <-- inventory-service (CONFIRMED / REJECTED)
```
- **api-gateway**: Spring Cloud Gateway. Validates the JWT, then forwards `X-User-Id` and `X-User-Role` headers.
- **user-service**: register and login, BCrypt password hashing, issues JWTs.
- **inventory-service**: product CRUD, and a Kafka consumer that reserves stock.
- **order-service**: places orders for the logged-in user, publishes events, updates status when the inventory result arrives.
- Each service has its **own PostgreSQL database**.

## Order flow
1. Client calls `POST /api/orders`. The order is saved as `PLACED` and an `order-placed` event is sent to Kafka.
2. Inventory consumes the event and runs one atomic SQL update (`stock = stock - qty WHERE stock >= qty`).
3. Inventory publishes `inventory-result` (`CONFIRMED` or `REJECTED`).
4. Order service consumes it and sets the order status. Poll `GET /api/orders/{id}` to see it change.

## Tech stack
Java 17, Spring Boot 3.2, Spring Cloud Gateway, Spring Data JPA, PostgreSQL, Apache Kafka (KRaft mode),
JWT (jjwt), Swagger/OpenAPI (springdoc), Docker Compose, JUnit 5, Maven multi-module build.

## Run it
Requires Java 17, Maven and Docker.
```bash
mvn clean package -DskipTests
docker compose up --build
```
Swagger UIs (direct to each service, for exploring): 
`http://localhost:8081/swagger-ui.html`, `http://localhost:8082/swagger-ui.html`, `http://localhost:8083/swagger-ui.html`

## Try it (always through the gateway on port 8080)
```bash
# 1. register and log in
curl -X POST localhost:8080/api/auth/register -H "Content-Type: application/json" \
  -d '{"email":"rahul@example.com","password":"password123"}'
TOKEN=$(curl -s -X POST localhost:8080/api/auth/login -H "Content-Type: application/json" \
  -d '{"email":"rahul@example.com","password":"password123"}' | sed 's/.*"token":"\([^"]*\)".*/\1/')

# 2. create a product with 5 in stock
curl -X POST localhost:8080/api/products -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" -d '{"name":"Keyboard","price":1999.00,"stock":5}'

# 3. order 2 of them, then check the status (CONFIRMED after a moment)
curl -X POST localhost:8080/api/orders -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" -d '{"productId":1,"quantity":2}'
curl localhost:8080/api/orders/1 -H "Authorization: Bearer $TOKEN"

# 4. order 10 (more than the remaining stock) -> status becomes REJECTED
curl -X POST localhost:8080/api/orders -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" -d '{"productId":1,"quantity":10}'
```
Without a token the gateway returns `401`.

## Design decisions
- **Event-driven order/stock flow:** the order API answers immediately and stock is handled asynchronously.
- **Atomic stock update:** one SQL statement does the check and the decrement, so concurrent orders cannot oversell.
- **Gateway handles authentication:** services trust `X-User-Id`, and the gateway strips any client-supplied copy of that header.
- **Database per service:** no shared tables, so services can change independently.
- **Event classes are copied per service** instead of a shared library, to keep services loosely coupled.

## Known limitations and next steps
- The services trust the gateway. In production they should not be reachable directly (here the ports are published only for Swagger and demos).
- Kafka messages are at-least-once. A duplicate `order-placed` message would reserve stock twice. Fix: store processed order ids (idempotent consumer).
- The event is sent after the DB commit, so a crash in between could lose it. Fix: transactional outbox pattern.
- No service discovery, circuit breakers or role checks yet (Eureka, Resilience4j and role-based endpoints are natural next steps).
- Schema comes from `ddl-auto: update`. A migration tool such as Flyway is better for real deployments.

## Tests
```bash
mvn test
```
