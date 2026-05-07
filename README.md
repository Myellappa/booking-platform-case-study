# Booking Platform Case Study

Spring Boot implementation for the movie ticket booking platform case study. The code is intentionally kept as a modular monolith so it is easy to run and present, while the packages map cleanly to future microservices.

## Tech Stack

- Java 17
- Spring Boot 3.3.5
- Spring Web
- Spring Data JPA
- Bean Validation
- H2 in-memory database
- Springdoc OpenAPI / Swagger
- JUnit 5

## Modules

- `movie`: movie catalog
- `theatre`: theatres, screens, seats
- `show`: show creation and browsing
- `booking`: transactional ticket booking
- `offer`: discount rules using Strategy pattern
- `payment`: mock payment gateway
- `llm`: LLM architecture endpoint and design notes

## Run

Install Java 17 and Maven, then run:

```bash
mvn spring-boot:run
```

Open:

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`
- Grouped OpenAPI JSON: `http://localhost:8080/v3/api-docs/booking-platform`
- H2 Console: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:bookingdb`
- User: `sa`
- Password: empty

## Demo Flow

1. List seeded movies:

```http
GET /api/movies
```

2. Search shows for movie `1` in Hyderabad today:

```http
GET /api/shows/search?movieId=1&city=Hyderabad&date=YYYY-MM-DD
```

Use today's date from the seeded data.

3. List seats for a screen:

```http
GET /api/theatres/screens/{screenId}/seats
```

4. Book three seats:

```http
POST /api/bookings
Content-Type: application/json

{
  "userId": 101,
  "showId": 1,
  "seatIds": [1, 2, 3]
}
```

Expected behavior:

- Seats are locked before confirmation.
- Already confirmed seats cannot be booked again.
- Afternoon shows receive a 20% discount.
- Every third ticket receives a 50% discount.
- Payment is mocked and booking is confirmed.

## Debug with Swagger

Open:

```text
http://localhost:8080/swagger-ui.html
```

Use this order:

```text
Movies -> GET /api/movies
Shows -> GET /api/shows/search
Theatres -> GET /api/theatres/screens/{screenId}/seats
Bookings -> POST /api/bookings
LLM Architecture -> GET /api/llm-architecture
```

Swagger has example values for request bodies and query parameters. Click `Try it out`, fill the required values, then click `Execute`.

## Important APIs

### Browse Shows

```http
GET /api/shows/search?movieId=1&city=Hyderabad&date=2026-05-06
```

### Create Show

```http
POST /api/shows
Content-Type: application/json

{
  "movieId": 1,
  "theatreId": 1,
  "screenId": 1,
  "showDate": "2026-05-06",
  "startTime": "14:30",
  "basePrice": 250
}
```

### Book Tickets

```http
POST /api/bookings
Content-Type: application/json

{
  "userId": 101,
  "showId": 1,
  "seatIds": [1, 2, 3]
}
```

### LLM Architecture

```http
GET /api/llm-architecture
```

## Transaction Design

The booking operation is annotated with `@Transactional`. It validates the show, locks seats, checks confirmed bookings, calculates offers, creates booking records, calls a mock payment service, and confirms the booking.

For production, replace the in-memory `SeatLockService` with Redis using keys such as:

```text
seat-lock:{showId}:{seatId}
```

Use a TTL of around five minutes.

## Design Patterns Used

- Strategy Pattern: offer calculation rules
- Repository Pattern: Spring Data repositories
- Service Layer Pattern: business logic in services
- DTO Pattern: booking and show search responses
- Modular Monolith: clean boundaries that can later become microservices

## Production Enhancements

- PostgreSQL instead of H2
- Redis distributed seat locking
- Kafka events for booking confirmation and notifications
- Spring Security with JWT
- API Gateway and rate limiting
- OpenTelemetry tracing
- Prometheus and Grafana monitoring
- CI/CD with Docker and Kubernetes

## Architecture Documents

- `architecture/HLD.md`
- `architecture/LLD.md`
- `architecture/system-architecture.md`
- `architecture/llm-architecture.md`

## GitHub Upload Steps

```bash
git init
git add .
git commit -m "Implement booking platform case study"
git branch -M main
git remote add origin https://github.com/<your-user>/booking-platform-case-study.git
git push -u origin main
```
