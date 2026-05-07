package com.bookingplatform.booking;

import com.bookingplatform.offer.OfferService;

import java.math.BigDecimal;
import java.util.List;

public record BookingResponse(
        Long bookingId,
        BookingStatus status,
        BigDecimal totalAmount,
        BigDecimal discountAmount,
        BigDecimal finalAmount,
        String paymentReference,
        List<String> seats,
        List<OfferService.AppliedOffer> appliedOffers
) {
    static BookingResponse from(Booking booking, String paymentReference, OfferService.OfferResult offerResult) {
        return new BookingResponse(
                booking.getId(),
                booking.getStatus(),
                booking.getTotalAmount(),
                booking.getDiscountAmount(),
                booking.getFinalAmount(),
                paymentReference,
                booking.getSeats().stream().map(BookingSeat::getSeatLabel).toList(),
                offerResult.appliedOffers()
        );
    }
}
