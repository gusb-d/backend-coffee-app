package com.example.backend.dtos.catalogs;

public record FilterTypeResponseDto(
        Long id,
        String code,
        String name,
        String description,
        int sortOrder,
        boolean active
) {
}
