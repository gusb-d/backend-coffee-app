package com.example.backend.dtos.catalogs;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record GrindSizeRequestDto(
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

        @Size(max = 100, message = "Texture must not exceed 100 characters")
        String texture,

        @Positive(message = "Minimum microns must be greater than 0")
        Integer minMicrons,

        @Positive(message = "Maximum microns must be greater than 0")
        Integer maxMicrons
) implements CatalogRequest {
}
