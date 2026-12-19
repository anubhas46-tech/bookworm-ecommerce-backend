# Data Model Design (E-Commerce Bookstore)

## 1. Overview
This document specifies the relational data model for the E-Commerce Bookstore platform, designed from the customer journey wireframes (Slides 3, 5–10).

---

## 2. Entity Relationship (ER) Diagram

```
+------------------+         1:N         +----------------------+
|      USERS       |-------------------->|      ADDRESSES       |
+------------------+                     +----------------------+
| id (PK)          |                     | id (PK)              |
| full_name        |                     | user_id (FK)         |
| email            |                     | recipient_name       |
| password_hash    |                     | street_address       |
| role             |                     | city, state, country |
| created_at       |                     | postal_code, phone   |
+------------------+                     | is_default           |
      |        |                         +----------------------+
  1:1 |        | 1:1
      |        +------------------------->+----------------------+
      v                                   |  GIFT_POINT_ACCOUNTS |
+------------------+                      +----------------------+
|      CARTS       |                      | id (PK)              |
+------------------+                      | user_id (FK)         |
| id (PK)          |                      | available_points     |
| user_id (FK)     |                      | total_earned         |
| updated_at       |                      | updated_at           |
+------------------+                      +----------------------+
      |
  1:N |
      v
+------------------+         N:1         +----------------------+
|    CART_ITEMS    |-------------------->|        BOOKS         |
+------------------+                     +----------------------+
| id (PK)          |                     | id (PK)              |
| cart_id (FK)     |                     | title, author, isbn  |
| book_id (FK)     |                     | price, description   |
| quantity         |                     | stock_quantity       |
| unit_price       |                     | cover_image_url      |
+------------------+                     | rating               |
                                         | delivery_days_est    |
                                         | category_id (FK)     |
                                         | brand_id (FK)        |
                                         +----------------------+
                                             |              |
                                         N:1 |          N:1 |
                                             v              v
                                      +------------+  +-----------+
                                      | CATEGORIES |  |  BRANDS   |
                                      +------------+  +-----------+
                                      | id (PK)    |  | id (PK)   |
                                      | name, desc |  | name, ctry|
                                      +------------+  +-----------+

      +-----------------------------------------+
      |                                         |
      | 1:N                                     |
      v                                         |
+----------------------+                        |
|        ORDERS        |                        |
+----------------------+                        |
| id (PK)              |                        |
| order_number         |                        |
| user_id (FK)         |                        |
| delivery_address (FK)|                        |
| order_date           |                        |
| status               |                        |
| subtotal             |                        |
| points_discount      |                        |
| tax_amount           |                        |
| total_amount         |                        |
| payment_method       |                        |
| tentative_delivery   |                        |
| cancelled_at         |                        |
+----------------------+                        |
      |          |                              |
  1:N |      1:1 |                              |
      v          v                              |
+----------------------+   N:1                  |
|     ORDER_ITEMS      |------------------------+
+----------------------+
| id (PK)              |
| order_id (FK)        |
| book_id (FK)         |
| quantity, unit_price |
| total_price          |
+----------------------+
      ^
      |
+--------------------------+
|   PAYMENT_TRANSACTIONS   |
+--------------------------+
| id (PK)                  |
| order_id (FK)            |
| payment_method           |
| amount, transaction_ref  |
| status, created_at       |
+--------------------------+
```

---

## 3. Entities & Attributes Description

### 3.1 `USERS`
- Stores registered customer accounts.
- `id`: BIGSERIAL Primary Key
- `email`: Unique index for authentication
- `password_hash`: BCrypt encrypted hash

### 3.2 `CATEGORIES` & `BRANDS`
- Categorization and publisher metadata for catalog browsing.
- Pre-seeded with tech genres (AI, Cloud, System Design) and top publishers (O'Reilly, Manning, Packt, etc.).

### 3.3 `BOOKS` (Products)
- Core product catalog with title, author, price, and stock quantity.
- `delivery_days_estimate`: integer offset (e.g. 2–4 days) used for dynamic **Tentative Delivery Date** tagging.

### 3.4 `CARTS` & `CART_ITEMS`
- Ephemeral user basket storing active selections, item counts, and cached unit prices.

### 3.5 `ORDERS` & `ORDER_ITEMS`
- Immutable record of confirmed purchases.
- `order_date`: Timestamp checked for the **48-Hour Order Cancellation Policy** (`Duration.between(order_date, now()) <= 48h`).
- `points_discount`: Financial discount applied through gift point redemption.

### 3.6 `GIFT_POINT_ACCOUNTS`
- Stores rewards balances. Default welcome bonus: **500 points** ($5.00 cash equivalent at 100 points/$1).
- Every completed purchase awards **10 points per dollar spent**.

### 3.7 `PAYMENT_TRANSACTIONS`
- Logs payment references for Credit Card, Debit Card, NetBanking, and UPI transactions.
