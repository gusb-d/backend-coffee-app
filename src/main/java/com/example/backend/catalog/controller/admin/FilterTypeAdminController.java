package com.example.backend.catalog.controller.admin;

import com.example.backend.catalog.dto.FilterTypeRequestDto;
import com.example.backend.catalog.dto.FilterTypeResponseDto;
import com.example.backend.catalog.mapper.CatalogMapper;
import com.example.backend.catalog.model.FilterType;
import com.example.backend.catalog.service.impl.FilterTypeCatalogServiceImpl;
import com.example.backend.common.web.ApiPaths;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.ADMIN_CATALOGS + "/filter-types")
public class FilterTypeAdminController extends AbstractCatalogAdminController<FilterType, FilterTypeRequestDto, FilterTypeResponseDto> {

    public FilterTypeAdminController(FilterTypeCatalogServiceImpl service, CatalogMapper mapper) {
        super(service, mapper::toResponseDto);
    }
}
