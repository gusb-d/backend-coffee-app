package com.example.backend.controllers.admin;

import com.example.backend.controllers.ApiPaths;
import com.example.backend.dtos.catalogs.EmotionRequestDto;
import com.example.backend.dtos.catalogs.EmotionResponseDto;
import com.example.backend.mappers.CatalogMapper;
import com.example.backend.models.catalogs.Emotion;
import com.example.backend.services.impl.catalogs.EmotionCatalogServiceImpl;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.ADMIN_CATALOGS + "/emotions")
public class EmotionAdminController extends AbstractCatalogAdminController<Emotion, EmotionRequestDto, EmotionResponseDto> {

    public EmotionAdminController(EmotionCatalogServiceImpl service, CatalogMapper mapper) {
        super(service, mapper::toResponseDto);
    }
}
