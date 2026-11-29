package com.example.backend.mappers;

import com.example.backend.controllers.ApiPaths;
import com.example.backend.dtos.BrewMethodRequestDto;
import com.example.backend.dtos.BrewMethodResponseDto;
import com.example.backend.dtos.FileInfoDto;
import com.example.backend.models.BrewMethod;
import com.example.backend.models.BrewMethodFileType;
import com.example.backend.models.StoredFile;
import org.springframework.stereotype.Component;

@Component
public class BrewMethodMapper {

    public BrewMethodResponseDto toResponseDto(BrewMethod brewMethod) {
        return new BrewMethodResponseDto(
                brewMethod.getId().toString(),
                brewMethod.getName(),
                brewMethod.getBrand(),
                brewMethod.getModel(),
                brewMethod.getPrice(),
                brewMethod.getCurrency(),
                brewMethod.getStatus().name(),
                brewMethod.getPurchaseOrigin(),
                toFileInfo(brewMethod, BrewMethodFileType.IMAGE),
                toFileInfo(brewMethod, BrewMethodFileType.INVOICE),
                toFileInfo(brewMethod, BrewMethodFileType.PURCHASE_PHOTO),
                brewMethod.getCreatedAt() == null ? null : brewMethod.getCreatedAt().toString(),
                brewMethod.getUpdatedAt() == null ? null : brewMethod.getUpdatedAt().toString());
    }

    /** Copies the editable fields of the request into the entity (create and full update). */
    public void updateEntity(BrewMethod brewMethod, BrewMethodRequestDto request) {
        brewMethod.setName(request.name().trim());
        brewMethod.setBrand(trimToNull(request.brand()));
        brewMethod.setModel(trimToNull(request.model()));
        brewMethod.setPrice(request.price());
        brewMethod.setCurrency(request.currency() == null ? BrewMethod.DEFAULT_CURRENCY : request.currency());
        brewMethod.setStatus(request.status());
        brewMethod.setPurchaseOrigin(trimToNull(request.purchaseOrigin()));
    }

    private static FileInfoDto toFileInfo(BrewMethod brewMethod, BrewMethodFileType fileType) {
        StoredFile file = brewMethod.getFile(fileType);
        if (file == null || file.getKey() == null) {
            return null;
        }
        String url = "%s/%s/files/%s".formatted(ApiPaths.BREW_METHODS, brewMethod.getId(), fileType.getPath());
        return new FileInfoDto(url, file.getContentType(), file.getFileName(), file.getSizeBytes());
    }

    private static String trimToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
