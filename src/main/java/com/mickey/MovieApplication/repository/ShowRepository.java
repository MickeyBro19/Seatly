package com.mickey.MovieApplication.repository;

import com.mickey.MovieApplication.dto.ShowResponse;
import com.mickey.MovieApplication.entity.Show;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ShowRepository extends JpaRepository<Show, Long> {
    List<Show> findByMovieTitleContainingIgnoreCase(String movieName);
    List<Show> findByTheatreTheatreNameContainingIgnoreCase(String theatreName);
    List<Show> findByMovieTitleContainingIgnoreCaseAndTheatreTheatreNameContainingIgnoreCase(
            String movieName, String theatreName
                                                                                            );
    boolean existsByTheatreIdAndShowtime(Long aLong, LocalDateTime localDateTime);

    boolean existsByTheatreId(Long id);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM Show s WHERE s.id = :showId")
    Optional<Show> findByIdForUpdate(@Param("showId") Long showId);

    boolean existsByTheatreIdAndShowtimeAndIdNot(
            Long theatreId,
            LocalDateTime showtime,
            Long showId
                                                );

    List<Show> id(Long id);
}