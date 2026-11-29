package com.example.backend.catalog.service.impl;

import com.example.backend.catalog.dto.RoastLevelRequestDto;
import com.example.backend.catalog.model.CatalogType;
import com.example.backend.catalog.model.RoastLevel;
import com.example.backend.catalog.repository.RoastLevelRepository;
import org.springframework.stereotype.Service;

@Service
public class RoastLevelCatalogServiceImpl extends AbstractCatalogService<RoastLevel, RoastLevelRequestDto> {

    public RoastLevelCatalogServiceImpl(RoastLevelRepository repository) {
        super(repository);
    }

    @Override
    public CatalogType getType() {
        return CatalogType.ROAST_LEVELS;
    }

    @Override
    protected RoastLevel newEntity() {
        return new RoastLevel();
    }

    @Override
    protected void applySpecificFields(RoastLevel entity, RoastLevelRequestDto request) {
        // No catalog-specific fields
    }
}
