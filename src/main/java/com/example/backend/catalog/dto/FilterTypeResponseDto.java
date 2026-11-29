package com.example.backend.catalog.dto;

public record FilterTypeResponseDto(
        Long id,
        String code,
        String name,
        String description,
        int sortOrder,
        boolean active
) {
}
