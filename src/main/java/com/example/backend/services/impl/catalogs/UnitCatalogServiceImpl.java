package com.example.backend.services.impl.catalogs;

import com.example.backend.dtos.catalogs.UnitRequestDto;
import com.example.backend.models.catalogs.Unit;
import com.example.backend.repositories.catalogs.UnitRepository;
import com.example.backend.services.catalogs.CatalogType;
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
