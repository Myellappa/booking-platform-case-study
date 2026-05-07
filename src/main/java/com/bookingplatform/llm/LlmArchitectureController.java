package com.bookingplatform.llm;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/llm-architecture")
@Tag(name = "LLM Architecture", description = "LLM architecture design endpoint for the case study")
public class LlmArchitectureController {

    @GetMapping
    @Operation(summary = "View LLM architecture", description = "Returns the LLM assistant architecture, use cases, components, and design decisions.")
    LlmArchitectureResponse architecture() {
        return new LlmArchitectureResponse(
                "LLM assistant layer for movie discovery, booking support, theatre partner operations, and analytics.",
                List.of(
                        "Natural language movie and theatre search",
                        "Booking assistant with offer explanation",
                        "Theatre partner assistant for show and inventory operations",
                        "Customer support assistant for refunds, cancellations, and booking status",
                        "Business analytics assistant over revenue, occupancy, and city performance"
                ),
                List.of(
                        "API Gateway",
                        "LLM Orchestration Service",
                        "Prompt Manager",
                        "RAG Retriever",
                        "Vector Database",
                        "Guardrails and Policy Validator",
                        "Tool Calling Adapter",
                        "Audit Logger",
                        "Booking Platform APIs"
                ),
                List.of(
                        "Use RAG for policies, FAQs, theatre onboarding documents, and operational SOPs.",
                        "Use tool calling only for authenticated transactional actions such as booking lookup or show creation.",
                        "Keep PII and payment data out of prompts; pass only references and masked values.",
                        "Log prompts, retrieved document IDs, model version, and tool calls for auditability.",
                        "Route payment and booking writes through deterministic Spring services, not directly through the model."
                )
        );
    }

    public record LlmArchitectureResponse(
            String summary,
            List<String> useCases,
            List<String> components,
            List<String> designDecisions
    ) {
    }
}
