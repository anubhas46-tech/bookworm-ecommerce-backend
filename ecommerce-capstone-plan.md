# E-Commerce Book Store Backend - Capstone Implementation Plan

## Top-Level Overview
This project implements a complete, production-grade Spring Boot 3.x RESTful backend application with Java 21 for the E-Commerce Bookstore platform specified in the Capstone instructions (Slides 3, 11, and 12). The system covers all 12 customer journeys across Home, Catalogue, Cart, Payment, and Order Management with full OpenAPI 3.0 documentation, PostgreSQL/H2 database support, automated tests, and IBM security compliance.

---

## Sub-Tasks

### Sub-Task 1: OpenAPI 3.0 Specification & Domain Design
- **Intent**: Define the complete contract and data models for all 12 customer journeys in a formal OpenAPI 3.0 specification (`openapi.yaml`).
- **Expected Outcomes**: Valid OpenAPI 3.0 YAML specification document containing all schemas, requests, responses, status codes, and security schemes for the bookstore API.
- **Todo List**:
  1. [x] Define domain entity schemas: `User`, `Address`, `Category`, `Brand`, `Book`, `Cart`, `CartItem`, `Order`, `OrderItem`, `PaymentRequest`, `PaymentResponse`, `GiftPointAccount`, `RecommendationResponse`.
  2. [x] Define API endpoints for Authentication & User (`/api/auth/login`, `/api/auth/register`, `/api/users/{id}/addresses`).
  3. [x] Define API endpoints for Catalogue browsing & Search (`/api/categories`, `/api/brands`, `/api/books`, `/api/books/{id}`, `/api/books/{id}/related`).
  4. [x] Define API endpoints for Shopping Cart (`/api/cart`, `/api/cart/items`, `/api/cart/items/{id}`).
  5. [x] Define API endpoints for Payment & Gift Points (`/api/payments/methods`, `/api/gift-points/balance`, `/api/gift-points/redeem`, `/api/payments/process`).
  6. [x] Define API endpoints for Order Management (`/api/orders/checkout`, `/api/orders/history`, `/api/orders/{id}`, `/api/orders/{id}/buy-again`, `/api/orders/{id}/cancel`).
  7. [x] Define API endpoints for Recommendations (`/api/recommendations/user/{userId}`).
- **Relevant Context**: Slide 3 (12 customer journey steps) and Slide 12 (Step 3: Generate API Specification).
- **Status**: `[x] done`

---

### Sub-Task 2: Spring Boot 3 Project Scaffolding & Configuration
- **Intent**: Set up the Maven project structure for Java 21, Spring Boot 3.x, JPA, PostgreSQL/H2, Springdoc OpenAPI, and Spring Security.
- **Expected Outcomes**: Compilable Maven project structure with `pom.xml`, `application.yml` (multi-profile for dev/postgres and test/h2), and base package layout.
- **Todo List**:
  1. [x] Create `pom.xml` configured with Java 21, Spring Boot 3.3+, Spring Data JPA, Spring Web, Spring Security, Spring Validation, Springdoc OpenAPI (Swagger UI), PostgreSQL Driver, H2 Database, and Lombok/Test starters.
  2. [x] Create standard directory layout under `src/main/java/com/capstone/ecommerce/` and `src/main/resources/`.
  3. [x] Configure `application.yml` and `application-postgres.yml` with port 8080/localhost binding, PostgreSQL config, H2 in-memory test config, JPA DDL settings, and Swagger UI path.
  4. [x] Configure Spring Security filter chain with stateless token auth, BCrypt password encoder, and permitted OpenAPI paths (`/swagger-ui/**`, `/v3/api-docs/**`).
- **Relevant Context**: Slide 11 & Slide 12 (Steps 4-6).
- **Status**: `[x] done`

---

### Sub-Task 3: Data Layer (JPA Entities, Repositories & Seed Data)
- **Intent**: Implement the relational database model and Spring Data JPA repositories with initial sample catalog and user seed data.
- **Expected Outcomes**: JPA entity classes mapped with constraints, Spring Data repositories for all entities, and `data.sql` / seed service providing realistic book catalog data.
- **Todo List**:
  1. [x] Implement JPA entities: `User`, `Address`, `Category`, `Brand`, `Book`, `Cart`, `CartItem`, `Order`, `OrderItem`, `PaymentTransaction`, `GiftPointAccount`.
  2. [x] Implement Spring Data JPA repositories: `UserRepository`, `AddressRepository`, `CategoryRepository`, `BrandRepository`, `BookRepository`, `CartRepository`, `CartItemRepository`, `OrderRepository`, `PaymentTransactionRepository`, `GiftPointRepository`.
  3. [x] Add query methods (e.g., find by category, find by brand, find user orders sorted by date, find order within 48h window).
  4. [x] Create seed data populator for categories, brands, sample books (with genres, prices, tentative delivery offsets), and a test user with sample points.
