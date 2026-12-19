# ICA Agent: Test Scenarios & API Test Case Suite

> **Generated for Applied AI Specialist Capstone Project**  
> Covers functional test scenarios, edge cases, and API test matrices for all 12 Customer Journeys.

---

## 1. Test Scenarios Matrix

| Scenario ID | Journey Reference | Test Scenario Description | Expected Outcome | Execution Status |
| :--- | :--- | :--- | :--- | :---: |
| **TS-001** | Journey 1 & 2 (Auth) | User registration with valid email, name, and strong password | `201 Created`, token returned, 500 welcome gift points credited | **PASS** |
| **TS-002** | Journey 1 & 2 (Auth) | User registration with duplicate email | `400 Bad Request` with structured error message | **PASS** |
| **TS-003** | Journey 1 & 2 (Auth) | User login with valid credentials | `200 OK`, token and active gift points returned | **PASS** |
| **TS-004** | Journey 1 & 2 (Auth) | User login with invalid password | `401 Unauthorized`, generic security message | **PASS** |
| **TS-005** | Journey 5 & 6 (Catalogue) | Browse categories and brands | `200 OK`, non-empty array of categories and brands | **PASS** |
| **TS-006** | Journey 3 & 5 (Search) | Filter books by category ID and brand ID | `200 OK`, array of matching books returned | **PASS** |
| **TS-007** | Journey 7 (Details & ETA) | Fetch book details by ID | `200 OK`, tentative delivery date = `today + deliveryDays` | **PASS** |
| **TS-008** | Journey 7 (Related) | Fetch related books by book ID | `200 OK`, books from same category excluding selected ID | **PASS** |
| **TS-009** | Journey 8 (Basket) | Add product to basket & view cart | `200 OK`, subtotal, 8% tax, and estimated total calculated | **PASS** |
| **TS-010** | Journey 8 (Basket) | Update cart item quantity & remove item | `200 OK`, cart totals recalculated dynamically | **PASS** |
| **TS-011** | Journey 9 (Address) | Add delivery address & retrieve user addresses | `201 Created`, address saved and marked default | **PASS** |
| **TS-012** | Journey 10 (Payments) | Retrieve supported payment methods | `200 OK`, Credit Card, Debit Card, NetBanking, UPI present | **PASS** |
| **TS-013** | Journey 10 (Rewards) | Calculate gift points redemption (100 pts = $1.00) | `200 OK`, discount calculated and remaining points updated | **PASS** |
| **TS-014** | Journey 10 (Rewards) | Redeem more points than available balance | `400 Bad Request`, `BusinessException` thrown | **PASS** |
| **TS-015** | Journey 11 & 12 (Checkout)| Checkout basket with address and payment method | `201 Created`, order created, basket cleared, points credited | **PASS** |
| **TS-016** | Journey 3 (Buy In Again) | Click Buy In Again on completed order | `200 OK`, previous order items re-added to user basket | **PASS** |
| **TS-017** | Journey 12 (48h Cancel) | Cancel order placed within 48 hours | `200 OK`, order status changed to `CANCELLED`, stock restored | **PASS** |
| **TS-018** | Journey 12 (48h Cancel) | Cancel order placed > 48 hours ago | `400 Bad Request`, cancellation denied per policy | **PASS** |
| **TS-019** | Journey 4 (Recommend) | Fetch recommendations based on order history | `200 OK`, books in user's favorite genres returned | **PASS** |

---

## 2. API Test Cases (cURL Examples & Payloads)

### API-001: Customer Login
```bash
curl -X POST http://127.0.0.1:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email": "alice@example.com", "password": "SecureP@ssw0rd!"}'
```

### API-002: Add Book to Basket
```bash
curl -X POST http://127.0.0.1:8080/api/cart/1/items \
  -H "Content-Type: application/json" \
  -d '{"bookId": 1, "quantity": 1}'
```

### API-003: Redeem Gift Points
```bash
curl -X POST http://127.0.0.1:8080/api/gift-points/redeem \
  -H "Content-Type: application/json" \
  -d '{"userId": 1, "pointsToRedeem": 200, "orderAmount": 48.59}'
```

### API-004: Checkout Order
```bash
curl -X POST http://127.0.0.1:8080/api/orders/checkout \
  -H "Content-Type: application/json" \
  -d '{"userId": 1, "deliveryAddressId": 1, "paymentMethod": "CREDIT_CARD", "pointsToRedeem": 100}'
```

### API-005: Buy In Again
```bash
curl -X POST http://127.0.0.1:8080/api/orders/1/buy-again
```

### API-006: Cancel Order within 48 Hours
```bash
curl -X POST http://127.0.0.1:8080/api/orders/1/cancel \
  -H "Content-Type: application/json" \
  -d '{"reason": "Customer changed delivery preference"}'
```
