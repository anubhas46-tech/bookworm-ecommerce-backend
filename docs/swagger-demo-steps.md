# Swagger API Demo - Step by Step (tested against the running app)

Open http://127.0.0.1:8080/swagger-ui.html. For every step: click the endpoint -> **Try it out** -> paste the body -> **Execute** -> point at the **Response body** and the **status code**.

Use a new email each time you record (emails must be unique). Replace `{userId}`, `{addressId}`, `{orderId}` with the numbers returned by earlier steps.

| # | Endpoint | Body to paste | What to say / what to point at |
|---|----------|---------------|--------------------------------|
| 1 | `POST /api/auth/register` | `{"fullName":"Demo User","email":"demo1@bookworm.com","password":"SecureP@ss123"}` | Returns `userId`, a `token` and `giftPointsBalance: 500`. "New customers get 500 welcome points." **Note the userId.** |
| 2 | `POST /api/auth/login` | `{"email":"demo1@bookworm.com","password":"SecureP@ss123"}` | Same user, token returned. Then run it with a wrong password to show the error. |
| 3 | `GET /api/categories` and `GET /api/brands` | none | Lists used by the website filters. |
| 4 | `GET /api/books` | none (optional: category / brand / search fields) | Catalogue as JSON: title, author, price, rating. |
| 5 | `GET /api/books/{id}` with `1`, then `GET /api/books/{id}/related` with `1` | none | Book details with `tentativeDeliveryDate`, plus related books from the same category. |
| 6 | `POST /api/cart/{userId}/items` | `{"bookId":1,"quantity":2}` | Response has `subtotal`, `tax` (8%) and `estimatedTotal`, all calculated by the server. |
| 7 | `PUT /api/cart/{userId}/items/{itemId}` (itemId from step 6) | `{"quantity":3}` | Totals recalculate (tested). itemId is the `id` inside `items` from step 6, NOT the bookId; a wrong id gives 404. |
| 8 | `GET /api/cart/{userId}` | none | Show the current basket. |
| 9 | `POST /api/users/{userId}/addresses` | `{"recipientName":"Demo User","streetAddress":"12 MG Road","city":"Pune","state":"MH","postalCode":"411001","country":"India","phone":"9999999999","isDefault":true}` | Returns the address `id`. **Note it.** |
| 10 | `GET /api/payments/methods` | none | Credit Card, Debit Card, NetBanking, UPI. |
| 11 | `GET /api/gift-points/user/{userId}` | none | Balance and its cash equivalent. |
| 12 | `POST /api/gift-points/redeem` | `{"userId":{userId},"pointsToRedeem":200,"orderAmount":48.59}` | 200 points = $2.00 off. Try `pointsToRedeem` 99999 to show the 400 error. |
| 13 | `POST /api/orders/checkout` | `{"userId":{userId},"deliveryAddressId":{addressId},"paymentMethod":"CREDIT_CARD","pointsToRedeem":100}` | Returns `orderId`, `orderNumber`, `totalCharged`, `cancellationWindowExpiry`. **Note orderId.** |
| 14 | `GET /api/orders/history/user/{userId}` | none | Order history. |
| 15 | `POST /api/orders/{orderId}/buy-again` | none | Previous order's items go back into the basket. |
| 16 | `POST /api/orders/{orderId}/cancel` | `{"reason":"Changed my mind"}` | Status `CANCELLED`, "within the 48-hour policy window. Refund initiated." |
| 17 | `GET /api/recommendations/user/{userId}` | none | Books from the user's favourite genres. |

## Tip: show it the way a developer would
1. In Swagger, scroll to the bottom to show the **Schemas** section: request and response models, with required fields.
2. Point at the **Curl** box under each response: "Swagger even generates the curl command for any client."
3. Show one error: wrong password or too many points. "The API returns a clean 4xx JSON error, never a stack trace."

## Show that the website uses the same API
Open Book Worm at http://127.0.0.1:8080/, press F12, open the **Network** tab, and add a book to the basket. The `cart/.../items` request appears in the list, the same one you called in Swagger.

## Notes
- Currency in the demo data is shown as `$` in the test docs but prices look like rupee amounts (399.00). If asked, say "prices are plain decimals".
- Data is in an H2 in-memory database, so everything resets when you restart the app.
