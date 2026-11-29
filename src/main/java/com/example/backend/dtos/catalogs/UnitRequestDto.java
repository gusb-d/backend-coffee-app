package com.example.backend.dtos.catalogs;

import com.example.backend.models.catalogs.UnitType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record UnitRequestDto(
        @NotBlank(message = "Code is required")
        @Pattern(regexp = "^[A-Za-z][A-Za-z0-9_]{1,49}$",
                message = "Code must be 2-50 letters, digits or underscores and start with a letter")
        String code,

        @NotBlank(message = "Name is required")
        @Size(max = 100, message = "Name must not exceed 100 characters")
        String name,

        @Size(max = 500, message = "Description must not exceed 500 characters")
        String description,

        @Min(value = 0, message = "Sort order must be 0 or greater")
        Integer sortOrder,

        /** Defaults to true. */
        Boolean active,

        @NotBlank(message = "Symbol is required")
        @Size(max = 10, message = "Symbol must not exceed 10 characters")
        String symbol,

        @NotNull(message = "Unit type is required")
        UnitType unitType,

        @NotNull(message = "Factor to base is required")
        @DecimalMin(value = "0.000001", message = "Factor to base must be greater than 0")
        @Digits(integer = 8, fraction = 6, message = "Factor to base must have up to 8 integer digits and 6 decimals")
        BigDecimal factorToBase
) implements CatalogRequest {
}
