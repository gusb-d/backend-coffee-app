package com.example.backend.catalog.controller.admin;

import com.example.backend.catalog.dto.EmotionRequestDto;
import com.example.backend.catalog.dto.EmotionResponseDto;
import com.example.backend.catalog.mapper.CatalogMapper;
import com.example.backend.catalog.model.Emotion;
import com.example.backend.catalog.service.impl.EmotionCatalogServiceImpl;
import com.example.backend.common.web.ApiPaths;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.ADMIN_CATALOGS + "/emotions")
public class EmotionAdminController extends AbstractCatalogAdminController<Emotion, EmotionRequestDto, EmotionResponseDto> {

    public EmotionAdminController(EmotionCatalogServiceImpl service, CatalogMapper mapper) {
        super(service, mapper::toResponseDto);
    }
}
