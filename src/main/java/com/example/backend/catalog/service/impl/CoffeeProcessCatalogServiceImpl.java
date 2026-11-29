package com.example.backend.catalog.service.impl;

import com.example.backend.catalog.dto.CoffeeProcessRequestDto;
import com.example.backend.catalog.model.CatalogType;
import com.example.backend.catalog.model.CoffeeProcess;
import com.example.backend.catalog.repository.CoffeeProcessRepository;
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
