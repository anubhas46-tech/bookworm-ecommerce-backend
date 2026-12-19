# Capstone Demo Video Script (target: 8-10 minutes)

Record with Teams/Zoom "record" or Windows Game Bar (Win+G). Speak while you do each step. Keep the app running (`run.bat`) before you start recording.

## Before recording checklist
- [ ] `run.bat` running, "Started EcommerceApplication" visible in log
- [ ] Browser tabs open: http://127.0.0.1:8080/ , http://127.0.0.1:8080/swagger-ui.html
- [ ] IBM Bob open in this project, close unrelated windows/notifications
- [ ] GitHub repo link ready to show at the end

## 1. Intro (0:00 - 0:45)
Say: "This is my E-Commerce Bookstore capstone, 'Book Worm'. I built the backend with Spring Boot 3 and Java 21 using IBM Bob as my agentic coding assistant. I will show how Bob helped me, the API design, and a live demo of all customer journeys."
Show: project folder structure in the editor.

## 2. How I used IBM Bob (0:45 - 3:00)  <- the part the reviewer said is missing
Show Bob in the editor and demonstrate:
1. **Planning (Plan mode):** open `ecommerce-capstone-plan.md`. Say: "I gave Bob the capstone requirements and it produced this step-by-step plan with checkboxes."
2. **Coding (Agent mode):** show the controllers/services/entities Bob generated. Say which prompt produced them.
3. **Live prompt:** type one small request in Bob, e.g. "Add a GET endpoint that returns the total number of books" (or "explain OrderService.cancelOrder"), let it run, show the result. A live interaction is what proves tool usage.
4. **Security rules:** show Bob's rules being applied: binds to 127.0.0.1, BCrypt passwords, stateless auth, no hardcoded secrets, non-root Docker.
5. **Tests/docs:** show `docs/test-scenarios-and-api-testcases.md` and `docs/data-model-design.md` generated with Bob.

## 3. API design (3:00 - 4:30)
Open `openapi/ecommerce-api.yaml` and Swagger UI. Say:
- RESTful, resource-based URLs under `/api`
- Controllers: Auth, Catalogue (books/categories/brands), Cart, Orders, Payments & Gift Points, Addresses, Recommendations
- Layers: Controller -> Service -> Repository -> Entity, DTOs, centralized exception handler
- OpenAPI 3.0 documentation via springdoc

## 4. Live functionality demo in Swagger UI (4:30 - 8:00)
Do these in order, in Swagger UI ("Try it out" -> "Execute"):
1. `POST /api/auth/register` then `POST /api/auth/login` (Journey: account)
2. `GET /api/categories`, `GET /api/brands`, `GET /api/books` with filter (Journey: catalogue)
3. `GET /api/books/{id}` and `/related` (Journey: book details / related)
4. `POST /api/cart/{userId}/items`, `PUT` quantity, `GET` cart, `DELETE` item (Journey: cart)
5. `GET /api/gift-points/user/{userId}`, `POST /api/gift-points/redeem` (Journey: rewards)
6. `GET /api/payments/methods`, then `POST /api/orders/checkout` (Journey: payment)
7. `GET /api/orders/history/user/{userId}`, `POST /api/orders/{id}/buy-again`, `POST /api/orders/{id}/cancel` (Journey: order management)
8. `GET /api/recommendations/user/{userId}`
Then open http://127.0.0.1:8080/ and show the Book Worm web page.

Tip: use the sample requests in `docs/test-scenarios-and-api-testcases.md` so you don't have to think of data while recording.

## 5. Quality and best practices (8:00 - 9:00)
- Run tests in terminal: `mvnw.cmd test` and show them passing
- Mention: validation, error handling without stack traces, H2 for dev / PostgreSQL profile, Dockerfile, docker-compose, k8s manifests

## 6. Close (9:00 - 9:30)
Show the GitHub repository in the browser and say the link out loud. Say: "Thank you." Also paste the link in the submission form/description.

## Submission checklist (the reviewer's gaps)
- [ ] Video explains Bob usage with a live Bob interaction
- [ ] Video shows API design (OpenAPI/Swagger) and working endpoints
- [ ] GitHub repo link included in the submission (public or access given to reviewer)
- [ ] README has run instructions (already has Swagger section)
