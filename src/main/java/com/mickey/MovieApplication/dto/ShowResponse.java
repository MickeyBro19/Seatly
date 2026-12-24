package com.mickey.MovieApplication.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ShowResponse(
        Long showId,
        LocalDateTime showTime,
        BigDecimal price,
        MovieResponse movieResponse,
        TheatreResponse theatreResponse
) {}