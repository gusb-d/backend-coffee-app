package com.example.backend.dtos;

import java.math.BigDecimal;

public record BrewMethodResponseDto(
        String id,
        String name,
        String brand,
        String model,
        BigDecimal price,
        String currency,
        String status,
        String purchaseOrigin,
        FileInfoDto image,
        FileInfoDto invoice,
        FileInfoDto purchasePhoto,
        String createdAt,
        String updatedAt
) {
}
