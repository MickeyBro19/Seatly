package com.mickey.MovieApplication.dto;

import java.util.List;

public record BookingRequest(
        Long showId,
        List<String> seatNumbers) {
}
