# Live End-to-End Verification Log

Executed on **2026-12-24** using Java 21.0.12.1 LTS, Maven 3.9.16, Spring Boot 3.5.16, and Spring Cloud 2025.0.1.

> **Note:** Because MySQL Server and Docker are not yet installed on this machine, live end-to-end verification was executed using the optional in-memory `h2` profile (`--spring.profiles.active=h2`). Default configuration in every service (`application.properties`) and `docker-compose.yml` targets **MySQL 8.x**.

## 1. Maven Build & Unit Tests (`mvn clean package`)

| Service | Result | Unit Tests |
| --- | --- | --- |
| `discovery-server` | `BUILD SUCCESS` | — |
| `product-service` | `BUILD SUCCESS` | 3 run, 0 failures, 0 errors |
| `user-service` | `BUILD SUCCESS` | 2 run, 0 failures, 0 errors |
| `payment-service` | `BUILD SUCCESS` | 2 run, 0 failures, 0 errors |
| `order-service` | `BUILD SUCCESS` | 2 run, 0 failures, 0 errors |
| `api-gateway` | `BUILD SUCCESS` | — |

## 2. Live Integration Flow (via API Gateway `http://localhost:8080`)

```text
[OK] discovery-server is UP (http://localhost:8761/actuator/health)
[OK] product-service is UP (http://localhost:8081/actuator/health)
[OK] user-service is UP (http://localhost:8082/actuator/health)
[OK] payment-service is UP (http://localhost:8084/actuator/health)
[OK] order-service is UP (http://localhost:8083/actuator/health)
[OK] api-gateway is UP (http://localhost:8080/actuator/health)
[OK] All Eureka services registered: API-GATEWAY, PAYMENT-SERVICE, ORDER-SERVICE, PRODUCT-SERVICE, USER-SERVICE

--- 1. Product Service CRUD (via API Gateway) ---
Created Product ID=1, Name=Laptop, Price=55000.0, Stock=10
Search 'Lap' count=1

--- 2. User Service Registration (via API Gateway) ---
Created User ID=1, Email=aarav.sharma@example.com, Role=CUSTOMER, PasswordExposed=False
Duplicate Email Check HTTP Status=409 (expected 409)

--- 3. Order Placement (SUCCESS Payment via OpenFeign) ---
Order ID=1, Status=CONFIRMED, Total=110000.0, PaymentID=1, PaymentStatus=SUCCESS
Product Stock after Order (10 -> 8): 8

--- 4. Order Placement (SIMULATED PAYMENT FAILURE -> Stock Restored) ---
Failed Order ID=2, Status=PAYMENT_FAILED, PaymentStatus=FAILED
Product Stock after Payment Failure (should stay 8): 8

--- 5. Order Status Update & Payment Lookup ---
Order ID=1 updated Status=SHIPPED
Payments for Order 1: count=1, TxRef=TXN-F3450BAC-D78, Method=UPI

--- 6. Cancel Order Flow (Restores Stock) ---
Cancelled Order ID=3, Status=CANCELLED, Stock restored back to 8 (expected 8)

--- 7. Gateway Routes Check ---
Gateway active routes count=9
  Route: product-service -> lb://PRODUCT-SERVICE
  Route: user-service -> lb://USER-SERVICE
  Route: order-service -> lb://ORDER-SERVICE
  Route: payment-service -> lb://PAYMENT-SERVICE

=== ALL END-TO-END VERIFICATION CHECKS PASSED ===
```
