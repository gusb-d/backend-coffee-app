package com.example.backend.dtos.catalogs;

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
