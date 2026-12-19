# API Reference

Base URL: `http://127.0.0.1:8080/api`  
Interactive docs: http://127.0.0.1:8080/swagger-ui.html  |  Contract: [`openapi/ecommerce-api.yaml`](../openapi/ecommerce-api.yaml)

All request and response bodies are JSON. The examples below were run against the application with the seeded customer `alice@example.com` (userId `1`, address id `1`).

## Endpoints by customer journey

| Group | Method and path | Purpose | Journey |
| :--- | :--- | :--- | :---: |
| Authentication | `POST /auth/register` | Create an account (500 welcome gift points) | 1, 2 |
| Authentication | `POST /auth/login` | Log in; returns userId, token, gift-point balance | 1, 2 |
| Catalogue | `GET /categories` | List categories | 5 |
| Catalogue | `GET /brands` | List publishers | 6 |
| Catalogue | `GET /books` | Search; optional `categoryId`, `brandId`, `minPrice`, `maxPrice`, `keyword` | 3, 5 |
| Catalogue | `GET /books/{id}` | Book details with tentative delivery date | 7 |
| Catalogue | `GET /books/{id}/related` | Related books | 7 |
| Cart | `GET /cart/{userId}` | View basket and totals | 8 |
| Cart | `POST /cart/{userId}/items` | Add a book | 8 |
| Cart | `PUT /cart/{userId}/items/{itemId}` | Change quantity (`itemId` is the cart item id, not the book id) | 8 |
| Cart | `DELETE /cart/{userId}/items/{itemId}` | Remove an item | 8 |
| Address | `GET /users/{userId}/addresses` | List delivery addresses | 9 |
| Address | `POST /users/{userId}/addresses` | Add an address | 9 |
| Payment | `GET /payments/methods` | Available payment methods | 10 |
| Gift points | `GET /gift-points/user/{userId}` | Balance | 10 |
| Gift points | `POST /gift-points/redeem` | Calculate a redemption discount | 10 |
| Orders | `POST /orders/checkout` | Place the order | 11, 12 |
| Orders | `GET /orders/history/user/{userId}` | Order history | 2, 3 |
| Orders | `GET /orders/{orderId}` | Order details | 12 |
| Orders | `POST /orders/{orderId}/buy-again` | Refill the basket from a past order | 2, 3 |
| Orders | `POST /orders/{orderId}/cancel` | Cancel within 48 hours | 12 |
| Recommendations | `GET /recommendations/user/{userId}` | Books based on order history | 4 |

## Request examples

**Log in** `POST /auth/login`
```json
{"email": "alice@example.com", "password": "SecureP@ssw0rd!"}
```
Response `200`: `{"userId":1,"fullName":"Alice Johnson","email":"alice@example.com","token":"TOKEN-...","giftPointsBalance":500}`

**Add to cart** `POST /cart/1/items`
```json
{"bookId": 1, "quantity": 1}
```
Response `200`: the basket with `items`, `totalItems`, `subtotal`, `tax` (8%) and `estimatedTotal`.

**Add an address** `POST /users/1/addresses`
```json
{"recipientName": "Demo User", "streetAddress": "12 MG Road", "city": "Pune", "state": "MH",
 "postalCode": "411001", "country": "India", "phone": "9999999999", "isDefault": true}
```

**Redeem gift points** `POST /gift-points/redeem`
```json
{"userId": 1, "pointsToRedeem": 200, "orderAmount": 48.59}
```
Response `200`: `{"pointsRedeemed":200,"discountAmount":2.00,"remainingPoints":300,"newOrderAmount":46.59}` (100 points = $1.00)

**Check out** `POST /orders/checkout`
```json
{"userId": 1, "deliveryAddressId": 1, "paymentMethod": "CREDIT_CARD", "pointsToRedeem": 100}
```
Response `201`: `orderId`, `orderNumber`, `confirmationMessage`, `totalCharged`, `tentativeDeliveryDate`, `cancellationWindowExpiry`.

**Cancel an order** `POST /orders/{orderId}/cancel` (body optional)
```json
{"reason": "Changed my mind"}
```
Response `200`: `{"orderId":..., "status":"CANCELLED", "message":"...within the 48-hour policy window. Refund initiated.", "cancelledAt":"..."}`

## Business rules
- Tax is 8% of the subtotal.
- 100 gift points equal $1.00. A new account receives 500 points.
- An order can be cancelled only within 48 hours of purchase and only while it is not `SHIPPED` or `DELIVERED`.
- Cancelling restores book stock and returns the gift points redeemed on that order.
- "Refund initiated" is a status message. The application does not call a payment provider.

## Errors
Every error is JSON with `timestamp`, `status`, `error`, `message` and `path`. No stack traces are returned.

| Case | Status | Example `message` |
| :--- | :---: | :--- |
| Invalid input | 400 | `Must be a valid email format; Password must be at least 8 characters` |
| Business rule broken | 400 | `Requested points (99999) exceed available balance (500)` |
| Cancellation after 48 hours | 400 | `Order cannot be cancelled. Cancellation is only allowed within 48 hours of purchase for unshipped orders.` |
| Wrong credentials | 401 | `Invalid email or password` |
| Unknown id | 404 | `Order not found with id: ...` |

## Security notes
- Passwords are stored as BCrypt hashes; sessions are stateless.
- The server binds to `127.0.0.1` only.
- The `/api/**` routes are open so the API can be tried from Swagger without a token. Token validation is not enforced and would be added before any real deployment.
