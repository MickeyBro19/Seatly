package com.mickey.MovieApplication.dto;

import com.mickey.MovieApplication.entity.enums.Role;

public record RegisterResponse(
        Long id,
        String username,
        String email,
        Role role
) {
}
