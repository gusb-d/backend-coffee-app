package com.example.backend.catalog.dto;

public record GrindSizeResponseDto(
        Long id,
        String code,
        String name,
        String description,
        int sortOrder,
        boolean active,
        String texture,
        Integer minMicrons,
        Integer maxMicrons
) {
}
