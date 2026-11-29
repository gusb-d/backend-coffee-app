package com.example.backend.services.impl.catalogs;

import com.example.backend.dtos.catalogs.RoastLevelRequestDto;
import com.example.backend.models.catalogs.RoastLevel;
import com.example.backend.repositories.catalogs.RoastLevelRepository;
import com.example.backend.services.catalogs.CatalogType;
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
