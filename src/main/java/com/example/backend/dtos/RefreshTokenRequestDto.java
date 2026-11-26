package com.example.backend.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RefreshTokenRequestDto(
        @NotBlank(message = "Refresh token is required")
        @Size(max = 8192, message = "Refresh token is too long")
        String refreshToken
) {
}
