package com.example.backend.catalog.controller;

import com.example.backend.catalog.dto.CatalogsResponseDto;
import com.example.backend.catalog.mapper.CatalogMapper;
import com.example.backend.catalog.model.CatalogType;
import com.example.backend.catalog.service.impl.BrewMethodCatalogServiceImpl;
import com.example.backend.catalog.service.impl.CoffeeProcessCatalogServiceImpl;
import com.example.backend.catalog.service.impl.EmotionCatalogServiceImpl;
import com.example.backend.catalog.service.impl.FilterTypeCatalogServiceImpl;
import com.example.backend.catalog.service.impl.GrindSizeCatalogServiceImpl;
import com.example.backend.catalog.service.impl.MilkTypeCatalogServiceImpl;
import com.example.backend.catalog.service.impl.RoastLevelCatalogServiceImpl;
import com.example.backend.catalog.service.impl.UnitCatalogServiceImpl;
import com.example.backend.common.exception.ValidationException;
import com.example.backend.common.web.ApiPaths;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Read-only catalogs for every authenticated user: only active values, ordered by sort_order.
 * Responses carry an ETag (see WebConfig) and a short private cache.
 */
@RestController
@RequestMapping(ApiPaths.CATALOGS)
@RequiredArgsConstructor
public class CatalogController {

    private static final CacheControl CACHE_CONTROL = CacheControl.maxAge(Duration.ofMinutes(5)).cachePrivate();

    private final BrewMethodCatalogServiceImpl brewMethodsService;
    private final GrindSizeCatalogServiceImpl grindSizesService;
    private final UnitCatalogServiceImpl unitsService;
    private final RoastLevelCatalogServiceImpl roastLevelsService;
    private final CoffeeProcessCatalogServiceImpl coffeeProcessesService;
    private final FilterTypeCatalogServiceImpl filterTypesService;
    private final MilkTypeCatalogServiceImpl milkTypesService;
    private final EmotionCatalogServiceImpl emotionsService;
    private final CatalogMapper catalogMapper;

    @GetMapping
    public ResponseEntity<CatalogsResponseDto> findAll() {
        CatalogsResponseDto catalogs = new CatalogsResponseDto(
                brewMethodsService.findActive().stream().map(catalogMapper::toResponseDto).toList(),
                grindSizesService.findActive().stream().map(catalogMapper::toResponseDto).toList(),
                unitsService.findActive().stream().map(catalogMapper::toResponseDto).toList(),
                roastLevelsService.findActive().stream().map(catalogMapper::toResponseDto).toList(),
                coffeeProcessesService.findActive().stream().map(catalogMapper::toResponseDto).toList(),
                filterTypesService.findActive().stream().map(catalogMapper::toResponseDto).toList(),
                milkTypesService.findActive().stream().map(catalogMapper::toResponseDto).toList(),
                emotionsService.findActive().stream().map(catalogMapper::toResponseDto).toList());
        return ResponseEntity.ok().cacheControl(CACHE_CONTROL).body(catalogs);
    }

    /** GET /api/v1/catalogs/grind-sizes */
    @GetMapping("/{catalog}")
    public ResponseEntity<List<?>> findByType(@PathVariable("catalog") String catalog) {
        CatalogType type = CatalogType.fromPath(catalog).orElseThrow(() -> new ValidationException(
                "Validation failed", Map.of("catalog", "Allowed values: " + allowedPaths())));

        List<?> items = switch (type) {
            case BREW_METHODS -> brewMethodsService.findActive().stream().map(catalogMapper::toResponseDto).toList();
            case GRIND_SIZES -> grindSizesService.findActive().stream().map(catalogMapper::toResponseDto).toList();
            case UNITS -> unitsService.findActive().stream().map(catalogMapper::toResponseDto).toList();
            case ROAST_LEVELS -> roastLevelsService.findActive().stream().map(catalogMapper::toResponseDto).toList();
            case COFFEE_PROCESSES -> coffeeProcessesService.findActive().stream().map(catalogMapper::toResponseDto).toList();
            case FILTER_TYPES -> filterTypesService.findActive().stream().map(catalogMapper::toResponseDto).toList();
            case MILK_TYPES -> milkTypesService.findActive().stream().map(catalogMapper::toResponseDto).toList();
            case EMOTIONS -> emotionsService.findActive().stream().map(catalogMapper::toResponseDto).toList();
        };
        return ResponseEntity.ok().cacheControl(CACHE_CONTROL).body(items);
    }

    private static String allowedPaths() {
        return Arrays.stream(CatalogType.values()).map(CatalogType::getPath).collect(Collectors.joining(", "));
    }
}
