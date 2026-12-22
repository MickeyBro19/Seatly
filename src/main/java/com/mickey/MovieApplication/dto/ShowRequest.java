package com.mickey.MovieApplication.dto;

import java.time.LocalDateTime;

public record ShowRequest(
        LocalDateTime showTime,
        Double price,
        Long movieId,
        Long theatreId
) {
}
