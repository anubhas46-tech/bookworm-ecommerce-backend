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
- **Pre-seeded Order**: `ORD-SAMPLE-001` (placed 24 hours ago, eligible for testing the 48-hour cancellation policy)

---

## 🧪 Running Automated Tests

```bash
mvn test
```

The test suite covers:
- **`OrderServiceTest`**: Validates 48-hour order cancellation rule (within 48h vs past 48h) and Buy In Again functionality.
- **`PaymentAndRewardsServiceTest`**: Validates payment options and gift points redemption discount calculation.
- **`EcommerceFullFlowIntegrationTest`**: End-to-end `@SpringBootTest` and `MockMvc` tests verifying all 12 journeys.

---

## 🛡️ Security & Compliance Standards

- **Service Binding**: Binds strictly to `127.0.0.1` / localhost (never `0.0.0.0`).
- **Error Handling**: Generic error messages without stack trace or system information disclosure.
- **Password Security**: BCrypt password hashing (`BCryptPasswordEncoder`).
- **Containerization**: Non-root user execution (`USER 1001`) with Red Hat UBI runtime image.

---

## 📋 Capstone Submission Steps (Slide 12)

1. **Git Initialization & Branching**:
   ```bash
   git init
   git checkout -b feature/api-implementation
   git add .
   git commit -m "Implement Spring Boot API for e-commerce bookstore with OpenAPI spec"
   ```
2. **Push to Personal GitHub**:
   ```bash
   git remote add origin <your-github-repo-url>
   git push -u origin feature/api-implementation
   ```
3. **Pull Request**:
   - Create a Pull Request with API documentation and provide access to your Manager.
4. **Video Recording**:
   - Record a 3-5 minute video demonstrating:
     - Architecture & OpenAPI spec overview
     - Login & catalogue browsing with tentative delivery dates
     - Cart addition & Gift points redemption during checkout
     - Order history, **Buy In Again** feature, and **48-Hour Order Cancellation** test
     - Submitting the PR for manager review
