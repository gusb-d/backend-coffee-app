package com.example.backend.dtos.catalogs;

/** Fields every catalog request shares. Each catalog record adds its own fields. */
public interface CatalogRequest {

    String code();

    String name();

    String description();

    Integer sortOrder();

    Boolean active();
}
