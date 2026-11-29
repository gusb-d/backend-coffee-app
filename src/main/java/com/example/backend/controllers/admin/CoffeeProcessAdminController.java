package com.example.backend.controllers.admin;

import com.example.backend.controllers.ApiPaths;
import com.example.backend.dtos.catalogs.CoffeeProcessRequestDto;
import com.example.backend.dtos.catalogs.CoffeeProcessResponseDto;
import com.example.backend.mappers.CatalogMapper;
import com.example.backend.models.catalogs.CoffeeProcess;
import com.example.backend.services.impl.catalogs.CoffeeProcessCatalogServiceImpl;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.ADMIN_CATALOGS + "/coffee-processes")
public class CoffeeProcessAdminController extends AbstractCatalogAdminController<CoffeeProcess, CoffeeProcessRequestDto, CoffeeProcessResponseDto> {

    public CoffeeProcessAdminController(CoffeeProcessCatalogServiceImpl service, CatalogMapper mapper) {
        super(service, mapper::toResponseDto);
    }
}
