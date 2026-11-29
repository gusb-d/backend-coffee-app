package com.example.backend.controllers.admin;

import com.example.backend.controllers.ApiPaths;
import com.example.backend.dtos.catalogs.MilkTypeRequestDto;
import com.example.backend.dtos.catalogs.MilkTypeResponseDto;
import com.example.backend.mappers.CatalogMapper;
import com.example.backend.models.catalogs.MilkType;
import com.example.backend.services.impl.catalogs.MilkTypeCatalogServiceImpl;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.ADMIN_CATALOGS + "/milk-types")
public class MilkTypeAdminController extends AbstractCatalogAdminController<MilkType, MilkTypeRequestDto, MilkTypeResponseDto> {

    public MilkTypeAdminController(MilkTypeCatalogServiceImpl service, CatalogMapper mapper) {
        super(service, mapper::toResponseDto);
    }
}
