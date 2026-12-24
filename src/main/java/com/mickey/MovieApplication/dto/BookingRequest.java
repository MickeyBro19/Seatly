package com.mickey.MovieApplication.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

import java.util.List;

public record BookingRequest(

        @NotNull
        @Positive
        Long showId,

        @NotEmpty
        List<@NotBlank String> seatNumbers

) {}