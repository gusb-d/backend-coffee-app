package com.example.backend.controllers.admin;

import com.example.backend.controllers.ApiPaths;
import com.example.backend.dtos.catalogs.UnitRequestDto;
import com.example.backend.dtos.catalogs.UnitResponseDto;
import com.example.backend.mappers.CatalogMapper;
import com.example.backend.models.catalogs.Unit;
import com.example.backend.services.impl.catalogs.UnitCatalogServiceImpl;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.ADMIN_CATALOGS + "/units")
public class UnitAdminController extends AbstractCatalogAdminController<Unit, UnitRequestDto, UnitResponseDto> {

    public UnitAdminController(UnitCatalogServiceImpl service, CatalogMapper mapper) {
        super(service, mapper::toResponseDto);
    }
}
