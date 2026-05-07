package com.bookingplatform.show;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface ShowRepository extends JpaRepository<MovieShow, Long> {

    @Query("""
            select s from MovieShow s
            join fetch s.movie
            join fetch s.theatre
            join fetch s.screen
            where s.movie.id = :movieId
              and lower(s.theatre.city) = lower(:city)
              and s.showDate = :date
              and s.status = com.bookingplatform.show.ShowStatus.SCHEDULED
            order by s.theatre.name, s.startTime
            """)
    List<MovieShow> search(Long movieId, String city, LocalDate date);
}
