package com.mickey.MovieApplication.repository;

import com.mickey.MovieApplication.dto.ShowResponse;
import com.mickey.MovieApplication.entity.Show;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ShowRepository extends JpaRepository<Show, Long> {
    List<Show> findByMovieTitleContainingIgnoreCase(String movieName);
    List<Show> findByTheatreTheatreNameContainingIgnoreCase(String theatreName);
    List<Show> findByMovieTitleContainingIgnoreCaseAndTheatreTheatreNameContainingIgnoreCase(
            String movieName, String theatreName
                                                                                            );
    boolean existsByTheatreIdAndShowtime(Long aLong, LocalDateTime localDateTime);

    boolean existsByTheatreId(Long id);
}