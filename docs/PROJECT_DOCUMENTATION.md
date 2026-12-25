# Project Documentation — Online Shopping Microservices Application

## 1. Objective & Overview

This project implements a distributed **Online Shopping Backend** using **Java 21**, **Spring Boot 3.5.16**, **Spring Cloud 2025.0.1**, **MySQL 8.x**, **OpenFeign**, **Eureka Service Discovery**, **Spring Cloud Gateway (WebFlux)**, and **Docker**.

Instead of building a single monolithic backend, each business capability runs as an independently deployable microservice with its own database and REST API.

## 2. Architecture & Component Responsibilities

Refer to the diagram in [architecture-diagram.svg](architecture-diagram.svg).

| Component | Port | Spring App Name | Database | Core Responsibility |
| --- | --- | --- | --- | --- |
| Eureka Server | `8761` | `discovery-server` | None | Maintains live registry of all microservice instances |
| API Gateway | `8080` | `api-gateway` | None | Single entry point; routes `/api/**` requests using `lb://` service IDs |
| Product Service | `8081` | `product-service` | `productdb` | Product catalog CRUD, search, category filter, stock reservation & restoration |
| User Service | `8082` | `user-service` | `userdb` | User registration, duplicate email validation, BCrypt hashing, profile CRUD |
| Order Service | `8083` | `order-service` | `orderdb` | Orchestrates order creation across User, Product & Payment services using OpenFeign |
| Payment Service | `8084` | `payment-service` | `paymentdb` | Simulated payment processing with transaction reference generation and failure simulation |

### Inter-Service Order Placement Flow (`POST /api/orders`)

1. Client calls `POST http://localhost:8080/api/orders` through the **API Gateway**.
2. Gateway resolves `ORDER-SERVICE` via **Eureka** and forwards the request.
3. **Order Service** uses **OpenFeign** declarative clients to coordinate:
   - `GET user-service/api/users/{userId}` — validates user exists.
   - `GET product-service/api/products/{productId}` — retrieves authoritative price & checks stock.
   - `PUT product-service/api/products/{productId}/reduce-stock?quantity={n}` — reserves inventory.
   - Saves Order in `orderdb` with status `PENDING` and server-computed `totalAmount`.
   - `POST payment-service/api/payments` — executes simulated payment (`UPI`, `CREDIT_CARD`, `DEBIT_CARD`, `NET_BANKING`, `COD`, `WALLET`).
4. On payment `SUCCESS`: Order becomes `CONFIRMED` with `paymentId` and `paymentStatus=SUCCESS`.
5. On payment `FAILED` or service error (compensating action / Saga style): Order becomes `PAYMENT_FAILED` and Order Service calls `PUT product-service/api/products/{productId}/restore-stock?quantity={n}` so inventory is never lost.
6. Cancelling an active (`PENDING`/`CONFIRMED`) order via `PUT /api/orders/{id}/status` with `{"status": "CANCELLED"}` also restores stock automatically.

## 3. Database Schema (MySQL 8.x)

SQL scripts are located in `sql/`:
- `01-init-databases.sql` — creates `userdb`, `productdb`, `orderdb`, `paymentdb`.
- `02-schema.sql` — creates all tables with constraints (`products`, `users`, `orders`, `payments`).
- `03-sample-data.sql` — seeds sample products.

### Key Tables

- **`productdb.products`**: `id`, `name`, `description`, `price (> 0)`, `quantity (>= 0)`, `category`, `created_at`, `updated_at`.
- **`userdb.users`**: `id`, `full_name`, `email (UNIQUE)`, `password (BCrypt hash)`, `phone`, `address`, `role`, `created_at`, `updated_at`.
- **`orderdb.orders`**: `id`, `user_id`, `product_id`, `product_name`, `quantity (> 0)`, `unit_price`, `total_amount`, `status`, `payment_id`, `payment_status`, `order_date`, `updated_at`.
- **`paymentdb.payments`**: `id`, `order_id`, `user_id`, `amount (> 0)`, `payment_method`, `transaction_reference (UNIQUE)`, `status`, `message`, `payment_date`.

*Security Note:* Real credit/debit card numbers and CVV values are **never** collected or stored. Payments are strictly simulated.

## 4. Complete REST API Reference (via API Gateway `http://localhost:8080`)

### Product Service (`/api/products`)

| Method | Endpoint | Purpose | Success Code |
| --- | --- | --- | --- |
| POST | `/api/products` | Add a new product | `201 Created` |
| GET | `/api/products` | List all products | `200 OK` |
| GET | `/api/products/{id}` | Get product by ID | `200 OK` |
| GET | `/api/products/search?name=...` | Search products by name | `200 OK` |
| GET | `/api/products/category/{category}` | Filter products by category | `200 OK` |
| PUT | `/api/products/{id}` | Update product details | `200 OK` |
| DELETE | `/api/products/{id}` | Delete a product | `204 No Content` |
| PUT | `/api/products/{id}/reduce-stock?quantity=n` | Decrease stock (used by Order Service) | `200 OK` |
| PUT | `/api/products/{id}/restore-stock?quantity=n` | Restore stock (compensation/cancel) | `200 OK` |

