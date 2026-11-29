package com.example.backend.catalog.service;

import com.example.backend.catalog.dto.CatalogRequest;
import com.example.backend.catalog.model.CatalogEntity;
import com.example.backend.catalog.model.CatalogType;

import java.util.List;

/** Operations available on every catalog. Reads are public (active only); writes are for admins. */
public interface CatalogService<E extends CatalogEntity, Q extends CatalogRequest> {

    CatalogType getType();

    /** Active values ordered by sort order, for regular users. */
    List<E> findActive();

    /** Every value, including inactive ones, for admins. */
    List<E> findAll();

    /** @throws com.example.backend.common.exception.ResourceNotFoundException when it does not exist */
    E findById(Long id);

    /** @throws com.example.backend.common.exception.ConflictException when the code is already used */
    E create(Q request);

    E update(Long id, Q request);

    /** Catalog values are never deleted, only deactivated, so existing records keep their references. */
    E setActive(Long id, boolean active);
}
