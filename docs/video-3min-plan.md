# Book Worm Capstone - 3-Minute Video Package

Matches the assignment: explain the steps taken to build the eCommerce bookstore backend with IBM Bob. Reviewer focus: Bob usage, API design, working app, best practices, (optional) deployability.

Total: about 3:00. Narration is about 430 words, read at a normal pace by a text-to-speech voice.

## Before recording
1. `.\run.bat` -> wait for `Started EcommerceApplication`. Keep the window open.
2. Browser tab 1: http://127.0.0.1:8080/swagger-ui.html  Tab 2: http://127.0.0.1:8080/  (zoom 120%)
3. IBM Bob open on this project. Editor tabs open: `ecommerce-capstone-plan.md`, `SecurityConfig.java`.
4. Demo account for everything: **alice@example.com / SecureP@ssw0rd!** (userId 1, addresses 1 and 2, order 1 is cancellable). It is recreated on every app restart. Order 1 can be cancelled only once per app run, so do not click Cancel while practising; restart the app before the real take.
5. Record in Clipchamp: Record & create -> Screen, microphone OFF. One clip per scene.

---
## Scene 1 - Intro (0:00 - 0:20)  ~45 words
SHOW: Book Worm home page, then the project folder tree in the editor.
SAY (paste into text to speech):
Hello. This is Book Worm, an eCommerce bookstore backend. I built it as a Spring Boot REST A P I with Java twenty one, using I B M Bob as my agentic coding assistant. Let me show how I built it.
CAPTION: Book Worm - E-Commerce Bookstore | Spring Boot 3, Java 21 | Built with IBM Bob

## Scene 2 - Using IBM Bob (0:20 - 1:10)  ~125 words
SHOW:
1. (0:20) Open `ecommerce-capstone-plan.md` in the editor and scroll the checklist.
2. (0:35) Show Bob in Agent mode with the generated controller, service and entity folders.
3. (0:45) LIVE PROMPT in Bob, e.g. "Explain how an order is cancelled in OrderService". Let the answer appear on screen.
SAY:
I started in Bob's Plan mode. I gave it the capstone requirements, twelve customer journeys, and Bob produced this step by step plan. Then I switched to Agent mode. Bob generated the entities, repositories, services, controllers, security configuration, tests, and the Docker and Kubernetes files. It also followed the security rules in my project. Here I ask Bob to explain the order cancellation. It reads the code and tells me an order can be cancelled only within forty eight hours, with an automatic refund.
CAPTIONS: Step 1: Plan mode | Step 2: Agent mode generates the code | Live prompt: Bob explains 48-hour cancel rule

## Scene 3 - API design in Swagger (1:10 - 1:55)  ~110 words
SHOW (Swagger UI, "Try it out" -> Execute; point at the response):
1. (1:10) Scroll the 7 groups: Authentication, Catalogue, Cart, Address, Payment and Gift Points, Orders, Recommendations.
2. (1:20) `POST /api/auth/login` body: `{"email":"alice@example.com","password":"SecureP@ssw0rd!"}` -> 200, userId 1, token.
3. (1:30) `GET /api/books` -> 200 JSON list.
4. (1:38) `POST /api/cart/1/items` body: `{"bookId":1,"quantity":1}` -> subtotal, 8 percent tax, total.
5. (1:46) `POST /api/orders/checkout` body: `{"userId":1,"deliveryAddressId":1,"paymentMethod":"CREDIT_CARD","pointsToRedeem":100}` -> order number and cancellation deadline.
SAY:
The A P I is documented with Open A P I and Swagger. It has seven groups, and every endpoint is tagged with the customer journey it supports. Let me call it. Login returns a token and the gift points. The books endpoint returns the catalogue as J S O N. Adding a book to the cart returns the subtotal, the eight percent tax, and the total. Checkout creates the order and returns the cancellation deadline.
CAPTIONS: 7 API groups | OpenAPI 3 + Swagger UI | POST login -> 200 OK | POST cart -> subtotal + 8% tax | POST checkout -> order number

## Scene 4 - The working website (1:55 - 2:30)  ~65 words
SHOW (Book Worm site, sign in as alice@example.com / SecureP@ssw0rd!):
1. (1:55) Sign in.  2. (2:02) Click a book, show details and delivery date.  3. (2:08) Add to basket, open the cart.  4. (2:14) Payment: pick the saved address, a payment method, apply points, place order.  5. (2:24) My Orders: show Buy Again.
Optional: press F12 -> Network to show the same /api calls.
SAY:
The Book Worm website uses the same A P I. I sign in, open a book, add it to my basket, choose an address and payment method, apply gift points, and place the order. In My Orders I can buy again, or cancel within forty eight hours.
CAPTIONS: Same API, real website | Basket -> Payment -> Order | Buy Again and 48-hour Cancel

## Scene 5 - Best practices and close (2:30 - 3:00)  ~85 words
SHOW:
1. (2:30) `SecurityConfig.java`.  2. (2:37) Terminal: `.\mvnw.cmd test` -> BUILD SUCCESS (record it earlier and cut to the result if it is slow).  3. (2:48) Show `Dockerfile` and the `k8s` folder.  4. (2:55) End card with your name.
SAY:
For best practices, the code is layered into controller, service, repository, and entity, with validation and central error handling. Passwords are hashed with BCrypt, sessions are stateless, and the server only listens on localhost. Automated tests pass. The project also has a Dockerfile and Kubernetes files, so it is ready to deploy. The source code link is in my submission. Thank you.
CAPTIONS: BCrypt | Stateless | Localhost only | Tests: BUILD SUCCESS | Docker + Kubernetes | Source code: link in submission

---
## Clipchamp steps (no microphone)
1. Record 5 screen clips (one per scene), mic off. Trim each to its time slot.
2. Left menu -> **Text to speech** -> English voice -> paste one scene's SAY text -> Save to media -> drag under that clip.
3. If the voice is longer than the clip, speed the voice up slightly (about 1.1x) or cut a sentence; if shorter, trim the clip.
4. Add captions: Text tab -> subtitle style, 3-5 seconds each. Or select the voice audio -> Captions -> Auto captions -> Transcribe.
5. Export 1080p, then watch it once: check it is about 3 minutes, the voice matches the screen, and nothing sensitive is visible.

## Reviewer checklist (what this video must show)
- [ ] Bob usage on screen: plan, Agent mode output, one live prompt  (Scene 2)
- [ ] API design: Swagger groups, working calls with 200 responses  (Scene 3)
- [ ] Working application: the website end to end  (Scene 4)
- [ ] Best practices: layers, BCrypt, tests, validation  (Scene 5)
- [ ] Deployability (optional): Dockerfile and Kubernetes  (Scene 5)
- [ ] GitHub link in the text field under Attach file (required by the task)
