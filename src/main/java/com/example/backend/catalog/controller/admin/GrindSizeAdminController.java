package com.example.backend.catalog.controller.admin;

import com.example.backend.catalog.dto.GrindSizeRequestDto;
import com.example.backend.catalog.dto.GrindSizeResponseDto;
import com.example.backend.catalog.mapper.CatalogMapper;
import com.example.backend.catalog.model.GrindSize;
import com.example.backend.catalog.service.impl.GrindSizeCatalogServiceImpl;
import com.example.backend.common.web.ApiPaths;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.ADMIN_CATALOGS + "/grind-sizes")
public class GrindSizeAdminController extends AbstractCatalogAdminController<GrindSize, GrindSizeRequestDto, GrindSizeResponseDto> {

    public GrindSizeAdminController(GrindSizeCatalogServiceImpl service, CatalogMapper mapper) {
        super(service, mapper::toResponseDto);
    }
}
