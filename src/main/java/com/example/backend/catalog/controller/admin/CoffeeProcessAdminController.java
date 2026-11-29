package com.example.backend.catalog.controller.admin;

import com.example.backend.catalog.dto.CoffeeProcessRequestDto;
import com.example.backend.catalog.dto.CoffeeProcessResponseDto;
import com.example.backend.catalog.mapper.CatalogMapper;
import com.example.backend.catalog.model.CoffeeProcess;
import com.example.backend.catalog.service.impl.CoffeeProcessCatalogServiceImpl;
import com.example.backend.common.web.ApiPaths;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.ADMIN_CATALOGS + "/coffee-processes")
public class CoffeeProcessAdminController extends AbstractCatalogAdminController<CoffeeProcess, CoffeeProcessRequestDto, CoffeeProcessResponseDto> {

    public CoffeeProcessAdminController(CoffeeProcessCatalogServiceImpl service, CatalogMapper mapper) {
        super(service, mapper::toResponseDto);
    }
}
