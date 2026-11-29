package com.example.backend.catalog.service.impl;

import com.example.backend.catalog.dto.MilkTypeRequestDto;
import com.example.backend.catalog.model.CatalogType;
import com.example.backend.catalog.model.MilkType;
import com.example.backend.catalog.repository.MilkTypeRepository;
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
