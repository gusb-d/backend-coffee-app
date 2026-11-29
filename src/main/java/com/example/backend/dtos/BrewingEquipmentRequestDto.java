package com.example.backend.dtos;

import com.example.backend.models.EquipmentStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/** Used for both create (POST) and full update (PUT). Files are uploaded with their own endpoint. */
public record BrewingEquipmentRequestDto(
        @NotBlank(message = "Name is required")
        @Size(max = 100, message = "Name must not exceed 100 characters")
        String name,

        @Size(max = 100, message = "Brand must not exceed 100 characters")
        String brand,

        @Size(max = 100, message = "Model must not exceed 100 characters")
        String model,

        @DecimalMin(value = "0.00", message = "Price must not be negative")
        @Digits(integer = 10, fraction = 2, message = "Price must have up to 10 integer digits and 2 decimals")
        BigDecimal price,

        @Pattern(regexp = "^[A-Z]{3}$", message = "Currency must be an ISO 4217 code, e.g. MXN or USD")
        String currency,

        @NotNull(message = "Status is required")
        EquipmentStatus status,

        @Size(max = 150, message = "Purchase origin must not exceed 150 characters")
        String purchaseOrigin
) {
}
