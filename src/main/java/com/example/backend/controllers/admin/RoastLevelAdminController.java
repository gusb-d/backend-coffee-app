package com.example.backend.controllers.admin;

import com.example.backend.controllers.ApiPaths;
import com.example.backend.dtos.catalogs.RoastLevelRequestDto;
import com.example.backend.dtos.catalogs.RoastLevelResponseDto;
import com.example.backend.mappers.CatalogMapper;
import com.example.backend.models.catalogs.RoastLevel;
import com.example.backend.services.impl.catalogs.RoastLevelCatalogServiceImpl;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.ADMIN_CATALOGS + "/roast-levels")
public class RoastLevelAdminController extends AbstractCatalogAdminController<RoastLevel, RoastLevelRequestDto, RoastLevelResponseDto> {

    public RoastLevelAdminController(RoastLevelCatalogServiceImpl service, CatalogMapper mapper) {
        super(service, mapper::toResponseDto);
    }
}
