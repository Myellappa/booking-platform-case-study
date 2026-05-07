# High Level Design - Booking Platform

## 1. Objective

XYZ wants to build an online movie ticket booking platform for:

- B2C customers who browse movies, theatres, shows, offers, and book tickets.
- B2B theatre partners who onboard theatres, configure screens/seats, and manage shows.

This implementation is a modular Spring Boot application. It is intentionally designed with clear boundaries so it can later be split into independent microservices.

## 2. Key Functional Requirements

- Browse movies by city, language, and genre.
- Browse theatres currently running a selected movie in a city on a selected date.
- View show timings and prices.
- Book movie tickets by selecting show and preferred seats.
- Prevent duplicate booking of the same seat.
- Apply platform offers:
  - 50% discount on every third ticket.
  - 20% discount for afternoon shows.
- Mock payment gateway integration.
- Expose LLM architecture use cases for customer assistant and theatre partner assistant.

## 3. Non-Functional Requirements

- High availability target: 99.99% in production.
- Scalable reads for movie/show browsing.
- Strong consistency for seat booking.
- Secure APIs and protection against OWASP Top 10 risks.
- Extensible offer engine.
- Observable platform with health checks, metrics, logs, and tracing.
- Future-ready for multi-city, multi-country, and localization support.

## 4. Architecture Style

Current implementation:

- Modular monolith using Spring Boot.
- Single deployable application.
- Clear package boundaries for each domain.
- Shared relational database for demo simplicity.

Future production architecture:

- Microservices with independent databases.
- API Gateway.
- Service discovery.
- Redis for distributed seat locks.
- Kafka/RabbitMQ for async events.
- PostgreSQL/MySQL for transactional data.
- Vector DB and LLM orchestration service for AI use cases.

## 5. High Level Component Diagram

```mermaid
flowchart LR
    Client[Client / Swagger / Postman] --> API[Spring Boot REST API]

    API --> Movie[Movie Module]
    API --> Theatre[Theatre Module]
    API --> Show[Show Module]
    API --> Booking[Booking Module]
    API --> LLM[LLM Architecture Module]

    Booking --> SeatLock[Seat Lock Service]
    Booking --> Offer[Offer Module]
    Booking --> Payment[Mock Payment Service]

    Movie --> DB[(H2 Database)]
    Theatre --> DB
    Show --> DB
    Booking --> DB
```

## 6. Future Microservices View

```mermaid
flowchart LR
    User[Customer / Theatre Partner] --> Gateway[API Gateway]
    Gateway --> Auth[Auth Service]
    Gateway --> MovieSvc[Movie Service]
    Gateway --> TheatreSvc[Theatre Service]
    Gateway --> ShowSvc[Show Service]
    Gateway --> BookingSvc[Booking Service]
    Gateway --> LlmSvc[LLM Orchestration Service]

    BookingSvc --> OfferSvc[Offer Service]
    BookingSvc --> PaymentSvc[Payment Service]
    BookingSvc --> Redis[(Redis Seat Locks)]
    BookingSvc --> Kafka[(Kafka Events)]

    MovieSvc --> MovieDB[(Movie DB)]
    TheatreSvc --> TheatreDB[(Theatre DB)]
    ShowSvc --> ShowDB[(Show DB)]
    BookingSvc --> BookingDB[(Booking DB)]
    LlmSvc --> VectorDB[(Vector DB)]
```

## 7. Main Modules

| Module | Responsibility |
| --- | --- |
| Movie | Movie catalog with title, language, genre, duration, release date |
| Theatre | Theatre onboarding, screens, seats |
| Show | Show creation and browsing by movie, city, date |
| Booking | Ticket booking, seat validation, booking confirmation |
| Offer | Discount calculation using strategy pattern |
| Payment | Mock payment gateway integration |
| LLM | LLM architecture API and design documentation |

## 8. Data Flow - Browse Shows

