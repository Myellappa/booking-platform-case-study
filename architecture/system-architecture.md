# Booking Platform Architecture

The implementation is a modular Spring Boot application that can later be split into microservices. It keeps code simple for the case study while preserving clear service boundaries.

```mermaid
flowchart LR
    Client[Client or Swagger] --> API[Spring Boot REST APIs]
    API --> Movie[Movie Module]
    API --> Theatre[Theatre Module]
    API --> Show[Show Module]
    API --> Booking[Booking Module]
    Booking --> Offer[Offer Module]
    Booking --> Payment[Mock Payment Module]
    API --> LLM[LLM Architecture Module]
    Movie --> DB[(H2/PostgreSQL)]
    Theatre --> DB
    Show --> DB
    Booking --> DB
```

## Included Scenarios

- Browse theatres running a selected movie in a city by date.
- Book movie tickets by selecting show and seats.
- Apply 50% discount on every third ticket.
- Apply 20% discount for afternoon shows.
- Mock payment gateway integration.
- Seat locking abstraction, implemented in memory for demo and replaceable with Redis.

## Future Microservice Split

- Movie Service
- Theatre Service
- Show Service
- Booking Service
- Offer Service
- Payment Service
- LLM Orchestration Service
