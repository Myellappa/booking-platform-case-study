package com.bookingplatform.booking;

import com.bookingplatform.common.BusinessException;
import com.bookingplatform.offer.OfferContext;
import com.bookingplatform.offer.OfferService;
import com.bookingplatform.payment.PaymentService;
import com.bookingplatform.show.MovieShow;
import com.bookingplatform.show.ShowRepository;
import com.bookingplatform.theatre.Seat;
import com.bookingplatform.theatre.SeatRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final BookingSeatRepository bookingSeatRepository;
    private final ShowRepository showRepository;
    private final SeatRepository seatRepository;
    private final SeatLockService seatLockService;
    private final OfferService offerService;
    private final PaymentService paymentService;

    public BookingService(
            BookingRepository bookingRepository,
            BookingSeatRepository bookingSeatRepository,
            ShowRepository showRepository,
            SeatRepository seatRepository,
            SeatLockService seatLockService,
            OfferService offerService,
            PaymentService paymentService
    ) {
        this.bookingRepository = bookingRepository;
        this.bookingSeatRepository = bookingSeatRepository;
        this.showRepository = showRepository;
        this.seatRepository = seatRepository;
        this.seatLockService = seatLockService;
        this.offerService = offerService;
        this.paymentService = paymentService;
    }

    @Transactional
    public BookingResponse book(BookingRequest request) {
        MovieShow show = showRepository.findById(request.showId())
                .orElseThrow(() -> new EntityNotFoundException("Show not found"));

        seatLockService.lockSeats(request.showId(), request.userId(), request.seatIds());
        try {
            List<Seat> seats = seatRepository.findAllById(request.seatIds());
            if (seats.size() != request.seatIds().size()) {
                throw new BusinessException("One or more seats are invalid");
            }
            boolean seatsBelongToShowScreen = seats.stream()
                    .allMatch(seat -> seat.getScreen().getId().equals(show.getScreen().getId()));
            if (!seatsBelongToShowScreen) {
                throw new BusinessException("Selected seats do not belong to this show screen");
            }

            List<Long> alreadyBooked = bookingSeatRepository.findConfirmedSeatIds(request.showId(), request.seatIds());
            if (!alreadyBooked.isEmpty()) {
                throw new BusinessException("Seats already booked: " + alreadyBooked);
            }

            List<BigDecimal> ticketPrices = seats.stream().map(seat -> show.getBasePrice()).toList();
            BigDecimal totalAmount = ticketPrices.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
            OfferService.OfferResult offerResult = offerService.applyOffers(new OfferContext(ticketPrices, show.getStartTime()));
            BigDecimal finalAmount = totalAmount.subtract(offerResult.totalDiscount());

            Booking booking = new Booking();
            booking.setUserId(request.userId());
            booking.setShowId(request.showId());
            booking.setTotalAmount(totalAmount);
            booking.setDiscountAmount(offerResult.totalDiscount());
            booking.setFinalAmount(finalAmount);
            for (Seat seat : seats) {
                booking.addSeat(new BookingSeat(show.getId(), seat.getId(), seat.label(), show.getBasePrice()));
            }

            Booking pendingBooking = bookingRepository.save(booking);
            PaymentService.PaymentResult payment = paymentService.charge(pendingBooking.getId(), finalAmount);
            pendingBooking.setStatus("SUCCESS".equals(payment.status()) ? BookingStatus.CONFIRMED : BookingStatus.PAYMENT_FAILED);

            Booking saved = bookingRepository.save(pendingBooking);
            return BookingResponse.from(saved, payment.gatewayReference(), offerResult);
        } finally {
            seatLockService.releaseSeats(request.showId(), request.seatIds());
        }
    }
}
