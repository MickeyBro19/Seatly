package com.mickey.MovieApplication.dto;

import com.mickey.MovieApplication.entity.Movie;
import com.mickey.MovieApplication.entity.Theatre;

import java.time.LocalDateTime;

public record ShowResponse(
        Long showId,
        LocalDateTime showTime,
        Double price,
        MovieResponse movieResponse,
        TheatreResponse theatreResponse

) {
}
