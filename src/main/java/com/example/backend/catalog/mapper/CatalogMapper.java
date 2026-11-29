package com.example.backend.catalog.mapper;

import com.example.backend.catalog.dto.BrewMethodResponseDto;
import com.example.backend.catalog.dto.CoffeeProcessResponseDto;
import com.example.backend.catalog.dto.EmotionResponseDto;
import com.example.backend.catalog.dto.FilterTypeResponseDto;
import com.example.backend.catalog.dto.GrindSizeResponseDto;
import com.example.backend.catalog.dto.MilkTypeResponseDto;
import com.example.backend.catalog.dto.RoastLevelResponseDto;
import com.example.backend.catalog.dto.UnitResponseDto;
import com.example.backend.catalog.model.BrewMethod;
import com.example.backend.catalog.model.CoffeeProcess;
import com.example.backend.catalog.model.Emotion;
import com.example.backend.catalog.model.FilterType;
import com.example.backend.catalog.model.GrindSize;
import com.example.backend.catalog.model.MilkType;
import com.example.backend.catalog.model.RoastLevel;
import com.example.backend.catalog.model.Unit;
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
