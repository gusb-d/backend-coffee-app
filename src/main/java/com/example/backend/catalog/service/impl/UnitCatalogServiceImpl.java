package com.example.backend.catalog.service.impl;

import com.example.backend.catalog.dto.UnitRequestDto;
import com.example.backend.catalog.model.CatalogType;
import com.example.backend.catalog.model.Unit;
import com.example.backend.catalog.repository.UnitRepository;
import org.springframework.stereotype.Service;

@Service
public class UnitCatalogServiceImpl extends AbstractCatalogService<Unit, UnitRequestDto> {

    public UnitCatalogServiceImpl(UnitRepository repository) {
        super(repository);
    }

    @Override
    public CatalogType getType() {
        return CatalogType.UNITS;
    }

    @Override
    protected Unit newEntity() {
        return new Unit();
    }

    @Override
    protected void applySpecificFields(Unit entity, UnitRequestDto request) {
        entity.setSymbol(request.symbol().trim());
        entity.setUnitType(request.unitType());
        entity.setFactorToBase(request.factorToBase());
    }
}
