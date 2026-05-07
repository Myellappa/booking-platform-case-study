# Testing Guide

Use this guide to test the booking platform from IntelliJ, Maven, Swagger, or Postman.

## 1. Start the Application

```bash
mvn spring-boot:run
```

Application URL:

```text
http://localhost:8080
```

Swagger:

```text
http://localhost:8080/swagger-ui.html
```

OpenAPI JSON:

```text
http://localhost:8080/v3/api-docs
```

Grouped OpenAPI JSON:

```text
http://localhost:8080/v3/api-docs/booking-platform
```

H2 Console:

```text
http://localhost:8080/h2-console
```

H2 settings:

```text
JDBC URL: jdbc:h2:mem:bookingdb
User: sa
Password: leave empty
```

## 2. Run Automated Tests

```bash
mvn test
```

Included tests:

- `OfferServiceTest`: verifies third-ticket and afternoon discounts.
- `BookingServiceTest`: verifies successful booking and duplicate-seat prevention.

## 3. Manual API Test Flow

The application loads seed data on startup.

You can run this entire flow from Swagger by opening:

```text
http://localhost:8080/swagger-ui.html
```

### List Movies

```http
GET http://localhost:8080/api/movies
```

Use one movie id from the response.

### Browse Shows

Use today's date from your machine because seed data is created for `LocalDate.now()`.

```http
GET http://localhost:8080/api/shows/search?movieId=1&city=Hyderabad&date=YYYY-MM-DD
```

Expected:

- Theatres in Hyderabad
- Show timings
- Screen id
- Show id
- Price

### List Seats

Use the `screenId` from the browse shows response.

```http
GET http://localhost:8080/api/theatres/screens/1/seats
```

Pick three seat ids from the response.

### Book Tickets

```http
POST http://localhost:8080/api/bookings
Content-Type: application/json

{
  "userId": 101,
  "showId": 1,
  "seatIds": [1, 2, 3]
}
```

Expected:

```json
{
  "bookingId": 1,
  "status": "CONFIRMED",
  "totalAmount": 750.00,
  "discountAmount": 275.00,
  "finalAmount": 475.00,
  "seats": ["A1", "A2", "A3"]
}
```

The discount is `275` because:

- Third ticket discount: `125`
- Afternoon show discount: `150`

### Test Duplicate Booking

Run the same booking request again with another user:

```http
POST http://localhost:8080/api/bookings
Content-Type: application/json

{
  "userId": 102,
  "showId": 1,
  "seatIds": [1, 2, 3]
}
```

Expected:

```text
409 Conflict
Seats already booked
```

## 4. LLM Architecture Endpoint

```http
GET http://localhost:8080/api/llm-architecture
```

Expected:

- LLM use cases
- Architecture components
- Security and design decisions

## 5. Common Issues

If port `8080` is busy, change this in:

```text
src/main/resources/application.yml
```

```yaml
server:
  port: 8081
```

If Swagger does not open, confirm the application started successfully and there are no compilation errors.
