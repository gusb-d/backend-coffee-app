package com.example.backend.services.impl.catalogs;

import com.example.backend.dtos.catalogs.FilterTypeRequestDto;
import com.example.backend.models.catalogs.FilterType;
import com.example.backend.repositories.catalogs.FilterTypeRepository;
import com.example.backend.services.catalogs.CatalogType;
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
