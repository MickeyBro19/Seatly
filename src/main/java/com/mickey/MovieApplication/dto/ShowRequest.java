package com.mickey.MovieApplication.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ShowRequest(

        @NotNull
        LocalDateTime showTime,

        @NotNull
        @DecimalMin("0.01")
        BigDecimal price,

        @NotNull
        @Positive
        Long movieId,

        @NotNull
        @Positive
        Long theatreId

) {}