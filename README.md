# RailConnect - Java Railway Reservation Demooooo

A Spring Boot 3.4.5 + Java 21 railway reservation demonstration. This is an independently built educational replica of common railway booking workflows, not an official IRCTC product.

## Run in Eclipse
1. Install JDK 21 and Maven.
2. Eclipse: File -> Import -> Existing Maven Projects.
3. Select this project folder and finish.
4. Run `RailwayApplication.java` as Java Application (or Spring Boot App).
5. Open http://localhost:8080

Demo login: `demo` / `demo123`

## Included
- Registration and login using HTTP session
- Train search for seeded demo routes
- One-passenger demo booking
- Simulated UPI/card/net-banking payment selection
- PNR generation and enquiry
- Booking history, ticket view/print and cancellation
- In-memory storage only

## Important limitations
- No database or persistence: all data disappears on application restart.
- No live IRCTC/Indian Railways API, schedules, seat inventory, fares or PNR system.
- Payment is simulated only. No real payment gateway is connected.
- This starter stores demo passwords in memory as plain text and is not production-ready.
- Cancellation is a demo status change; it does not perform a real refund.
- Train inventory is shared demo data; this is not safe for production concurrent booking.
