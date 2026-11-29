package com.example.backend.dtos.catalogs;

import com.example.backend.models.catalogs.EmotionValence;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record EmotionRequestDto(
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

        @NotBlank(message = "Acronym is required")
        @Pattern(regexp = "^[A-Za-z]{1,5}$", message = "Acronym must be 1 to 5 letters")
        String acronym,

        @Size(max = 16, message = "Emoji must not exceed 16 characters")
        String emoji,

        @Size(max = 50, message = "Icon key must not exceed 50 characters")
        @Pattern(regexp = "^[a-z0-9-]*$", message = "Icon key must use lowercase letters, digits and hyphens")
        String iconKey,

        @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "Color must be a hex value like #F5B700")
        String colorHex,

        @NotNull(message = "Valence is required")
        EmotionValence valence
) implements CatalogRequest {
}
