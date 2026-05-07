package com.bookingplatform.offer;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class AfternoonShowDiscountStrategy implements OfferStrategy {

    @Override
    public BigDecimal calculateDiscount(OfferContext context) {
        boolean afternoonShow = !context.showStartTime().isBefore(java.time.LocalTime.NOON)
                && context.showStartTime().isBefore(java.time.LocalTime.of(16, 0));
        if (!afternoonShow) {
            return BigDecimal.ZERO;
        }
        BigDecimal total = context.ticketPrices().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        return total.multiply(new BigDecimal("0.20")).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String name() {
        return "20% discount for afternoon shows";
    }
}
