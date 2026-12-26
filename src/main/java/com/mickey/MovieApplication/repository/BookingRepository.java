package com.mickey.MovieApplication.repository;

import com.mickey.MovieApplication.entity.Booking;
import com.mickey.MovieApplication.entity.enums.BookingStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByUserId(Long userId);

    List<Booking> findByShowId(Long showId);

    List<Booking> findByUserIdAndShowId(Long userId, Long showId);

    List<Booking> findByBookingStatus(BookingStatus status);

    Optional<Booking> findByIdAndUserId(Long bookingId, Long userId);

    boolean existsByShowId(Long showId);

    boolean existsByShow_Theatre_Id(Long theatreId);

    boolean existsByShow_Movie_Id(Long movieId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM Booking b WHERE b.id = :bookingId")
    Optional<Booking> findByIdForUpdate(@Param("bookingId") Long bookingId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT b FROM Booking b
        WHERE b.id = :bookingId AND b.user.id = :userId
    """)
    Optional<Booking> findByIdAndUserIdForUpdate(
            @Param("bookingId") Long bookingId,
            @Param("userId") Long userId
    );

    @Query("""
        SELECT b FROM Booking b
        WHERE b.show.id = :showId
          AND (
              b.bookingStatus = :confirmed
              OR (
                  b.bookingStatus = :pending
                  AND b.bookingTime > :pendingSince
              )
          )
    """)
    List<Booking> findActiveBookings(
            @Param("showId") Long showId,
            @Param("confirmed") BookingStatus confirmed,
            @Param("pending") BookingStatus pending,
            @Param("pendingSince") LocalDateTime pendingSince
    );

    @Modifying
    @Query("""
        UPDATE Booking b
        SET b.bookingStatus = :expired
        WHERE b.bookingStatus = :pending
          AND b.bookingTime <= :pendingBefore
    """)
    int expirePendingBookings(
            @Param("pending") BookingStatus pending,
            @Param("expired") BookingStatus expired,
            @Param("pendingBefore") LocalDateTime pendingBefore
    );
}
