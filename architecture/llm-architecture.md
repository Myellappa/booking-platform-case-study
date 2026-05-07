# LLM Architecture

This solution adds an LLM assistant layer on top of the booking platform. The LLM should not directly write booking data. It interprets user intent, retrieves trusted knowledge, applies guardrails, and calls Spring Boot APIs for deterministic actions.

## Primary Use Cases

- Natural language movie search: "Show Telugu sci-fi movies in Hyderabad today."
- Booking assistant: guide a customer through theatre, timing, seats, offers, and confirmation.
- Theatre partner assistant: help partners create shows, allocate seats, and review occupancy.
- Customer support: explain cancellation, refunds, offer eligibility, and booking status.
- Business analytics: answer questions about revenue, occupancy, top movies, and city trends.

## Components

```mermaid
flowchart LR
    U[Customer or Theatre Partner] --> G[API Gateway]
    G --> O[LLM Orchestration Service]
    O --> PM[Prompt Manager]
    O --> GR[Guardrails]
    O --> RAG[RAG Retriever]
    RAG --> V[(Vector DB)]
    RAG --> KB[(Policy and FAQ Store)]
    O --> T[Tool Calling Adapter]
    T --> BP[Booking Platform APIs]
    BP --> DB[(Transactional Database)]
    O --> A[Audit Logger]
```

## Design Decisions

- Use RAG for support policies, theatre onboarding documents, offer rules, and operational SOPs.
- Use tool calling for authenticated reads and writes such as booking lookup, show creation, and cancellation.
- Keep payment processing outside the LLM; the LLM can explain payment status but must not handle card data.
- Add moderation and policy guardrails before and after model calls.
- Log model version, prompt template, retrieved document IDs, tool calls, and final response metadata.

## Security

- Mask PII before prompt construction.
- Validate authorization before tool execution.
- Add rate limits at API Gateway.
- Use allow-listed tools only.
- Store prompt and response audit logs with retention policies.