```mermaid
sequenceDiagram
    participant C as Customer
    participant API as ShowController
    participant S as ShowRepository
    participant DB as Database

    C->>API: GET /api/shows/search?movieId=1&city=Hyderabad&date=YYYY-MM-DD
    API->>S: search(movieId, city, date)
    S->>DB: Query shows joined with movie, theatre, screen
    DB-->>S: Matching shows
    S-->>API: Show entities
    API-->>C: Grouped theatres and show timings
```

## 9. Data Flow - Book Tickets

```mermaid
sequenceDiagram
    participant C as Customer
    participant API as BookingController
    participant B as BookingService
    participant L as SeatLockService
    participant O as OfferService
    participant P as PaymentService
    participant DB as Database

    C->>API: POST /api/bookings
    API->>B: book(request)
    B->>DB: Validate show
    B->>L: Lock seats
    B->>DB: Validate seats and existing bookings
    B->>O: Calculate offers
    B->>DB: Save pending booking
    B->>P: Mock payment
    P-->>B: Payment success
    B->>DB: Confirm booking
    B->>L: Release locks
    B-->>API: Booking response
    API-->>C: Confirmed ticket
```

## 10. Database Overview

Main entities:

- `Movie`
- `Theatre`
- `Screen`
- `Seat`
- `MovieShow`
- `Booking`
- `BookingSeat`

Relationship summary:

- One theatre has many screens.
- One screen has many seats.
- One movie has many shows.
- One show belongs to one movie, one theatre, and one screen.
- One booking has many booked seats.

## 11. Transaction Management

The ticket booking operation is transactional.

Transactional steps:

1. Validate show.
2. Lock requested seats.
3. Validate seats belong to the show screen.
4. Check seats are not already booked.
5. Calculate total and discounts.
6. Save pending booking.
7. Process mock payment.
8. Confirm booking.
9. Release temporary seat locks.

Production recommendation:

- Use Redis for distributed seat locks.
- Use database constraints to prevent duplicate confirmed bookings.
- Use Saga pattern for booking-payment-notification consistency.

## 12. Scalability Design

For production:

- Deploy services on Kubernetes.
- Run multiple replicas of read-heavy services.
- Use Redis cache for movie/show search.
- Use read replicas for browse APIs.
- Partition data by city/country for scale.
- Use Kafka for booking events, notifications, analytics.
- Use CDN for static UI assets.

## 13. Availability Design

To target 99.99%:

- Multi-AZ deployment.
- Load-balanced API Gateway.
- Health checks with Spring Boot Actuator.
- Circuit breakers using Resilience4j.
- Database backups and replicas.
- Blue-green or canary deployments.
- Graceful degradation for offers/notifications.

## 14. Security Design

Recommended production security:

- JWT-based authentication.
- Role-based authorization:
  - `CUSTOMER`
  - `THEATRE_PARTNER`
  - `ADMIN`
- Input validation with Bean Validation.
- Parameterized DB access through JPA.
- API Gateway rate limiting.
- HTTPS everywhere.
- Secrets in Vault/Cloud Secret Manager.
- PII masking in logs.

OWASP controls:

- Injection: JPA repositories and validation.
- Broken auth: JWT, refresh token, role checks.
- Sensitive data exposure: encryption and masked logs.
- Security misconfiguration: environment-specific config.
- Broken access control: method/API authorization.

## 15. Observability

Recommended tools:

- Spring Boot Actuator
- Prometheus
- Grafana
- ELK/OpenSearch
- OpenTelemetry
- Jaeger/Tempo

Important KPIs:

- Booking success rate
- Payment success rate
- Search latency
- Booking latency
- Seat lock conflicts
- Show occupancy
- Revenue by city/theatre/movie
- Error rate

## 16. LLM Architecture

LLM layer should sit above booking platform APIs.

Use cases:

- Natural language movie search.
- Booking assistant.
- Theatre partner assistant.
- Customer support assistant.
- Analytics assistant.

Key design rule:

The LLM should not directly write to the database. It should call authorized APIs through a tool-calling layer.

