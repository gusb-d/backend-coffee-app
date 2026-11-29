package com.example.backend.catalog.service.impl;

import com.example.backend.catalog.dto.CatalogRequest;
import com.example.backend.catalog.model.CatalogEntity;
import com.example.backend.catalog.repository.CatalogRepository;
import com.example.backend.catalog.service.CatalogService;
import com.example.backend.common.exception.ConflictException;
import com.example.backend.common.exception.ResourceNotFoundException;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

/**
 * Shared CRUD logic for catalogs. Each catalog only defines how to create its entity
 * and how to copy its specific fields.
 */
public abstract class AbstractCatalogService<E extends CatalogEntity, Q extends CatalogRequest>
        implements CatalogService<E, Q> {

    private final CatalogRepository<E> repository;

    protected AbstractCatalogService(CatalogRepository<E> repository) {
        this.repository = repository;
    }

    protected abstract E newEntity();

    protected abstract void applySpecificFields(E entity, Q request);

    @Override
    @Transactional(readOnly = true)
    public List<E> findActive() {
        return repository.findAllByActiveTrueOrderBySortOrderAscNameAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<E> findAll() {
        return repository.findAllByOrderBySortOrderAscNameAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public E findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Catalog value not found"));
    }

    @Override
    @Transactional
    public E create(Q request) {
        String code = normalizeCode(request.code());
        if (repository.existsByCodeIgnoreCase(code)) {
            throw new ConflictException("Code '" + code + "' already exists in this catalog");
        }
        E entity = newEntity();
        applyCommonFields(entity, request, code);
        applySpecificFields(entity, request);
        return repository.save(entity);
    }

    @Override
    @Transactional
    public E update(Long id, Q request) {
        E entity = findById(id);
        String code = normalizeCode(request.code());
        if (repository.existsByCodeIgnoreCaseAndIdNot(code, id)) {
            throw new ConflictException("Code '" + code + "' already exists in this catalog");
        }
        applyCommonFields(entity, request, code);
        applySpecificFields(entity, request);
        return entity;
    }

    @Override
    @Transactional
    public E setActive(Long id, boolean active) {
        E entity = findById(id);
        entity.setActive(active);
        return entity;
    }

    private static <E extends CatalogEntity> void applyCommonFields(E entity, CatalogRequest request, String code) {
        entity.setCode(code);
        entity.setName(request.name().trim());
        entity.setDescription(trimToNull(request.description()));
        entity.setSortOrder(request.sortOrder() == null ? 0 : request.sortOrder());
        entity.setActive(request.active() == null || request.active());
    }

    /** Codes are stored in upper case: "pour_over" and "POUR_OVER" are the same value. */
    private static String normalizeCode(String code) {
        return code.trim().toUpperCase(Locale.ROOT);
    }

    protected static String trimToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
