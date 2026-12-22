package com.mickey.MovieApplication.repository;


import com.mickey.MovieApplication.entity.Booking;
import com.mickey.MovieApplication.entity.enums.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByUserId(Long userId);
    List<Booking> findByShowId(Long showId);
    List<Booking> findByUserIdAndShowId(Long userId, Long showId);
    List<Booking> findByBookingStatus(BookingStatus status);
    boolean existsByShowId(Long showId);
}
