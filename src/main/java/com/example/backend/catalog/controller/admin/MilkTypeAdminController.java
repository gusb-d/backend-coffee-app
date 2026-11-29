package com.example.backend.catalog.controller.admin;

import com.example.backend.catalog.dto.MilkTypeRequestDto;
import com.example.backend.catalog.dto.MilkTypeResponseDto;
import com.example.backend.catalog.mapper.CatalogMapper;
import com.example.backend.catalog.model.MilkType;
import com.example.backend.catalog.service.impl.MilkTypeCatalogServiceImpl;
import com.example.backend.common.web.ApiPaths;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.ADMIN_CATALOGS + "/milk-types")
public class MilkTypeAdminController extends AbstractCatalogAdminController<MilkType, MilkTypeRequestDto, MilkTypeResponseDto> {

    public MilkTypeAdminController(MilkTypeCatalogServiceImpl service, CatalogMapper mapper) {
        super(service, mapper::toResponseDto);
    }
}
