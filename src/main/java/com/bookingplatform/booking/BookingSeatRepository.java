package com.bookingplatform.booking;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;

public interface BookingSeatRepository extends JpaRepository<BookingSeat, Long> {

    @Query("""
            select bs.seatId from BookingSeat bs
            where bs.showId = :showId
              and bs.seatId in :seatIds
              and bs.status = com.bookingplatform.booking.SeatBookingStatus.CONFIRMED
            """)
    List<Long> findConfirmedSeatIds(Long showId, Collection<Long> seatIds);
}
