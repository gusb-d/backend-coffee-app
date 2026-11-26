package com.example.backend.dtos;

public record AuthResponseDto(
        String accessToken,
        String refreshToken,
        String tokenType,
        long expiresIn,
        UserResponseDto user
) {
}
