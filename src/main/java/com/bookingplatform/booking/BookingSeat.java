package com.bookingplatform.booking;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(uniqueConstraints = {
        @UniqueConstraint(name = "uk_show_seat_confirmed", columnNames = {"showId", "seatId", "status"})
})
public class BookingSeat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Booking booking;

    @Column(nullable = false)
    private Long showId;

    @Column(nullable = false)
    private Long seatId;

    @Column(nullable = false)
    private String seatLabel;

    @Column(nullable = false)
    private BigDecimal price;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SeatBookingStatus status = SeatBookingStatus.CONFIRMED;

    public BookingSeat(Long showId, Long seatId, String seatLabel, BigDecimal price) {
        this.showId = showId;
        this.seatId = seatId;
        this.seatLabel = seatLabel;
        this.price = price;
    }

    public BookingSeat() {
    }

    public Long getId() {
        return id;
    }

    public Booking getBooking() {
        return booking;
    }

    public void setBooking(Booking booking) {
        this.booking = booking;
    }

    public Long getShowId() {
        return showId;
    }

    public void setShowId(Long showId) {
        this.showId = showId;
    }

    public Long getSeatId() {
        return seatId;
    }

    public void setSeatId(Long seatId) {
        this.seatId = seatId;
    }

    public String getSeatLabel() {
        return seatLabel;
    }

    public void setSeatLabel(String seatLabel) {
        this.seatLabel = seatLabel;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public SeatBookingStatus getStatus() {
        return status;
    }

    public void setStatus(SeatBookingStatus status) {
        this.status = status;
    }
}
