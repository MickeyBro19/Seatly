package com.mickey.MovieApplication.dto;

import com.mickey.MovieApplication.entity.enums.Genre;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.Set;

public record MovieRequest(

        @NotBlank
        @Size(max = 200)
        String title,

        @Size(max = 2000)
        String description,

        @NotEmpty
        Set<Genre> genre,

        @NotBlank
        @Size(max = 100)
        String language,

        @NotNull
        @Positive
        Integer duration,

        @NotNull
        LocalDate releaseDate

) {}
