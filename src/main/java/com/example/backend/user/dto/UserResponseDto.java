package com.example.backend.user.dto;

public record UserResponseDto(
        String id,
        String email,
        String fullName,
        String avatarUrl,
        String role,
        String lastLoginAt,
        String createdAt
) {
}
