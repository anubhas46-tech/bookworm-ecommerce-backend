# Book Worm Capstone - Full Narration (read aloud or paste into Clipchamp Text-to-speech)

Total length: about 9 minutes. Each scene = "ON SCREEN" (what to show) + "SAY" (narration).
Before recording: run `.\run.bat`, wait for "Started EcommerceApplication", open these tabs:
Book Worm http://127.0.0.1:8080/ , Swagger http://127.0.0.1:8080/swagger-ui.html , and IBM Bob open on this project.

---
## Scene 1 - Introduction (0:00 - 0:40)
ON SCREEN: Book Worm home page, then the project folder in the editor.
SAY:
"Hello, this is my Cloud Full Stack capstone project: Book Worm, an e-commerce bookstore. The backend is a Spring Boot 3 REST API on Java 21. The website is a front end that calls that API. I built the project with IBM Bob, an agentic AI coding assistant. In this video I will show how I used Bob, the API design, and a full customer journey from login to order cancellation."

## Scene 2 - How I used IBM Bob (0:40 - 3:00)
ON SCREEN: IBM Bob panel. Open `ecommerce-capstone-plan.md`.
SAY:
"I started in Bob's Plan mode. I gave it the capstone requirements, which describe twelve customer journeys. Bob produced this plan, a checklist covering the database design, the entities, services, controllers, security and tests."

ON SCREEN: Switch to Agent mode. Show controller, service and entity folders.
SAY:
"Then I used Agent mode. Bob created the entities, repositories, services, controllers, the security configuration, the Docker and Kubernetes files, and the tests. It followed the project's security rules automatically."

ON SCREEN: TYPE A LIVE PROMPT in Bob, for example: "Explain what OrderService does when an order is cancelled." Let Bob answer.
SAY:
"Let me show Bob live. I ask it to explain the order cancellation logic. Bob reads the code and explains that an order can only be cancelled within forty-eight hours, and that the refund happens automatically. This is how I used Bob for understanding, fixing and extending the code."

ON SCREEN: Open `SecurityConfig.java`.
SAY:
"The security rules Bob followed are visible here: passwords are hashed with BCrypt, sessions are stateless, CORS is restricted to specific origins, and the server binds only to localhost, never to all network interfaces."

## Scene 3 - Book Worm website walkthrough (3:00 - 6:30)
Tip: press F12 and open the Network tab so the viewer sees the /api calls.

ON SCREEN: Click Login / Register, register a new user, log in.
SAY:
"Journey one and two: registration and login. When I log in, the website calls POST /api/auth/login, and the API returns the user's details and gift-point balance."

ON SCREEN: Catalogue. Click a genre, use the search box.
SAY:
"Journey three, five and six: the catalogue. I can filter by genre and search. Each action calls GET /api/books with filters."

ON SCREEN: Click a book to open the detail popup.
SAY:
"Journey seven: the book details. It shows the price, the tentative delivery date and related books. That comes from GET /api/books/{id} and GET /api/books/{id}/related."

ON SCREEN: Add to basket, open cart, change quantity, delete one item.
SAY:
"Journey eight: the basket. Adding an item is a POST to /api/cart/{userId}/items. Changing the quantity is a PUT, and removing is a DELETE. The totals are calculated by the server."

ON SCREEN: Proceed to payment, add an address, choose a payment method, apply gift points.
SAY:
"Journey nine and ten: delivery address and payment. I add an address, choose a payment method such as card, UPI or net banking, and redeem gift points for a discount. The API converts points to a cash discount."

ON SCREEN: Place order, show the confirmation page.
SAY:
"Journey eleven: I place the order. The website calls POST /api/orders/checkout, and the confirmation page shows the order details."

ON SCREEN: My Orders. Click Buy Again, then Cancel on a recent order.
SAY:
"Journey two, three and twelve: order history. Buy Again fills the basket from an earlier order. Cancel works only inside the forty-eight hour window, and the refund is automatic."

## Scene 4 - API design in Swagger (6:30 - 8:15)
ON SCREEN: Swagger UI at /swagger-ui.html. Expand the groups.
SAY:
"Everything the website did goes through this REST API. Here is the same API documented with OpenAPI 3 and Swagger UI. It has seven groups: Authentication, Catalogue, Cart, Address, Payment and Gift Points, Orders, and Recommendations. Each endpoint is tagged with the customer journey it supports."

ON SCREEN: Expand GET /api/books, click Try it out, Execute. Show the JSON response and status 200.
SAY:
"Let me call an endpoint directly. GET /api/books returns the catalogue as JSON with status 200. Resource-based URLs, correct HTTP verbs and meaningful status codes make the API easy to consume."

ON SCREEN: Expand POST /api/orders/{orderId}/cancel, Execute with an old or invalid order.
SAY:
"When a business rule is broken, for example cancelling an order after forty-eight hours, the API returns a clean JSON error without a stack trace."

ON SCREEN: Briefly show `openapi/ecommerce-api.yaml`.
SAY:
"The API contract is also available as an OpenAPI YAML file."

## Scene 5 - Quality and best practices (8:15 - 9:00)
ON SCREEN: Terminal. Run `.\mvnw.cmd test`. Show BUILD SUCCESS. Then show Dockerfile and k8s folder.
SAY:
"The project has automated unit and integration tests, and they pass. The code is layered into controller, service, repository and entity, with DTOs and centralized exception handling. It runs on H2 for development and PostgreSQL through a profile, and it includes a Dockerfile, docker-compose and Kubernetes manifests."

## Scene 6 - Closing (9:00 - 9:20)
ON SCREEN: The GitHub repository page.
SAY:
"The full source code is on GitHub at <READ YOUR REPOSITORY LINK HERE>. Thank you for watching."

---
## Clipchamp workflow
1. Open Clipchamp -> Create a new video -> Record & create -> Screen and camera (or Screen). Allow microphone.
2. Record each scene as its own clip (easier to redo). Speak the SAY text in your own words.
3. If you prefer an AI voice: Text to speech in the left menu -> paste the SAY text -> choose a voice -> Save to timeline.
4. Add a title card at the start (project name and your name) and the GitHub link as text at the end.
5. Export at 1080p. Upload it, and paste the GitHub link in the submission description as well.
