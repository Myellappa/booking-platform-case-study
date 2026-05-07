package com.bookingplatform.offer;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;

public record OfferContext(List<BigDecimal> ticketPrices, LocalTime showStartTime) {
}
