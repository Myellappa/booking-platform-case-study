package com.bookingplatform.booking;

import com.bookingplatform.common.BusinessException;
import com.bookingplatform.show.MovieShow;
import com.bookingplatform.show.ShowRepository;
import com.bookingplatform.theatre.Seat;
import com.bookingplatform.theatre.SeatRepository;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
class BookingServiceTest {

    private final BookingService bookingService;
    private final ShowRepository showRepository;
    private final SeatRepository seatRepository;

    BookingServiceTest(BookingService bookingService, ShowRepository showRepository, SeatRepository seatRepository) {
        this.bookingService = bookingService;
        this.showRepository = showRepository;
        this.seatRepository = seatRepository;
    }

    @Test
    void booksSeatsAndPreventsDuplicateBooking() {
        MovieShow show = showRepository.findAll().stream()
                .filter(movieShow -> movieShow.getStartTime().getHour() == 14)
                .findFirst()
                .orElseThrow();
        List<Long> seatIds = seatRepository.findByScreenId(show.getScreen().getId()).stream()
                .limit(3)
                .map(Seat::getId)
                .toList();

        BookingResponse response = bookingService.book(new BookingRequest(101L, show.getId(), seatIds));

        assertThat(response.status()).isEqualTo(BookingStatus.CONFIRMED);
        assertThat(response.seats()).hasSize(3);
        assertThat(response.totalAmount()).isEqualByComparingTo(new BigDecimal("750.00"));
        assertThat(response.discountAmount()).isEqualByComparingTo(new BigDecimal("275.00"));
        assertThat(response.finalAmount()).isEqualByComparingTo(new BigDecimal("475.00"));

        assertThatThrownBy(() -> bookingService.book(new BookingRequest(102L, show.getId(), seatIds)))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Seats already booked");
    }
}
