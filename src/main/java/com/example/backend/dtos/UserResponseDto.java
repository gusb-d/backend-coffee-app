package com.example.backend.dtos;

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
