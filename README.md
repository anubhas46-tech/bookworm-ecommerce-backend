# E-Commerce Bookstore Backend (Spring Boot 3 & Java 21)

> **Applied AI Specialist Capstone Project**  
> AI-Augmented E-Commerce Platform Backend with Spring Boot 3, Java 21, PostgreSQL / H2, and OpenAPI 3.0.

---

## 📖 Overview

This repository contains the complete backend solution for the E-Commerce Bookstore platform specified in the Capstone project instructions (**Slides 3, 11, and 12**).

The application is built using **Spring Boot 3.3.4** and **Java 21**, implementing all **12 customer journeys** across three core modules:
1. **E-Store Home & Authentication**
2. **Product Catalogue & Shopping Cart**
3. **Payment, Gift Points Redemption, Order History & 48-Hour Order Cancellation**

---
## ⚡ Quick Start

Requirements: **JDK 21**. Maven is not required: the included Maven wrapper (`mvnw`) downloads it on first run. No database setup is needed; the default profile uses an in-memory H2 database with seed data.

```bash
git clone https://github.com/anubhas46-tech/bookworm-ecommerce-backend.git
cd bookworm-ecommerce-backend
./mvnw spring-boot:run        # Windows: .\mvnw.cmd spring-boot:run  (or run.bat)
```

When the log shows `Started EcommerceApplication`, open:

| What | URL |
| :--- | :--- |
| **Book Worm web storefront** | http://127.0.0.1:8080/ |
| **Swagger UI (interactive API docs)** | http://127.0.0.1:8080/swagger-ui.html |
| **OpenAPI JSON** | http://127.0.0.1:8080/v3/api-docs |

The application runs locally on your machine (it binds to 127.0.0.1 only and is not hosted online), so these links work once the app is started.

Sign in with the seeded customer `alice@example.com` / `SecureP@ssw0rd!`.

---

## 📁 Project Structure

```
src/main/java/com/capstone/ecommerce/
├── controller/   REST endpoints (Auth, Catalogue, Cart, Address, Payment, Orders, Recommendations)
├── service/      Business rules (48-hour cancellation, gift points, tax, recommendations)
├── repository/   Spring Data JPA repositories
├── entity/       JPA entities (User, Book, Cart, Order, ...)
├── dto/          Request/response contracts
├── exception/    Custom exceptions and GlobalExceptionHandler
└── config/       Security, OpenAPI and seed-data configuration
src/main/resources/static/index.html   Book Worm web storefront
src/test/java/                         Unit and integration tests
openapi/ecommerce-api.yaml             OpenAPI 3.0 contract
k8s/, Dockerfile, docker-compose.yml   Deployment files
docs/                                  Data model design and test scenarios
```

---

## 🔌 Example API Calls

```bash
# 1. Log in (returns userId, token and gift-point balance)
curl -X POST http://127.0.0.1:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"alice@example.com","password":"SecureP@ssw0rd!"}'

# 2. Browse the catalogue
curl http://127.0.0.1:8080/api/books

# 3. Add a book to the basket (returns subtotal, 8% tax and total)
curl -X POST http://127.0.0.1:8080/api/cart/1/items \
  -H "Content-Type: application/json" \
  -d '{"bookId":1,"quantity":1}'

# 4. Check out (returns the order number and the cancellation deadline)
curl -X POST http://127.0.0.1:8080/api/orders/checkout \
  -H "Content-Type: application/json" \
  -d '{"userId":1,"deliveryAddressId":1,"paymentMethod":"CREDIT_CARD","pointsToRedeem":100}'

# 5. Cancel an order within 48 hours
curl -X POST http://127.0.0.1:8080/api/orders/1/cancel \
  -H "Content-Type: application/json" \
  -d '{"reason":"Changed my mind"}'
```

Business rules: orders can be cancelled only within 48 hours and only while not shipped or delivered, which restores stock and returns any redeemed gift points; 100 gift points equal $1.00; a new account receives 500 welcome points. Errors are returned as clean JSON without stack traces.

---



## 🤖 How This Was Built with IBM Bob

This backend was designed and implemented with **IBM Bob**, an agentic coding assistant, working in three modes:

