# Text-to-Speech Script for Clipchamp (paste one block per scene)

Written to be read by an AI voice: no URLs, no slashes, no code symbols.
Replace GITHUB LINK in scene 7 with something speakable, e.g. "github dot com slash your name slash book worm", or leave the link as on-screen text only.

## Scene 1 - Introduction
Hello, and welcome. This is my Cloud Full Stack capstone project, called Book Worm. It is an online bookstore. The backend is a Spring Boot REST A P I, built with Java twenty one. The website is a front end that talks to that A P I. I built the project with I B M Bob, an agentic A I coding assistant. In this video I will show how I used Bob, the website, and the A P I design.

## Scene 2 - Planning with IBM Bob
I started in Bob's Plan mode. I gave Bob the capstone requirements, which describe twelve customer journeys. Bob produced a step by step plan. It covers the database design, entities, services, controllers, security, and tests.

## Scene 3 - Building with IBM Bob
Then I switched to Agent mode. Bob created the entities, repositories, services, and controllers. It also created the security configuration, the Docker and Kubernetes files, and the test cases. Bob followed the project's security rules. Passwords are hashed with BCrypt, sessions are stateless, and the server only listens on localhost.

## Scene 4 - Bob live demo
Now let me show Bob live. I ask Bob to explain how an order is cancelled. Bob reads the code and explains the rule: an order can be cancelled only within forty eight hours of purchase, and the refund is started automatically.

## Scene 5 - Book Worm website
This is the Book Worm website. First I register a new customer and log in. New customers receive five hundred welcome gift points.

In the catalogue I can filter books by genre and search by title. When I open a book, I see the price, the expected delivery date, and related books.

I add books to my basket. I can change the quantity or remove an item, and the totals, including tax, are calculated by the server.

At payment, I add a delivery address, choose a payment method, and use gift points for a discount. Then I place the order, and the confirmation page appears.

In My Orders, I can use Buy Again to refill my basket from an earlier order. I can also cancel a recent order, as long as it is inside the forty eight hour window.

## Scene 6 - The A P I behind the website
Everything the website just did goes through this REST A P I, documented with Swagger and Open A P I three. The A P I has seven groups: Authentication, Catalogue, Cart, Address, Payment and Gift Points, Orders, and Recommendations. Every endpoint is tagged with the customer journey it supports.

Let me call it directly. First I register a user. The response returns a user I D, a token, and the five hundred welcome points.

Next I get the list of books. The A P I returns the catalogue as J S O N with status two hundred.

I add a book to the cart. The response shows the subtotal, the eight percent tax, and the estimated total.

Now I save a delivery address, redeem two hundred gift points, which gives a two dollar discount, and check out. The response contains the order number, the total charged, and the cancellation deadline.

Finally I cancel the order. The status changes to cancelled, and a refund is started. If I try to break a rule, for example redeeming more points than I own, the A P I returns a clear error message in J S O N, without any stack trace.

## Scene 7 - Quality and closing
The project has automated unit and integration tests, and they pass. The code is organised into controller, service, repository, and entity layers, with data transfer objects and central error handling. It runs on an in memory H two database for development, and supports Postgres through a profile. It also includes a Dockerfile, Docker Compose, and Kubernetes files.

The full source code is on GitHub. The link is shown on screen. Thank you for watching.

---
## On-screen captions (add as Text in Clipchamp)

Captions are short on purpose: 3 to 6 words per line, one line at a time, so they are readable. In Clipchamp: Text tab -> choose "Lower third" or "Subtitle" style -> type the line -> drag it on the timeline over the matching part of the clip (about 3-5 seconds each). Suggested style: white text, dark semi-transparent background, bottom of the screen. Do not cover the Swagger response.

### Scene 1 - Introduction
- Title card: Book Worm - E-Commerce Bookstore
- Subtitle: Cloud Full Stack Capstone
- Built with IBM Bob
- Spring Boot 3 | Java 21 | REST API
- Your name and date

### Scene 2 - Planning with IBM Bob
- Step 1: Plan mode
- Requirements: 12 customer journeys
- Bob generated a step-by-step plan

### Scene 3 - Building with IBM Bob
- Step 2: Agent mode
- Bob generated entities, services, controllers
- Also: security, Docker, Kubernetes, tests
- Security: BCrypt, stateless, localhost only

### Scene 4 - Bob live demo
- Live prompt to IBM Bob
- Bob explains the 48-hour cancel rule
- Refund starts automatically

### Scene 5 - Book Worm website
- Journey 1-2: Register and Login
- 500 welcome gift points
- Journey 3, 5, 6: Catalogue, filter, search
- Journey 7: Book details and delivery date
- Journey 8: Basket with server-side totals
- Journey 9-10: Address, payment, gift points
- Journey 11: Place order
- Journey 3, 12: Buy Again and 48-hour Cancel

### Scene 6 - The API behind the website
- Same backend, shown in Swagger UI
- 7 API groups, OpenAPI 3
- POST register -> userId + token
- GET books -> 200 OK, JSON
- POST cart items -> subtotal, 8% tax, total
- POST redeem -> 200 points = $2 off
- POST checkout -> order number, cancel deadline
- POST cancel -> status CANCELLED, refund started
- Error case: clear JSON message, no stack trace

### Scene 7 - Quality and closing
- Automated tests: BUILD SUCCESS
- Layers: Controller | Service | Repository | Entity
- H2 dev DB, PostgreSQL profile
- Docker | docker-compose | Kubernetes
- GitHub: (type your repository link here)
- Thank you

### Caption timing guide
- Show each caption for 3-5 seconds; leave 1 second between captions.
- Start each caption when the narrator begins that sentence.
- Keep the same font and position for every caption.
- Turn on Clipchamp's automatic captions as an alternative: select the voice-over audio -> Captions -> Auto captions -> Transcribe. Then pick a style. This builds subtitles that match the voice-over exactly, which is the fastest way to be accurate.


## How to use this in Clipchamp (no microphone needed)
1. Record the screen WITHOUT audio: Create a new video -> Record & create -> Screen. Turn the microphone off. Record one scene at a time and follow the order in docs/video-narration.md and docs/swagger-demo-steps.md.
2. In the left menu click **Text to speech**. Choose language English and a voice. Paste the text of ONE scene, click **Save to media**, then drag the audio onto the timeline under that scene's clip.
3. Adjust: if the voice is longer than the clip, drag the clip's edge to extend it, or use the speed control to speak faster. If shorter, trim the clip.
4. Add a title card at the start (Book Worm - Capstone) and the GitHub link as a text overlay in the last scene.
5. Export at 1080p.

Tips:
- Keep clips 30-90 seconds each so syncing is easy.
- "A P I", "J S O N", "I B M" with spaces are on purpose, so the voice spells them out.
- Scene 4 must show real Bob interaction on screen; the audio only describes it.
