package com.example.backend.catalog.dto;

public record CoffeeProcessResponseDto(
        Long id,
        String code,
        String name,
        String description,
        int sortOrder,
        boolean active
) {
}
