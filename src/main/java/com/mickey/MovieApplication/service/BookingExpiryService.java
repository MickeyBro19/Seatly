package com.mickey.MovieApplication.service;

import com.mickey.MovieApplication.entity.enums.BookingStatus;
import com.mickey.MovieApplication.repository.BookingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class BookingExpiryService {

    private static final long HOLD_MINUTES = 10;

    private final BookingRepository bookingRepository;

    @Transactional
    @Scheduled(fixedDelay = 30_000)
    public void expirePendingBookings() {
        bookingRepository.expirePendingBookings(
                BookingStatus.PENDING,
                BookingStatus.EXPIRED,
                LocalDateTime.now().minusMinutes(HOLD_MINUTES)
        );
    }
}
