package com.example.backend.services.impl.catalogs;

import com.example.backend.dtos.catalogs.GrindSizeRequestDto;
import com.example.backend.exceptions.ValidationException;
import com.example.backend.models.catalogs.GrindSize;
import com.example.backend.repositories.catalogs.GrindSizeRepository;
import com.example.backend.services.catalogs.CatalogType;
import java.util.Map;
import org.springframework.stereotype.Service;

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
