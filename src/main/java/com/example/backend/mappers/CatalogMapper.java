package com.example.backend.mappers;

import com.example.backend.dtos.catalogs.BrewMethodResponseDto;
import com.example.backend.dtos.catalogs.CoffeeProcessResponseDto;
import com.example.backend.dtos.catalogs.EmotionResponseDto;
import com.example.backend.dtos.catalogs.FilterTypeResponseDto;
import com.example.backend.dtos.catalogs.GrindSizeResponseDto;
import com.example.backend.dtos.catalogs.MilkTypeResponseDto;
import com.example.backend.dtos.catalogs.RoastLevelResponseDto;
import com.example.backend.dtos.catalogs.UnitResponseDto;
import com.example.backend.models.catalogs.BrewMethod;
import com.example.backend.models.catalogs.CoffeeProcess;
import com.example.backend.models.catalogs.Emotion;
import com.example.backend.models.catalogs.FilterType;
import com.example.backend.models.catalogs.GrindSize;
import com.example.backend.models.catalogs.MilkType;
import com.example.backend.models.catalogs.RoastLevel;
import com.example.backend.models.catalogs.Unit;
import org.springframework.stereotype.Component;

@Component
public class CatalogMapper {

    public BrewMethodResponseDto toResponseDto(BrewMethod entity) {
        return new BrewMethodResponseDto(
                entity.getId(),
                entity.getCode(),
                entity.getName(),
                entity.getDescription(),
                entity.getSortOrder(),
                entity.isActive(),
                entity.getCategory().name());
    }

    public GrindSizeResponseDto toResponseDto(GrindSize entity) {
        return new GrindSizeResponseDto(
                entity.getId(),
                entity.getCode(),
                entity.getName(),
                entity.getDescription(),
                entity.getSortOrder(),
                entity.isActive(),
                entity.getTexture(),
                entity.getMinMicrons(),
                entity.getMaxMicrons());
    }

    public UnitResponseDto toResponseDto(Unit entity) {
        return new UnitResponseDto(
                entity.getId(),
                entity.getCode(),
                entity.getName(),
                entity.getDescription(),
                entity.getSortOrder(),
                entity.isActive(),
                entity.getSymbol(),
                entity.getUnitType().name(),
                entity.getFactorToBase());
    }

    public RoastLevelResponseDto toResponseDto(RoastLevel entity) {
        return new RoastLevelResponseDto(
                entity.getId(),
                entity.getCode(),
                entity.getName(),
                entity.getDescription(),
                entity.getSortOrder(),
                entity.isActive());
    }

    public CoffeeProcessResponseDto toResponseDto(CoffeeProcess entity) {
        return new CoffeeProcessResponseDto(
                entity.getId(),
                entity.getCode(),
                entity.getName(),
                entity.getDescription(),
                entity.getSortOrder(),
                entity.isActive());
    }

    public FilterTypeResponseDto toResponseDto(FilterType entity) {
        return new FilterTypeResponseDto(
                entity.getId(),
                entity.getCode(),
                entity.getName(),
                entity.getDescription(),
                entity.getSortOrder(),
                entity.isActive());
    }

    public MilkTypeResponseDto toResponseDto(MilkType entity) {
        return new MilkTypeResponseDto(
                entity.getId(),
                entity.getCode(),
                entity.getName(),
                entity.getDescription(),
                entity.getSortOrder(),
                entity.isActive(),
                entity.isPlantBased());
    }

    public EmotionResponseDto toResponseDto(Emotion entity) {
        return new EmotionResponseDto(
                entity.getId(),
                entity.getCode(),
                entity.getName(),
                entity.getDescription(),
                entity.getSortOrder(),
                entity.isActive(),
                entity.getAcronym(),
                entity.getEmoji(),
                entity.getIconKey(),
                entity.getColorHex(),
                entity.getValence().name());
    }
}
