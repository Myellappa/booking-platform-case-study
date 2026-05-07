package com.bookingplatform.movie;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/movies")
@Tag(name = "Movies", description = "Movie catalog APIs")
public class MovieController {

    private final MovieRepository movieRepository;

    public MovieController(MovieRepository movieRepository) {
        this.movieRepository = movieRepository;
    }

    @GetMapping
    @Operation(summary = "List movies", description = "Returns all movies currently available in the platform catalog.")
    List<Movie> list() {
        return movieRepository.findAll();
    }

    @PostMapping
    @Operation(summary = "Create movie", description = "Adds a new movie to the platform catalog.")
    Movie create(@Valid @RequestBody CreateMovieRequest request) {
        return movieRepository.save(new Movie(
                request.title(),
                request.language(),
                request.genre(),
                request.durationMinutes(),
                request.releaseDate()
        ));
    }

    @Schema(description = "Create movie request")
    public record CreateMovieRequest(
            @Schema(example = "Kalki 2898 AD")
            @NotBlank String title,

            @Schema(example = "Telugu")
            @NotBlank String language,

            @Schema(example = "Sci-Fi")
            @NotBlank String genre,

            @Schema(example = "180")
            int durationMinutes,

            @Schema(example = "2024-06-27")
            LocalDate releaseDate
    ) {
    }
}
