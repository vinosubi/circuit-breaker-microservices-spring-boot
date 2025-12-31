Circuit Breaker Demo with Spring Boot & Resilience4j

A fault-tolerant microservices demo using Spring Boot 3.2.x, Spring Cloud Gateway, WebClient, and Resilience4j Circuit Breaker.
This project demonstrates how to prevent cascading failures and ensure graceful recovery when downstream services are unavailable.

📌 Project Overview

This system consists of three microservices:

API Gateway (Port 8080)
Routes incoming requests to downstream services using Spring Cloud Gateway.

Order Service (Port 8081)
Handles order placement and communicates with Inventory Service using WebClient.
Implements Circuit Breaker using Resilience4j.

Inventory Service (Port 8082)
Manages product stock availability.

🔐 Resilience Features
Circuit Breaker with fallback logic
Automatic transition between CLOSED → OPEN → HALF_OPEN
Observability via Spring Boot Actuator

🗄️ Databases

MySQL
-----
orderdb
inventorydb

🛠 Tech Stack
-------------
Spring Boot 3.2.x
Spring Cloud Gateway
Spring Data JPA
MySQL
WebClient (Reactive HTTP Client)
Resilience4j (Circuit Breaker)
Spring Boot Actuator
Lombok (Optional)

📁 Project Structure
circuit-breaker-demo/
├── api-gateway/
├── order-service/
└── inventory-service/

Step 1: Database Setup

Create required MySQL databases:
CREATE DATABASE orderdb;
CREATE DATABASE inventorydb;

Initial Inventory Data

Add the following file in
inventory-service/src/main/resources/data.sql

INSERT INTO inventory_entity (product_id, stock) VALUES (1, 50);


▶️ Running the Application

Start services in the following order:

1. inventory-service
2. order-service
3. api-gateway
Ensure MySQL is running before starting the services.

🧪 Testing with Postman
✅ 1. Success Case (All Services Running)

Request
POST http://localhost:8080/orders

Body
{
  "productId": 1,
  "quantity": 3
}
Expected Response
Order placed successfully

<img width="1163" height="721" alt="image" src="https://github.com/user-attachments/assets/49e9fb06-9e5f-4ee1-a768-b66fcfebf711" />

Health Check
   http://localhost:8081/actuator/health
<img width="1912" height="208" alt="image" src="https://github.com/user-attachments/assets/5626f8dc-022b-4c06-a76c-4690b81bc3e1" />


❌ 2. Trigger Circuit Breaker (Inventory Down)
Stop Inventory Service
Send 10–15 POST requests to /orders

Behavior

First ~10 calls:
⏱️ ~3 second delay + fallback response

After threshold reached:
⚡ Instant fallback response
First Hit
<img width="1237" height="713" alt="image" src="https://github.com/user-attachments/assets/26b8ad4f-6020-4ed1-aeda-79682bec2894" />

After 10 hit
<img width="1241" height="792" alt="image" src="https://github.com/user-attachments/assets/5d8602cb-c70f-4174-ad72-64718bc14f87" />

Verify Circuit Breaker State
GET http://localhost:8081/actuator/health

Response shows:
"state": "OPEN"
Health Check
   http://localhost:8081/actuator/health
   
<img width="1918" height="229" alt="image" src="https://github.com/user-attachments/assets/7db13fa2-7ee7-4b40-91f5-3b61e2c5fb18" />


🔄 3. HALF-OPEN & Recovery

Restart Inventory Service
Wait ~30 seconds
Send a few requests

<img width="1262" height="782" alt="image" src="https://github.com/user-attachments/assets/739c2a25-788e-43f2-86a7-448818375259" />

Observed States
HALF_OPEN after retry window
Health Check
   http://localhost:8081/actuator/health
   
<img width="1918" height="234" alt="image" src="https://github.com/user-attachments/assets/177c9963-a717-4655-b800-1668b56e7bec" />

Send 2-5 POST requests to /orders

<img width="1262" height="835" alt="image" src="https://github.com/user-attachments/assets/fde62f95-fe0d-4f46-829e-f0f3a0a42c8d" />

After 5 successful calls → CLOSED

<img width="1918" height="217" alt="image" src="https://github.com/user-attachments/assets/7cbc24fa-0042-42a5-b357-6680343da443" />



📊 Monitoring & Observability
Health Check
   http://localhost:8081/actuator/health
Circuit Breaker Events
  http://localhost:8081/actuator/circuitbreakerevents/inventoryCb


Conclusion

This project demonstrates a production-ready fault-tolerant microservices architecture:

🚀 Fast failure detection
🧯 Graceful fallback handling
🔄 Automatic recovery
👁️ Clear observability with Actuator
