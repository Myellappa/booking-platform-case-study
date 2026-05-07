package com.bookingplatform.booking;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/bookings")
@Tag(name = "Bookings", description = "Ticket booking APIs with seat locking, offers, and mock payment")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping
    @Operation(
            summary = "Book movie tickets",
            description = "Books seats for a show, applies discounts, performs mock payment, and confirms the booking."
    )
    BookingResponse book(@Valid @RequestBody BookingRequest request) {
        return bookingService.book(request);
    }
}
