package com.example.backend.dtos.catalogs;

public record RoastLevelResponseDto(
        Long id,
        String code,
        String name,
        String description,
        int sortOrder,
        boolean active
) {
}