- **Relevant Context**: Slide 3 journeys (Categories, Brands, Books, Order History, Gift Points).
- **Status**: `[x] done`

---

### Sub-Task 4: Service Layer & Core Business Logic
- **Intent**: Implement the business rules for catalog search, tentative delivery dates, cart calculations, order checkout, 48-hour order cancellation, "Buy It Again", gift points redemption, and personalized recommendations.
- **Expected Outcomes**: Service layer with unit-testable business logic implementing all Slide 3 requirements.
- **Todo List**:
  1. [x] `AuthService` & `AddressService`: User registration, authentication, address management.
  2. [x] `CatalogService`: Filter books by category and brand, fetch book details with computed tentative delivery date, fetch related books in the same category/author.
  3. [x] `CartService`: Add to basket, update quantities, remove items, calculate subtotal and taxes.
  4. [x] `OrderService`:
     - Checkout conversion from Cart to Order with delivery address and payment verification.
     - Order history retrieval.
     - "Buy In Again" logic (re-populating cart or quickly re-ordering previous items).
     - 48-Hour Order Cancellation rule: check `Duration.between(order.getCreatedAt(), now()) <= 48 hours` to allow cancellation and refund/status update.
  5. [x] `PaymentAndRewardsService`: Payment processing (Credit/Debit card simulation) and Gift points redemption logic (deducting points from balance and discounting order total).
  6. [x] `RecommendationService`: Generate recommendations based on the user's past purchase categories and top-selling books.
- **Relevant Context**: Slide 3 (steps 2, 3, 4, 7, 8, 10, 12).
- **Status**: `[x] done`

---

### Sub-Task 5: REST API Controllers & Exception Handling
- **Intent**: Expose REST endpoints matching the OpenAPI specification with input validation, DTO mapping, and standardized error handling.
- **Expected Outcomes**: Complete set of REST controllers exposing all endpoints with Swagger annotations and a centralized error response handler.
- **Todo List**:
  1. [x] Implement DTO records/classes for requests and responses (`AuthRequest`, `AuthResponse`, `BookDTO`, `CartDTO`, `OrderDTO`, `CheckoutRequest`, `PaymentDTO`, `RedeemPointsRequest`).
  2. [x] Implement `AuthController`, `BookCatalogController`, `CartController`, `OrderController`, `PaymentController`, `RecommendationController`, and `AddressController`.
  3. [x] Implement `GlobalExceptionHandler` (`@RestControllerAdvice`) handling validation errors, `ResourceNotFoundException`, `BusinessException` (e.g., cancellation past 48 hours, insufficient gift points), returning structured RFC 7807/JSON error responses without leaking stack traces.
- **Relevant Context**: Slide 3 (all journeys) and Slide 12 (Step 8: Test APIs).
- **Status**: `[x] done`

---

### Sub-Task 6: Automated Testing & Validation
- **Intent**: Implement comprehensive unit and integration tests to verify all 12 customer journeys and edge cases.
- **Expected Outcomes**: All tests passing cleanly via `./mvnw test` / `mvn test` using H2 in-memory database.
- **Todo List**:
  1. [x] Write unit tests for `OrderService` (verifying 48-hour cancellation policy, buy-it-again, checkout).
  2. [x] Write unit tests for `CartService` and `PaymentAndRewardsService` (gift point redemption calculations).
  3. [x] Write unit tests for `RecommendationService` (history-based recommendations).
  4. [x] Write integration tests with `@SpringBootTest` and `MockMvc` for all REST controllers.
  5. [x] Execute test suite and verify 100% build and test pass rate.
- **Relevant Context**: Slide 11 & Slide 12 (Step 7: Build & Run Application, Step 8: Test APIs).
- **Status**: `[x] done`

---

### Sub-Task 7: Containerization, Documentation & Capstone Submission Guide
- **Intent**: Package the application with secure containerization and complete documentation for local run, testing, and capstone submission.
- **Expected Outcomes**: Secure Dockerfile (Red Hat UBI base, non-root user), `docker-compose.yml` for PostgreSQL, and detailed `README.md`.
- **Todo List**:
  1. [x] Create compliant `Dockerfile` using `registry.redhat.io/ubi9/openjdk-21-runtime` running as non-root user.
  2. [x] Create `docker-compose.yml` for running PostgreSQL alongside the Spring Boot app.
  3. [x] Create `README.md` detailing:
     - Architecture and Domain Model diagram
     - Step-by-step instructions to run locally (Maven / Docker)
     - Swagger UI and API endpoints reference
     - Test execution and verification results
     - Capstone submission checklist (Slides 11-12 workflow)
- **Relevant Context**: Slide 11 (Deployment & PR submission) and Slide 12.
- **Status**: `[x] done`
