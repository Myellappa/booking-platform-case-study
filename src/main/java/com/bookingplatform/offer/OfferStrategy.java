package com.bookingplatform.offer;

import java.math.BigDecimal;

public interface OfferStrategy {
    BigDecimal calculateDiscount(OfferContext context);

    String name();
}
