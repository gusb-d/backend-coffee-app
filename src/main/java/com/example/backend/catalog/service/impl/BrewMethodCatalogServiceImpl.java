package com.example.backend.catalog.service.impl;

import com.example.backend.catalog.dto.BrewMethodRequestDto;
import com.example.backend.catalog.model.BrewMethod;
import com.example.backend.catalog.model.CatalogType;
import com.example.backend.catalog.repository.BrewMethodRepository;
import org.springframework.stereotype.Service;

@Service
public class BrewMethodCatalogServiceImpl extends AbstractCatalogService<BrewMethod, BrewMethodRequestDto> {

    public BrewMethodCatalogServiceImpl(BrewMethodRepository repository) {
        super(repository);
    }

    @Override
    public CatalogType getType() {
        return CatalogType.BREW_METHODS;
    }

    @Override
    protected BrewMethod newEntity() {
        return new BrewMethod();
    }

    @Override
    protected void applySpecificFields(BrewMethod entity, BrewMethodRequestDto request) {
        entity.setCategory(request.category());
    }
}
