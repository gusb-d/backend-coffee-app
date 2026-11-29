package com.example.backend.catalog.controller.admin;

import com.example.backend.catalog.dto.UnitRequestDto;
import com.example.backend.catalog.dto.UnitResponseDto;
import com.example.backend.catalog.mapper.CatalogMapper;
import com.example.backend.catalog.model.Unit;
import com.example.backend.catalog.service.impl.UnitCatalogServiceImpl;
import com.example.backend.common.web.ApiPaths;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.ADMIN_CATALOGS + "/units")
public class UnitAdminController extends AbstractCatalogAdminController<Unit, UnitRequestDto, UnitResponseDto> {

    public UnitAdminController(UnitCatalogServiceImpl service, CatalogMapper mapper) {
        super(service, mapper::toResponseDto);
    }
}
