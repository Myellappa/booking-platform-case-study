package com.bookingplatform.theatre;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/theatres")
@Tag(name = "Theatres", description = "Theatre partner, screen, and seat APIs")
public class TheatreController {

    private final TheatreRepository theatreRepository;
    private final ScreenRepository screenRepository;
    private final SeatRepository seatRepository;

    public TheatreController(TheatreRepository theatreRepository, ScreenRepository screenRepository, SeatRepository seatRepository) {
        this.theatreRepository = theatreRepository;
        this.screenRepository = screenRepository;
        this.seatRepository = seatRepository;
    }

    @GetMapping
    @Operation(summary = "List theatres", description = "Returns all theatres or filters theatres by city.")
    List<Theatre> list(@Parameter(example = "Hyderabad") @RequestParam(required = false) String city) {
        return city == null ? theatreRepository.findAll() : theatreRepository.findByCityIgnoreCase(city);
    }

    @PostMapping
    @Operation(summary = "Create theatre", description = "Onboards a theatre partner location.")
    Theatre createTheatre(@Valid @RequestBody CreateTheatreRequest request) {
        return theatreRepository.save(new Theatre(request.name(), request.city(), request.address(), request.partnerName()));
    }

    @PostMapping("/{theatreId}/screens")
    @Operation(summary = "Create screen", description = "Creates a screen under a theatre.")
    Screen createScreen(@PathVariable Long theatreId, @Valid @RequestBody CreateScreenRequest request) {
        Theatre theatre = theatreRepository.findById(theatreId)
                .orElseThrow(() -> new EntityNotFoundException("Theatre not found"));
        return screenRepository.save(new Screen(theatre, request.name()));
    }

    @GetMapping("/screens/{screenId}/seats")
    @Operation(summary = "List seats", description = "Returns all seats configured for a screen. Use these seat IDs while booking.")
    List<Seat> seats(@PathVariable Long screenId) {
        return seatRepository.findByScreenId(screenId);
    }

    @Schema(description = "Create theatre request")
    public record CreateTheatreRequest(
            @Schema(example = "PVR Nexus Mall")
            @NotBlank String name,

            @Schema(example = "Hyderabad")
            @NotBlank String city,

            @Schema(example = "Kukatpally, Hyderabad")
            @NotBlank String address,

            @Schema(example = "PVR Cinemas")
            @NotBlank String partnerName
    ) {
    }

    @Schema(description = "Create screen request")
    public record CreateScreenRequest(
            @Schema(example = "Screen 1")
            @NotBlank String name
    ) {
    }
}