| Step | Bob mode | What was done | Result in this repo |
| :--- | :--- | :--- | :--- |
| 1 | **Plan** | Turned the capstone requirements (12 customer journeys) into a step-by-step plan | [`ecommerce-capstone-plan.md`](ecommerce-capstone-plan.md), [`docs/data-model-design.md`](docs/data-model-design.md) |
| 2 | **Agent** | Generated the layered Spring Boot code, security config, tests and deployment files | `src/main/java` (controller / service / repository / entity / dto / exception), `src/test`, `Dockerfile`, `k8s/` |
| 3 | **Agent** | Wrote the OpenAPI contract and test scenarios, then verified the API end to end | [`openapi/ecommerce-api.yaml`](openapi/ecommerce-api.yaml), [`docs/test-scenarios-and-api-testcases.md`](docs/test-scenarios-and-api-testcases.md) |

Project rules given to Bob were applied throughout: localhost-only binding, BCrypt password hashing, no stack traces in error responses, no hardcoded secrets (database credentials come from environment variables) and a non-root container image.

---

## 🏗️ Architecture

```
Client (Book Worm web page or Swagger UI)
        │  REST / JSON
        ▼
Controller  →  Service  →  Repository  →  Database (H2 dev / PostgreSQL)
(validation)   (business     (Spring Data
                rules)        JPA)
```

- **Controllers** expose the `/api/...` endpoints and are documented with OpenAPI annotations.
- **Services** hold the business rules, for example the 48-hour cancellation rule and gift-point redemption.
- **DTOs** keep API contracts separate from JPA entities.
- **`GlobalExceptionHandler`** turns errors into clean JSON responses.
- **Book Worm**, the web storefront in `src/main/resources/static/index.html`, is served at `http://127.0.0.1:8080/` and calls the same API.

---

## 🗺️ Slide 3: Customer Journeys & API Endpoints

