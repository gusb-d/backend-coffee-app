package com.example.backend.mappers;

import com.example.backend.controllers.ApiPaths;
import com.example.backend.dtos.BrewingEquipmentRequestDto;
import com.example.backend.dtos.BrewingEquipmentResponseDto;
import com.example.backend.dtos.FileInfoDto;
import com.example.backend.models.BrewingEquipment;
import com.example.backend.models.EquipmentFileType;
import com.example.backend.models.StoredFile;
import org.springframework.stereotype.Component;

@Component
public class BrewingEquipmentMapper {

    public BrewingEquipmentResponseDto toResponseDto(BrewingEquipment equipment) {
        return new BrewingEquipmentResponseDto(
                equipment.getId().toString(),
                equipment.getName(),
                equipment.getBrand(),
                equipment.getModel(),
                equipment.getPrice(),
                equipment.getCurrency(),
                equipment.getStatus().name(),
                equipment.getPurchaseOrigin(),
                toFileInfo(equipment, EquipmentFileType.IMAGE),
                toFileInfo(equipment, EquipmentFileType.INVOICE),
                toFileInfo(equipment, EquipmentFileType.PURCHASE_PHOTO),
                equipment.getCreatedAt() == null ? null : equipment.getCreatedAt().toString(),
                equipment.getUpdatedAt() == null ? null : equipment.getUpdatedAt().toString());
    }

    /** Copies the editable fields of the request into the entity (create and full update). */
    public void updateEntity(BrewingEquipment equipment, BrewingEquipmentRequestDto request) {
        equipment.setName(request.name().trim());
        equipment.setBrand(trimToNull(request.brand()));
        equipment.setModel(trimToNull(request.model()));
        equipment.setPrice(request.price());
        equipment.setCurrency(request.currency() == null ? BrewingEquipment.DEFAULT_CURRENCY : request.currency());
        equipment.setStatus(request.status());
        equipment.setPurchaseOrigin(trimToNull(request.purchaseOrigin()));
    }

    private static FileInfoDto toFileInfo(BrewingEquipment equipment, EquipmentFileType fileType) {
        StoredFile file = equipment.getFile(fileType);
        if (file == null || file.getKey() == null) {
            return null;
        }
        String url = "%s/%s/files/%s".formatted(ApiPaths.EQUIPMENT, equipment.getId(), fileType.getPath());
        return new FileInfoDto(url, file.getContentType(), file.getFileName(), file.getSizeBytes());
    }

    private static String trimToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
