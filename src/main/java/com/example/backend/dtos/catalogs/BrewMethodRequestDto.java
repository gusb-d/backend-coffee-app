package com.example.backend.dtos.catalogs;

import com.example.backend.models.catalogs.BrewMethodCategory;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record BrewMethodRequestDto(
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

        @NotNull(message = "Category is required")
        BrewMethodCategory category
) implements CatalogRequest {
}