| Journey # | Step / Feature | REST API Endpoint | HTTP Method | Description |
| :---: | :--- | :--- | :---: | :--- |
| **1** | Login Page | `/api/auth/login` | `POST` | Authenticate customer and retrieve token & points |
| **2** | User Authentication | `/api/auth/register` | `POST` | Register new customer account with 500 welcome gift points |
| **3** | Order History & Buy In Again | `/api/orders/history/user/{userId}`<br>`/api/orders/{orderId}/buy-again` | `GET`<br>`POST` | Browse past orders; **Buy In Again** repopulates shopping basket with previous items |
| **4** | Personalized Recommendations | `/api/recommendations/user/{userId}` | `GET` | Recommends books based on user purchase history and category affinities |
| **5** | Select Category of Products | `/api/categories` | `GET` | Retrieve list of all book categories (AI, Cloud, System Design, etc.) |
| **6** | Browse Brands / Publishers | `/api/brands` | `GET` | Retrieve list of publishers (O'Reilly, Manning, Packt, Addison-Wesley, etc.) |
| **7** | Select Product & Delivery Date | `/api/books/{id}`<br>`/api/books/{id}/related` | `GET`<br>`GET` | Product details tagged with **Tentative Delivery Date** and related books for selection |
| **8** | Add Product(s) to Basket | `/api/cart/{userId}`<br>`/api/cart/{userId}/items` | `GET`<br>`POST` | Shopping cart / basket management (add, update quantity, remove, calculate tax & total) |
| **9** | Select Address for Delivery | `/api/users/{userId}/addresses` | `GET`<br>`POST` | List and create delivery addresses for checkout |
| **10** | Payment Options & Gift Points | `/api/payments/methods`<br>`/api/gift-points/user/{userId}`<br>`/api/gift-points/redeem` | `GET`<br>`GET`<br>`POST` | Choose payment option (Credit/Debit/NetBanking/UPI) and **Redeem Gift Points** for instant discount |
| **11** | Payment Confirmation | `/api/orders/checkout` | `POST` | Commit purchase, deduct points, process payment transaction, and confirm order |
| **12** | Purchase Confirmation & Cancellation | `/api/orders/{orderId}`<br>`/api/orders/{orderId}/cancel` | `GET`<br>`POST` | Purchase confirmation with 48h policy window; **Cancel Order within 48 Hours** with automatic refund |

---

## 💻 Software Prerequisites & Setup

### Do you need to download any software?
To run and develop this project on your local machine, here are the recommendations:

1. **Java 21 Development Kit (JDK 21)** *(Required)*:
   - Download: [Eclipse Temurin OpenJDK 21](https://adoptium.net/temurin/releases/?version=21) or Amazon Corretto 21.
2. **Apache Maven (3.9+)** *(Required for CLI builds)*:
   - Download: [Apache Maven](https://maven.apache.org/download.cgi) (or open the project directly in **IntelliJ IDEA** or **VS Code**, which bundle Maven automatically).
3. **Database** *(Zero-Config Available)*:
   - **Default (Zero-Config)**: The application comes configured with an **in-memory H2 database** and automatic seed data. You can start testing immediately without installing any database server!
   - **PostgreSQL (Optional for Production)**: Download from [PostgreSQL Community Edition](https://www.postgresql.org/download/) or use Docker (`docker-compose up -d`).
4. **API Testing / UI**:
   - You can test directly through your browser using the built-in **Swagger UI** at `http://localhost:8080/swagger-ui.html` (no Postman/Insomnia download strictly required).

---

## 🚀 Running the Application

### 1. Build and Run with Maven (Default H2 Profile)
```bash
# Build the project
mvn clean install

# Run the Spring Boot application
mvn spring-boot:run
```

### 2. Run with PostgreSQL (Optional)
For Kubernetes, create the secret once before applying the manifests in `k8s/`:
```bash
kubectl create secret generic bookstore-db-secret --from-literal=password='<choose-a-strong-password>'
```

The database password is never stored in the repository. Set it in your shell first (use your own value):
```powershell
$env:DB_PASSWORD = "<choose-a-strong-password>"
```
```bash
# Start PostgreSQL container
docker-compose up postgres-db -d

# Run application with postgres profile
mvn spring-boot:run -Dspring-boot.run.profiles=postgres
```

---

## 🔍 Interactive API Documentation (Swagger UI)

Once the application is running, open your web browser:
- **Swagger UI**: [http://127.0.0.1:8080/swagger-ui.html](http://127.0.0.1:8080/swagger-ui.html)
- **OpenAPI 3.0 Spec**: [http://127.0.0.1:8080/v3/api-docs](http://127.0.0.1:8080/v3/api-docs)
- **OpenAPI File**: Located at [`openapi/ecommerce-api.yaml`](openapi/ecommerce-api.yaml)
- **H2 Database Console**: [http://127.0.0.1:8080/h2-console](http://127.0.0.1:8080/h2-console) (JDBC URL: `jdbc:h2:mem:bookstoredb`, User: `sa`, Password: *(empty)*)

---

## 👤 Pre-Seeded Test Credentials

On application startup, sample categories, brands, books, and a customer account are automatically seeded:

- **Email**: `alice@example.com`
- **Password**: `SecureP@ssw0rd!`
- **Initial Gift Points**: `500 points` ($5.00 cash equivalent)
- **Pre-seeded Address**: `100 Innovation Way, Suite 400, Austin, TX`
- **Pre-seeded Order**: `ORD-BW-2026-001` (placed 24 hours ago, eligible for testing the 48-hour cancellation policy)

---

## 🧪 Running Automated Tests

```bash
mvn test
```

The test suite covers:
- **`OrderServiceTest`**: Validates the 48-hour order cancellation rule (within 48h vs past 48h), gift-point refund on cancellation, and Buy In Again functionality.
- **`PaymentAndRewardsServiceTest`**: Validates payment options and gift points redemption discount calculation.
- **`EcommerceFullFlowIntegrationTest`**: End-to-end `@SpringBootTest` and `MockMvc` tests verifying all 12 journeys.

---

## 🛡️ Security & Compliance Standards

- **Service Binding**: Binds strictly to `127.0.0.1` / localhost (never `0.0.0.0`).
- **Error Handling**: Generic error messages without stack trace or system information disclosure.
- **Password Security**: BCrypt password hashing (`BCryptPasswordEncoder`).
- **Containerization**: Non-root user execution (`USER 1001`) with Red Hat UBI runtime image.

