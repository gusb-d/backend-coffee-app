package com.example.backend.catalog.dto;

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
