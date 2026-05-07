package com.bookingplatform.payment;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class PaymentService {

    public PaymentResult charge(Long bookingId, BigDecimal amount) {
        return new PaymentResult(bookingId, "SUCCESS", "MOCK-" + UUID.randomUUID());
    }

    public record PaymentResult(Long bookingId, String status, String gatewayReference) {
    }
}
