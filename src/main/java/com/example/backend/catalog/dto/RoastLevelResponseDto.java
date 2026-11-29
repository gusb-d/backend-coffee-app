package com.example.backend.catalog.dto;

public record RoastLevelResponseDto(
        Long id,
        String code,
        String name,
        String description,
        int sortOrder,
        boolean active
) {
}
