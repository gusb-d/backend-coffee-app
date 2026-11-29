package com.example.backend.controllers.admin;

import com.example.backend.controllers.ApiPaths;
import com.example.backend.dtos.catalogs.GrindSizeRequestDto;
import com.example.backend.dtos.catalogs.GrindSizeResponseDto;
import com.example.backend.mappers.CatalogMapper;
import com.example.backend.models.catalogs.GrindSize;
import com.example.backend.services.impl.catalogs.GrindSizeCatalogServiceImpl;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.ADMIN_CATALOGS + "/grind-sizes")
public class GrindSizeAdminController extends AbstractCatalogAdminController<GrindSize, GrindSizeRequestDto, GrindSizeResponseDto> {

    public GrindSizeAdminController(GrindSizeCatalogServiceImpl service, CatalogMapper mapper) {
        super(service, mapper::toResponseDto);
    }
}
