package com.mickey.MovieApplication.dto;

import com.mickey.MovieApplication.entity.enums.BookingStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record BookingResponse(
        Long id,
        Integer numberOfSeats,
        BigDecimal totalPrice,
        LocalDateTime bookingTime,
        List<String> seatNumbers,
        BookingStatus bookingStatus,
        Long userId,
        ShowResponse show
) {}