package com.example.backend.services.impl.catalogs;

import com.example.backend.dtos.catalogs.CoffeeProcessRequestDto;
import com.example.backend.models.catalogs.CoffeeProcess;
import com.example.backend.repositories.catalogs.CoffeeProcessRepository;
import com.example.backend.services.catalogs.CatalogType;
import org.springframework.stereotype.Service;

@Service
public class CoffeeProcessCatalogServiceImpl extends AbstractCatalogService<CoffeeProcess, CoffeeProcessRequestDto> {

    public CoffeeProcessCatalogServiceImpl(CoffeeProcessRepository repository) {
        super(repository);
    }

    @Override
    public CatalogType getType() {
        return CatalogType.COFFEE_PROCESSES;
    }

    @Override
    protected CoffeeProcess newEntity() {
        return new CoffeeProcess();
    }

    @Override
    protected void applySpecificFields(CoffeeProcess entity, CoffeeProcessRequestDto request) {
        // No catalog-specific fields
    }
}
