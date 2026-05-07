# Low Level Design - Booking Platform

## 1. Package Structure

```text
com.bookingplatform
  booking
  bootstrap
  common
  config
  llm
  movie
  offer
  payment
  show
  theatre
```

## 2. Class Responsibilities

### Movie Module

| Class | Responsibility |
| --- | --- |
| `Movie` | JPA entity for movie catalog |
| `MovieStatus` | Movie status enum |
| `MovieRepository` | CRUD repository for movies |
| `MovieController` | REST APIs to list/create movies |

### Theatre Module

| Class | Responsibility |
| --- | --- |
| `Theatre` | JPA entity for theatre |
| `Screen` | JPA entity for theatre screen |
| `Seat` | JPA entity for physical seat |
| `TheatreRepository` | Theatre queries |
| `ScreenRepository` | Screen queries |
| `SeatRepository` | Seat queries |
| `TheatreController` | Theatre, screen, and seat APIs |

### Show Module

| Class | Responsibility |
| --- | --- |
| `MovieShow` | JPA entity for scheduled movie show |
| `ShowStatus` | Show status enum |
| `ShowRepository` | Show search query |
| `ShowService` | Show creation business logic |
| `ShowController` | Show search and create APIs |

### Booking Module

| Class | Responsibility |
| --- | --- |
| `Booking` | Booking aggregate root |
| `BookingSeat` | Seat selected under a booking |
| `BookingStatus` | Booking lifecycle status |
| `SeatBookingStatus` | Booked seat status |
| `BookingRepository` | Booking persistence |
| `BookingSeatRepository` | Seat booking lookup |
| `SeatLockService` | Temporary in-memory seat locking |
| `BookingService` | Main ticket booking transaction |
| `BookingController` | Booking API |
| `BookingRequest` | Booking request DTO |
| `BookingResponse` | Booking response DTO |

### Offer Module

| Class | Responsibility |
| --- | --- |
| `OfferStrategy` | Strategy interface for discount rules |
| `ThirdTicketDiscountStrategy` | 50% discount on every third ticket |
| `AfternoonShowDiscountStrategy` | 20% discount for afternoon shows |
| `OfferContext` | Input data for offer calculation |
| `OfferService` | Applies all active offer strategies |

### Payment Module

| Class | Responsibility |
| --- | --- |
| `PaymentService` | Mock payment gateway integration |

### LLM Module

| Class | Responsibility |
| --- | --- |
| `LlmArchitectureController` | Returns LLM architecture use cases/components |

### Common/Config

| Class | Responsibility |
| --- | --- |
| `ApiExceptionHandler` | Global REST exception handling |
| `BusinessException` | Domain-level exception |
| `OpenApiConfig` | Swagger/OpenAPI metadata and grouping |
| `DataInitializer` | Seed demo data on startup |

## 3. Entity Design

### Movie

```text
id
title
language
genre
durationMinutes
releaseDate
status
```

### Theatre

```text
id
name
city
address
partnerName
```

### Screen

```text
id
theatre_id
name
```

### Seat

```text
id
screen_id
rowLabel
seatNumber
seatType
```

### MovieShow

```text
id
movie_id
theatre_id
screen_id
showDate
startTime
endTime
basePrice
status
```

### Booking

```text
id
userId
showId
totalAmount
discountAmount
finalAmount
status
createdAt
```

### BookingSeat

```text
id
booking_id
showId
seatId
seatLabel
price
status
```

## 4. API Design

### List Movies

```http
GET /api/movies
```

### Create Movie

```http
POST /api/movies
Content-Type: application/json

{
  "title": "Kalki 2898 AD",
  "language": "Telugu",
  "genre": "Sci-Fi",
  "durationMinutes": 180,
  "releaseDate": "2024-06-27"
}
```

### List Theatres

```http
GET /api/theatres?city=Hyderabad
```

### Create Theatre

```http
POST /api/theatres
Content-Type: application/json

{
  "name": "PVR Nexus Mall",
  "city": "Hyderabad",
  "address": "Kukatpally, Hyderabad",
  "partnerName": "PVR Cinemas"
}
```

### Create Screen

```http
POST /api/theatres/{theatreId}/screens
Content-Type: application/json

{
  "name": "Screen 1"
}
```

### List Seats

```http
GET /api/theatres/screens/{screenId}/seats
```

### Browse Shows

```http
GET /api/shows/search?movieId=1&city=Hyderabad&date=2026-05-06
```

Response:

