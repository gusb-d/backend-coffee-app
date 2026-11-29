package com.example.backend.services.catalogs;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;
import java.util.Optional;

/** Catalogs exposed by the API and the URL segment of each one. */
@Getter
@RequiredArgsConstructor
public enum CatalogType {
    BREW_METHODS("brew-methods"),
    GRIND_SIZES("grind-sizes"),
    UNITS("units"),
    ROAST_LEVELS("roast-levels"),
    COFFEE_PROCESSES("coffee-processes"),
    FILTER_TYPES("filter-types"),
    MILK_TYPES("milk-types"),
    EMOTIONS("emotions");

    private final String path;

    public static Optional<CatalogType> fromPath(String path) {
        return Arrays.stream(values())
                .filter(type -> type.path.equalsIgnoreCase(path))
                .findFirst();
    }
}
