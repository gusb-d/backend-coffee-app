package com.example.backend.catalog.controller.admin;

import com.example.backend.catalog.dto.RoastLevelRequestDto;
import com.example.backend.catalog.dto.RoastLevelResponseDto;
import com.example.backend.catalog.mapper.CatalogMapper;
import com.example.backend.catalog.model.RoastLevel;
import com.example.backend.catalog.service.impl.RoastLevelCatalogServiceImpl;
import com.example.backend.common.web.ApiPaths;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.ADMIN_CATALOGS + "/roast-levels")
public class RoastLevelAdminController extends AbstractCatalogAdminController<RoastLevel, RoastLevelRequestDto, RoastLevelResponseDto> {

    public RoastLevelAdminController(RoastLevelCatalogServiceImpl service, CatalogMapper mapper) {
        super(service, mapper::toResponseDto);
    }
}