```json
{
  "movieId": 1,
  "city": "Hyderabad",
  "date": "2026-05-06",
  "theatres": [
    {
      "theatreId": 1,
      "theatreName": "PVR Nexus Mall",
      "address": "Kukatpally, Hyderabad",
      "shows": [
        {
          "showId": 1,
          "screenId": 1,
          "screenName": "Screen 1",
          "startTime": "14:30:00",
          "price": 250.00
        }
      ]
    }
  ]
}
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
  "basePrice": 250.00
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

Response:

```json
{
  "bookingId": 1,
  "status": "CONFIRMED",
  "totalAmount": 750.00,
  "discountAmount": 275.00,
  "finalAmount": 475.00,
  "paymentReference": "MOCK-...",
  "seats": ["A1", "A2", "A3"],
  "appliedOffers": [
    {
      "name": "50% discount on every third ticket",
      "discount": 125.00
    },
    {
      "name": "20% discount for afternoon shows",
      "discount": 150.00
    }
  ]
}
```

## 5. Booking Algorithm

```text
book(request):
  show = find show by request.showId
  lock requested seats
  try:
    seats = find all requested seats
    if any seat missing:
      throw error

    if any seat does not belong to show.screen:
      throw error

    alreadyBooked = find confirmed booked seats for show
    if alreadyBooked is not empty:
      throw error

    ticketPrices = base price for each selected seat
    totalAmount = sum(ticketPrices)
    discount = offerService.applyOffers(ticketPrices, show.startTime)
    finalAmount = totalAmount - discount

    create booking with PENDING_PAYMENT
    create booking seats
    save booking

    payment = paymentService.charge(bookingId, finalAmount)
    if payment success:
      mark booking CONFIRMED
    else:
      mark booking PAYMENT_FAILED

    save booking
    return response
  finally:
    release seat locks
```

## 6. Offer Calculation Design

The offer module uses Strategy Pattern.

```mermaid
classDiagram
    class OfferStrategy {
        <<interface>>
        +calculateDiscount(OfferContext)
        +name()
    }

    class ThirdTicketDiscountStrategy
    class AfternoonShowDiscountStrategy
    class OfferService
    class OfferContext

    OfferStrategy <|.. ThirdTicketDiscountStrategy
    OfferStrategy <|.. AfternoonShowDiscountStrategy
    OfferService --> OfferStrategy
    OfferService --> OfferContext
```

### Third Ticket Rule

```text
For every third ticket, apply 50% discount on that ticket.
```

Example:

```text
Ticket prices: 250, 250, 250
Discount: 125
```

### Afternoon Show Rule

```text
If show time is >= 12:00 and < 16:00, apply 20% discount on total ticket amount.
```

Example:

```text
Total: 750
Discount: 150
```

## 7. Seat Locking Design

Current implementation:

- In-memory `ConcurrentHashMap`.
- Lock key format:

```text
showId:seatId
```

- Lock TTL: 5 minutes.
- Lock is released after booking attempt.

Production implementation:

- Replace with Redis.
- Key:

```text
seat-lock:{showId}:{seatId}
```

- Use `SET NX EX` semantics.

## 8. Error Handling

Global exception handling is done in `ApiExceptionHandler`.

| Exception | HTTP Status |
| --- | --- |
| `EntityNotFoundException` | 404 |
| `BusinessException` | 409 |
| `MethodArgumentNotValidException` | 400 |

## 9. Transaction Boundaries

`BookingService.book()` is annotated with `@Transactional`.

This keeps the following changes atomic:

- Booking creation.
- Booking seat creation.
- Booking status update.

Seat locks are released in the `finally` block.

## 10. Swagger/OpenAPI

Swagger is configured in `OpenApiConfig`.

URLs:

```text
Swagger UI: http://localhost:8080/swagger-ui.html
OpenAPI JSON: http://localhost:8080/v3/api-docs
Grouped API JSON: http://localhost:8080/v3/api-docs/booking-platform
```

## 11. Test Design

Automated tests:

- `OfferServiceTest`
  - Verifies third ticket discount.
  - Verifies afternoon show discount.

- `BookingServiceTest`
  - Verifies successful seat booking.
  - Verifies duplicate booking prevention.

Manual test flow:

1. List movies.
2. Search shows.
3. List seats.
4. Book seats.
5. Try booking same seats again.

## 12. Future Enhancements

- Add Spring Security and JWT.
- Add real payment gateway.
- Add Redis seat locking.
- Add Kafka events.
- Add notification service.
- Add cancellation/refund workflow.
- Add partner authentication.
- Add production database migrations with Flyway/Liquibase.
- Split modules into microservices when scale requires it.

