package com.example.backend.dtos.catalogs;

public record BrewMethodResponseDto(
        Long id,
        String code,
        String name,
        String description,
        int sortOrder,
        boolean active,
        String category
) {
}
