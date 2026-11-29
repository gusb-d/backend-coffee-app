package com.example.backend.catalog.dto;

public record MilkTypeResponseDto(
        Long id,
        String code,
        String name,
        String description,
        int sortOrder,
        boolean active,
        boolean plantBased
) {
}
