package com.example.backend.services.impl.catalogs;

import com.example.backend.dtos.catalogs.MilkTypeRequestDto;
import com.example.backend.models.catalogs.MilkType;
import com.example.backend.repositories.catalogs.MilkTypeRepository;
import com.example.backend.services.catalogs.CatalogType;
import org.springframework.stereotype.Service;

@Service
public class MilkTypeCatalogServiceImpl extends AbstractCatalogService<MilkType, MilkTypeRequestDto> {

    public MilkTypeCatalogServiceImpl(MilkTypeRepository repository) {
        super(repository);
    }

    @Override
    public CatalogType getType() {
        return CatalogType.MILK_TYPES;
    }

    @Override
    protected MilkType newEntity() {
        return new MilkType();
    }

    @Override
    protected void applySpecificFields(MilkType entity, MilkTypeRequestDto request) {
        entity.setPlantBased(Boolean.TRUE.equals(request.plantBased()));
    }
}
