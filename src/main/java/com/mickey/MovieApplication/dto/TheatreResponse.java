package com.mickey.MovieApplication.dto;

public record TheatreResponse(
        Long id,
        String theatreName,
        String location,
        Integer capacity,
        String screenType
) {
}
