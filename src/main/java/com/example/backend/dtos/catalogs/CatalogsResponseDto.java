package com.example.backend.dtos.catalogs;

import java.util.List;

/** Every active catalog in one response, so clients load them once. */
public record CatalogsResponseDto(
        List<BrewMethodResponseDto> brewMethods,
        List<GrindSizeResponseDto> grindSizes,
        List<UnitResponseDto> units,
        List<RoastLevelResponseDto> roastLevels,
        List<CoffeeProcessResponseDto> coffeeProcesses,
        List<FilterTypeResponseDto> filterTypes,
        List<MilkTypeResponseDto> milkTypes,
        List<EmotionResponseDto> emotions
) {
}
