package com.example.backend.services.impl.catalogs;

import com.example.backend.dtos.catalogs.BrewMethodRequestDto;
import com.example.backend.models.catalogs.BrewMethod;
import com.example.backend.repositories.catalogs.BrewMethodRepository;
import com.example.backend.services.catalogs.CatalogType;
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
