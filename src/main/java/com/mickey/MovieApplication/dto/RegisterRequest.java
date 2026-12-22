package com.mickey.MovieApplication.dto;

public record RegisterRequest(
        String username,
        String email,
        String password
) {
}
