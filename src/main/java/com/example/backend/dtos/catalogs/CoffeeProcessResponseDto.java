package com.example.backend.dtos.catalogs;

public record CoffeeProcessResponseDto(
        Long id,
        String code,
        String name,
        String description,
        int sortOrder,
        boolean active
) {
}
