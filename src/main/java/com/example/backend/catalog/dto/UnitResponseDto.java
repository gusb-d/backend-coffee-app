package com.example.backend.catalog.dto;

import java.math.BigDecimal;

public record UnitResponseDto(
        Long id,
        String code,
        String name,
        String description,
        int sortOrder,
        boolean active,
        String symbol,
        String unitType,
        BigDecimal factorToBase
) {
}
