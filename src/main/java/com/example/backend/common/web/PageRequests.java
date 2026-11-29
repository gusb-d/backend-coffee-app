package com.example.backend.common.web;

import com.example.backend.common.exception.ValidationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** Builds a validated PageRequest from "page", "size" and "sort=field,direction" query parameters. */
public final class PageRequests {

    public static final int MAX_PAGE_SIZE = 100;

    private PageRequests() {
    }

    public static PageRequest of(int page, int size, String sort, Set<String> sortableFields) {
        if (page < 0) {
            throw new ValidationException("Validation failed", Map.of("page", "Page must be 0 or greater"));
        }
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new ValidationException("Validation failed",
                    Map.of("size", "Size must be between 1 and " + MAX_PAGE_SIZE));
        }
        return PageRequest.of(page, size, parseSort(sort, sortableFields));
    }

    private static Sort parseSort(String sort, Set<String> sortableFields) {
        String[] parts = sort.split(",");
        String field = parts[0].trim();
        if (!sortableFields.contains(field)) {
            throw new ValidationException("Validation failed",
                    Map.of("sort", "Sortable fields: " + String.join(", ", sortableFields.stream().sorted().toList())));
        }
        String direction = parts.length > 1 ? parts[1].trim().toLowerCase(Locale.ROOT) : "asc";
        return switch (direction) {
            case "asc" -> Sort.by(field).ascending();
            case "desc" -> Sort.by(field).descending();
            default -> throw new ValidationException("Validation failed",
                    Map.of("sort", "Direction must be 'asc' or 'desc'"));
        };
    }
}
