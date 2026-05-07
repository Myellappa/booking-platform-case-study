package com.bookingplatform.booking;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

@Schema(description = "Ticket booking request")
public record BookingRequest(
        @Schema(description = "Customer/user id", example = "101")
        @NotNull Long userId,

        @Schema(description = "Show id selected from /api/shows/search", example = "1")
        @NotNull Long showId,

        @Schema(description = "Seat ids selected from /api/theatres/screens/{screenId}/seats", example = "[1,2,3]")
        @NotEmpty List<Long> seatIds
) {
}
