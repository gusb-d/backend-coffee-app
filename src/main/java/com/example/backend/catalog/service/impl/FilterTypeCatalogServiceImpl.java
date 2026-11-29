package com.example.backend.catalog.service.impl;

import com.example.backend.catalog.dto.FilterTypeRequestDto;
import com.example.backend.catalog.model.CatalogType;
import com.example.backend.catalog.model.FilterType;
import com.example.backend.catalog.repository.FilterTypeRepository;
import org.springframework.stereotype.Service;

@Service
public class FilterTypeCatalogServiceImpl extends AbstractCatalogService<FilterType, FilterTypeRequestDto> {

    public FilterTypeCatalogServiceImpl(FilterTypeRepository repository) {
        super(repository);
    }

    @Override
    public CatalogType getType() {
        return CatalogType.FILTER_TYPES;
    }

    @Override
    protected FilterType newEntity() {
        return new FilterType();
    }

    @Override
    protected void applySpecificFields(FilterType entity, FilterTypeRequestDto request) {
        // No catalog-specific fields
    }
}
