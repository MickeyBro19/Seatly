package com.mickey.MovieApplication.dto;

import com.mickey.MovieApplication.entity.enums.Role;

public record LoginResponse(
        String token,
        String username,
        Role role
) {
}
