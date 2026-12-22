package com.mickey.MovieApplication.dto;

public record TheatreRequest(
        String theatreName,
        String location,
        Integer capacity,
        String screenType
) {
}
