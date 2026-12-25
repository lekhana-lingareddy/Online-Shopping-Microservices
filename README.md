# Online Shopping Microservices Application

A complete **Online Shopping Backend** built with **Java 21 LTS**, **Spring Boot 3.5.x**, **Spring Cloud 2025.0.x**, **MySQL 8.x**, **OpenFeign**, **Eureka Service Discovery**, **Spring Cloud Gateway**, and **Docker Compose**.

![Architecture Diagram](docs/architecture-diagram.svg)

## Services & Ports

| Service | Folder | Port | Database | Responsibility |
| --- | --- | --- | --- | --- |
| **API Gateway** | `api-gateway/` | `8080` | — | Centralized entry point, routing (`lb://`), CORS |
| **Product Service** | `product-service/` | `8081` | `productdb` | Product catalog CRUD, search, stock reduce/restore |
| **User Service** | `user-service/` | `8082` | `userdb` | User registration & CRUD, BCrypt password hashing |
| **Order Service** | `order-service/` | `8083` | `orderdb` | Order placement & lifecycle via OpenFeign |
| **Payment Service** | `payment-service/` | `8084` | `paymentdb` | Simulated payment processing (no real card data) |
| **Eureka Server** | `discovery-server/` | `8761` | — | Service registration & discovery dashboard |

Each business microservice owns an **isolated database** (Database-per-Service pattern) with no shared JPA entities or cross-database foreign keys.

## Repository Structure

```text
online-shopping-microservices/
├── discovery-server/      # Eureka Server (8761)
├── api-gateway/           # Spring Cloud Gateway WebFlux (8080)
├── product-service/       # Product CRUD & stock management (8081)
├── user-service/          # User registration & management (8082)
├── order-service/         # Orders + OpenFeign orchestrator (8083)
├── payment-service/       # Simulated payment processing (8084)
├── sql/                   # MySQL init, schema, and seed scripts
├── postman/               # Postman collection & local environment
├── docs/                  # Architecture diagram & project documentation
├── docker-compose.yml     # Full stack Docker orchestration
├── .env.example           # Example environment variables for Docker
├── start-all.ps1          # Helper script to start all 6 JARs on Windows
└── stop-all.ps1           # Helper script to stop all running JARs
```

## Quick Start

### Option 1: Run Product Service Standalone (Stage 2 Target)

1. Start MySQL 8.x and run `sql/01-init-databases.sql`.
2. Set your MySQL password as an environment variable and run:

```powershell
cd product-service
$env:DB_PASSWORD="your_mysql_password"
$env:EUREKA_ENABLED="false"
mvn spring-boot:run
```

### Option 2: Run All 6 Services with MySQL (Local JARs)

1. Initialize databases using `sql/02-schema.sql` (and optionally `sql/03-sample-data.sql`).
2. Package each service with `mvn clean package -DskipTests`.
3. Export `DB_PASSWORD` and run:

```powershell
$env:DB_PASSWORD="your_mysql_password"
.\start-all.ps1 -Profile mysql
```

### Option 3: Quick Local Demo Without MySQL (H2 In-Memory Profile)

Every business service includes an optional `h2` profile so you can demo all 6 services, Eureka registration, API Gateway routing, and OpenFeign order-to-payment flows without installing MySQL:

```powershell
.\start-all.ps1 -Profile h2
```

Stop all services with `.\stop-all.ps1`.

### Option 4: Run Everything with Docker Compose

```powershell
copy .env.example .env
# Edit .env to set MYSQL_ROOT_PASSWORD
docker compose up --build -d
```

## Testing with Postman

1. Import `postman/Online-Shopping-Microservices.postman_collection.json`.
2. Import `postman/Local-Gateway.postman_environment.json` and select it.
3. Run requests through the API Gateway (`http://localhost:8080/api/...`).
4. Check registered services at `http://localhost:8761`.

## Documentation

- Full project report, API reference, database schema, and viva Q&A: [docs/PROJECT_DOCUMENTATION.md](docs/PROJECT_DOCUMENTATION.md)
- Architecture diagram: [docs/architecture-diagram.svg](docs/architecture-diagram.svg)
