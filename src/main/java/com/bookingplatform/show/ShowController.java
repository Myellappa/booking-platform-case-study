package com.bookingplatform.show;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/shows")
@Tag(name = "Shows", description = "Show creation and movie browsing APIs")
public class ShowController {

    private final ShowRepository showRepository;
    private final ShowService showService;

    public ShowController(ShowRepository showRepository, ShowService showService) {
        this.showRepository = showRepository;
        this.showService = showService;
    }

    @GetMapping("/search")
    @Operation(
            summary = "Browse shows",
            description = "Browse theatres currently running a selected movie in a city, including show timings by date."
    )
    BrowseShowsResponse search(
            @Parameter(example = "1") @RequestParam Long movieId,
            @Parameter(example = "Hyderabad") @RequestParam String city,
            @Parameter(example = "2026-05-06") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        List<MovieShow> shows = showRepository.search(movieId, city, date);
        Map<Long, List<MovieShow>> byTheatre = shows.stream()
                .collect(Collectors.groupingBy(show -> show.getTheatre().getId()));

        List<TheatreShowsResponse> theatres = byTheatre.values().stream()
                .map(theatreShows -> {
                    MovieShow first = theatreShows.get(0);
                    return new TheatreShowsResponse(
                            first.getTheatre().getId(),
                            first.getTheatre().getName(),
                            first.getTheatre().getAddress(),
                            theatreShows.stream()
                                    .map(show -> new ShowSlotResponse(
                                            show.getId(),
                                            show.getScreen().getId(),
                                            show.getScreen().getName(),
                                            show.getStartTime(),
                                            show.getBasePrice()
                                    ))
                                    .toList()
                    );
                })
                .toList();

        return new BrowseShowsResponse(movieId, city, date, theatres);
    }

    @PostMapping
    @Operation(summary = "Create show", description = "Creates a movie show for a theatre screen on a selected date and time.")
    MovieShow create(@Valid @RequestBody CreateShowRequest request) {
        return showService.create(new ShowService.CreateShowCommand(
                request.movieId(),
                request.theatreId(),
                request.screenId(),
                request.showDate(),
                request.startTime(),
                request.basePrice()
        ));
    }

    @Schema(description = "Create show request")
    public record CreateShowRequest(
            @Schema(example = "1")
            @NotNull Long movieId,

            @Schema(example = "1")
            @NotNull Long theatreId,

            @Schema(example = "1")
            @NotNull Long screenId,

            @Schema(example = "2026-05-06")
            @NotNull LocalDate showDate,

            @Schema(example = "14:30")
            @NotNull LocalTime startTime,

            @Schema(example = "250.00")
            @NotNull @DecimalMin("1.00") BigDecimal basePrice
    ) {
    }

    public record BrowseShowsResponse(Long movieId, String city, LocalDate date, List<TheatreShowsResponse> theatres) {
    }

    public record TheatreShowsResponse(Long theatreId, String theatreName, String address, List<ShowSlotResponse> shows) {
    }

    public record ShowSlotResponse(Long showId, Long screenId, String screenName, LocalTime startTime, BigDecimal price) {
    }
}
