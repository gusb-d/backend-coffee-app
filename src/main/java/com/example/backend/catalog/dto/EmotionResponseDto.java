package com.example.backend.catalog.dto;

public record EmotionResponseDto(
        Long id,
        String code,
        String name,
        String description,
        int sortOrder,
        boolean active,
        String acronym,
        String emoji,
        String iconKey,
        String colorHex,
        String valence
) {
}
