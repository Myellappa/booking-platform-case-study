package com.bookingplatform.show;

import com.bookingplatform.movie.Movie;
import com.bookingplatform.movie.MovieRepository;
import com.bookingplatform.theatre.Screen;
import com.bookingplatform.theatre.ScreenRepository;
import com.bookingplatform.theatre.Theatre;
import com.bookingplatform.theatre.TheatreRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Service
public class ShowService {

    private final ShowRepository showRepository;
    private final MovieRepository movieRepository;
    private final TheatreRepository theatreRepository;
    private final ScreenRepository screenRepository;

    public ShowService(ShowRepository showRepository, MovieRepository movieRepository, TheatreRepository theatreRepository, ScreenRepository screenRepository) {
        this.showRepository = showRepository;
        this.movieRepository = movieRepository;
        this.theatreRepository = theatreRepository;
        this.screenRepository = screenRepository;
    }

    public MovieShow create(CreateShowCommand command) {
        Movie movie = movieRepository.findById(command.movieId())
                .orElseThrow(() -> new EntityNotFoundException("Movie not found"));
        Theatre theatre = theatreRepository.findById(command.theatreId())
                .orElseThrow(() -> new EntityNotFoundException("Theatre not found"));
        Screen screen = screenRepository.findById(command.screenId())
                .orElseThrow(() -> new EntityNotFoundException("Screen not found"));

        MovieShow show = new MovieShow();
        show.setMovie(movie);
        show.setTheatre(theatre);
        show.setScreen(screen);
        show.setShowDate(command.showDate());
        show.setStartTime(command.startTime());
        show.setEndTime(command.startTime().plusMinutes(movie.getDurationMinutes()));
        show.setBasePrice(command.basePrice());
        return showRepository.save(show);
    }

    public record CreateShowCommand(
            Long movieId,
            Long theatreId,
            Long screenId,
            LocalDate showDate,
            LocalTime startTime,
            BigDecimal basePrice
    ) {
    }
}
