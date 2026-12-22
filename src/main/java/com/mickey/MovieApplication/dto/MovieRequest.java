package com.mickey.MovieApplication.dto;

import com.mickey.MovieApplication.entity.enums.Genre;

import java.time.LocalDate;
import java.util.Set;

public record MovieRequest(
        String title,
        String description,
        Set<Genre> genre,
        String language,
        Integer duration,
        LocalDate releaseDate
) {
}
