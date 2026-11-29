package com.example.backend.controllers.admin;

import com.example.backend.controllers.ApiPaths;
import com.example.backend.dtos.catalogs.FilterTypeRequestDto;
import com.example.backend.dtos.catalogs.FilterTypeResponseDto;
import com.example.backend.mappers.CatalogMapper;
import com.example.backend.models.catalogs.FilterType;
import com.example.backend.services.impl.catalogs.FilterTypeCatalogServiceImpl;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.ADMIN_CATALOGS + "/filter-types")
public class FilterTypeAdminController extends AbstractCatalogAdminController<FilterType, FilterTypeRequestDto, FilterTypeResponseDto> {

    public FilterTypeAdminController(FilterTypeCatalogServiceImpl service, CatalogMapper mapper) {
        super(service, mapper::toResponseDto);
    }
}
