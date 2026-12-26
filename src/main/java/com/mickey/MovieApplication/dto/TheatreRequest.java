package com.mickey.MovieApplication.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record TheatreRequest(

        @NotBlank
        @Size(max = 100)
        String theatreName,

        @NotBlank
        @Size(max = 100)
        String location,

        @NotNull
        @Positive
        Integer capacity,

        @NotBlank
        @Size(max = 50)
        String screenType

) {}
