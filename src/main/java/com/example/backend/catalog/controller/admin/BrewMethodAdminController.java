package com.example.backend.catalog.controller.admin;

import com.example.backend.catalog.dto.BrewMethodRequestDto;
import com.example.backend.catalog.dto.BrewMethodResponseDto;
import com.example.backend.catalog.mapper.CatalogMapper;
import com.example.backend.catalog.model.BrewMethod;
import com.example.backend.catalog.service.impl.BrewMethodCatalogServiceImpl;
import com.example.backend.common.web.ApiPaths;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.ADMIN_CATALOGS + "/brew-methods")
public class BrewMethodAdminController extends AbstractCatalogAdminController<BrewMethod, BrewMethodRequestDto, BrewMethodResponseDto> {

    public BrewMethodAdminController(BrewMethodCatalogServiceImpl service, CatalogMapper mapper) {
        super(service, mapper::toResponseDto);
    }
}
