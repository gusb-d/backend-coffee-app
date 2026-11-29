package com.example.backend.catalog.service.impl;

import com.example.backend.catalog.dto.GrindSizeRequestDto;
import com.example.backend.catalog.model.CatalogType;
import com.example.backend.catalog.model.GrindSize;
import com.example.backend.catalog.repository.GrindSizeRepository;
import com.example.backend.common.exception.ValidationException;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class GrindSizeCatalogServiceImpl extends AbstractCatalogService<GrindSize, GrindSizeRequestDto> {

    public GrindSizeCatalogServiceImpl(GrindSizeRepository repository) {
        super(repository);
    }

    @Override
    public CatalogType getType() {
        return CatalogType.GRIND_SIZES;
    }

    @Override
    protected GrindSize newEntity() {
        return new GrindSize();
    }

    @Override
    protected void applySpecificFields(GrindSize entity, GrindSizeRequestDto request) {
        if (request.minMicrons() != null && request.maxMicrons() != null && request.maxMicrons() < request.minMicrons()) {
            throw new ValidationException("Validation failed",
                    Map.of("maxMicrons", "Maximum microns must be greater than or equal to minimum microns"));
        }
        entity.setTexture(trimToNull(request.texture()));
        entity.setMinMicrons(request.minMicrons());
        entity.setMaxMicrons(request.maxMicrons());
    }
}
