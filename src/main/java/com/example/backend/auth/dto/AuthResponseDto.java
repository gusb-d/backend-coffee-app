package com.example.backend.auth.dto;

import com.example.backend.user.dto.UserResponseDto;

public record AuthResponseDto(
        String accessToken,
        String refreshToken,
        String tokenType,
        long expiresIn,
        UserResponseDto user
) {
}