### User Service (`/api/users`)

| Method | Endpoint | Purpose | Success Code |
| --- | --- | --- | --- |
| POST | `/api/users` | Register a new user | `201 Created` |
| GET | `/api/users` | List all users (passwords omitted) | `200 OK` |
| GET | `/api/users/{id}` | Get user by ID | `200 OK` |
| PUT | `/api/users/{id}` | Update user profile | `200 OK` |
| DELETE | `/api/users/{id}` | Delete user | `204 No Content` |

### Order Service (`/api/orders`)

| Method | Endpoint | Purpose | Success Code |
| --- | --- | --- | --- |
| POST | `/api/orders` | Place an order (orchestrates User, Product & Payment) | `201 Created` |
| GET | `/api/orders` | List all orders | `200 OK` |
| GET | `/api/orders/{id}` | Get order by ID | `200 OK` |
| GET | `/api/orders/user/{userId}` | Get all orders placed by a user | `200 OK` |
| PUT | `/api/orders/{id}/status` | Update order status (`PENDING`, `CONFIRMED`, `SHIPPED`, `DELIVERED`, `CANCELLED`, `PAYMENT_FAILED`) | `200 OK` |
| DELETE | `/api/orders/{id}` | Delete order | `204 No Content` |

### Payment Service (`/api/payments`)

| Method | Endpoint | Purpose | Success Code |
| --- | --- | --- | --- |
| POST | `/api/payments` | Process simulated payment | `201 Created` |
| GET | `/api/payments` | List all payments | `200 OK` |
| GET | `/api/payments/{id}` | Get payment by ID | `200 OK` |
| GET | `/api/payments/order/{orderId}` | Get payments for an order | `200 OK` |
| GET | `/api/payments/user/{userId}` | Get payments for a user | `200 OK` |

### Infrastructure Endpoints

- Eureka Dashboard: `http://localhost:8761`
- Eureka Apps JSON: `http://localhost:8761/eureka/apps` (with `Accept: application/json`)
- Gateway Routes: `http://localhost:8080/actuator/gateway/routes`
- Service Health: `http://localhost:<port>/actuator/health`

## 5. Error Handling & Validation

Every business service uses Jakarta Bean Validation (`@Valid`, `@NotBlank`, `@Email`, `@Positive`, `@PositiveOrZero`, `@Size`) and a `@RestControllerAdvice` `GlobalExceptionHandler` returning structured JSON errors:
- `400 Bad Request` — validation failure or invalid status/payment method.
- `404 Not Found` — missing product, user, order, or payment ID.
- `409 Conflict` — duplicate user email or insufficient product stock.
- `503 Service Unavailable` — downstream microservice unreachable during OpenFeign call.

## 6. Deployment Options

1. **Standalone MySQL Mode** — Install MySQL 8.x, execute `sql/02-schema.sql`, set `DB_PASSWORD`, build with Maven, and run `.\start-all.ps1 -Profile mysql`.
2. **Optional H2 Demo Mode** — Run `.\start-all.ps1 -Profile h2` to launch all 6 services with in-memory H2 databases (no MySQL required).
3. **Docker Compose Mode** — Copy `.env.example` to `.env`, set `MYSQL_ROOT_PASSWORD`, and run `docker compose up --build -d`. Each service has a multi-stage `Dockerfile` (`maven:3.9-eclipse-temurin-21-alpine` → `eclipse-temurin:21-jre-alpine`).

## 7. Viva / Evaluation Quick Q&A

- **Why Database-per-Service?** Keeps services loosely coupled, independently deployable, and prevents one schema change from breaking other services.
- **What does Eureka Server do?** Acts as a dynamic phonebook (service registry). Microservices register their host/port on startup, and callers look up logical names like `PRODUCT-SERVICE` instead of hardcoding IP addresses.
- **Why use an API Gateway?** Clients only need one URL (`localhost:8080`). Gateway handles routing, load balancing (`lb://`), and cross-cutting concerns like CORS.
- **How do microservices communicate here?** Synchronously via **Spring Cloud OpenFeign** — an interface-driven HTTP client (`UserClient`, `ProductClient`, `PaymentClient`) integrated with Eureka and Spring Cloud LoadBalancer.
- **What happens if a payment fails after stock is reduced?** `OrderService` performs a compensating REST call (`restoreStock`) to `ProductService` and marks the order `PAYMENT_FAILED`, preventing inventory drift.
- **How are passwords protected?** `UserService` hashes passwords with **BCrypt** (`BCryptPasswordEncoder`) before persisting and uses a `UserResponse` record DTO + `@JsonProperty(WRITE_ONLY)` so hashes are never returned in API responses.
- **Why use `spring-cloud-starter-gateway-server-webflux`?** In Spring Cloud `2025.0.x`, Spring Cloud Gateway renamed the WebFlux starter artifact and property prefix (`spring.cloud.gateway.server.webflux.*`).
