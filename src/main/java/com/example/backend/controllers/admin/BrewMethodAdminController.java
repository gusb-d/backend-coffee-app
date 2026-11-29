package com.example.backend.controllers.admin;

import com.example.backend.controllers.ApiPaths;
import com.example.backend.dtos.catalogs.BrewMethodRequestDto;
import com.example.backend.dtos.catalogs.BrewMethodResponseDto;
import com.example.backend.mappers.CatalogMapper;
import com.example.backend.models.catalogs.BrewMethod;
import com.example.backend.services.impl.catalogs.BrewMethodCatalogServiceImpl;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.ADMIN_CATALOGS + "/brew-methods")
public class BrewMethodAdminController extends AbstractCatalogAdminController<BrewMethod, BrewMethodRequestDto, BrewMethodResponseDto> {

    public BrewMethodAdminController(BrewMethodCatalogServiceImpl service, CatalogMapper mapper) {
        super(service, mapper::toResponseDto);
    }
}
