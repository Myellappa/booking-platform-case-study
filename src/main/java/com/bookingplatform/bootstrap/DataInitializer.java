package com.bookingplatform.bootstrap;

import com.bookingplatform.movie.Movie;
import com.bookingplatform.movie.MovieRepository;
import com.bookingplatform.show.ShowService;
import com.bookingplatform.theatre.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Component
public class DataInitializer implements CommandLineRunner {

    private final MovieRepository movieRepository;
    private final TheatreRepository theatreRepository;
    private final ScreenRepository screenRepository;
    private final SeatRepository seatRepository;
    private final ShowService showService;

    public DataInitializer(
            MovieRepository movieRepository,
            TheatreRepository theatreRepository,
            ScreenRepository screenRepository,
            SeatRepository seatRepository,
            ShowService showService
    ) {
        this.movieRepository = movieRepository;
        this.theatreRepository = theatreRepository;
        this.screenRepository = screenRepository;
        this.seatRepository = seatRepository;
        this.showService = showService;
    }

    @Override
    public void run(String... args) {
        Movie kalki = movieRepository.save(new Movie("Kalki 2898 AD", "Telugu", "Sci-Fi", 180, LocalDate.of(2024, 6, 27)));
        Movie vikram = movieRepository.save(new Movie("Vikram", "Tamil", "Action", 174, LocalDate.of(2022, 6, 3)));

        Theatre pvr = theatreRepository.save(new Theatre("PVR Nexus Mall", "Hyderabad", "Kukatpally, Hyderabad", "PVR Cinemas"));
        Theatre inox = theatreRepository.save(new Theatre("INOX GVK One", "Hyderabad", "Banjara Hills, Hyderabad", "INOX Leisure"));

        Screen pvrScreen = screenRepository.save(new Screen(pvr, "Screen 1"));
        Screen inoxScreen = screenRepository.save(new Screen(inox, "Audi 2"));

        createSeats(pvrScreen);
        createSeats(inoxScreen);

        LocalDate today = LocalDate.now();
        showService.create(new ShowService.CreateShowCommand(kalki.getId(), pvr.getId(), pvrScreen.getId(), today, LocalTime.of(14, 30), new BigDecimal("250.00")));
        showService.create(new ShowService.CreateShowCommand(kalki.getId(), inox.getId(), inoxScreen.getId(), today, LocalTime.of(18, 45), new BigDecimal("300.00")));
        showService.create(new ShowService.CreateShowCommand(vikram.getId(), pvr.getId(), pvrScreen.getId(), today, LocalTime.of(11, 0), new BigDecimal("220.00")));
    }

    private void createSeats(Screen screen) {
        for (String row : new String[]{"A", "B", "C"}) {
            for (int number = 1; number <= 10; number++) {
                String type = "A".equals(row) ? "PREMIUM" : "REGULAR";
                seatRepository.save(new Seat(screen, row, number, type));
            }
        }
    }
}
