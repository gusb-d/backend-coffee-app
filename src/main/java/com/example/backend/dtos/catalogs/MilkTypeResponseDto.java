package com.example.backend.dtos.catalogs;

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
