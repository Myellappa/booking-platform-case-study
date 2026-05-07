package com.bookingplatform.offer;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class ThirdTicketDiscountStrategy implements OfferStrategy {

    @Override
    public BigDecimal calculateDiscount(OfferContext context) {
        BigDecimal discount = BigDecimal.ZERO;
        for (int i = 2; i < context.ticketPrices().size(); i += 3) {
            discount = discount.add(context.ticketPrices().get(i).multiply(new BigDecimal("0.50")));
        }
        return discount.setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String name() {
        return "50% discount on every third ticket";
    }
}
