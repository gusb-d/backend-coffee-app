package com.example.backend.services;

import com.example.backend.dtos.BrewingEquipmentRequestDto;
import com.example.backend.files.FileUpload;
import com.example.backend.models.BrewingEquipment;
import com.example.backend.models.EquipmentFileType;
import com.example.backend.models.EquipmentStatus;
import com.example.backend.models.FileDownload;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface BrewingEquipmentService {

    Page<BrewingEquipment> findAll(EquipmentStatus status, String search, Pageable pageable);

    /** @throws com.example.backend.exceptions.ResourceNotFoundException when it does not exist */
    BrewingEquipment findById(UUID id);

    BrewingEquipment create(BrewingEquipmentRequestDto request);

    BrewingEquipment update(UUID id, BrewingEquipmentRequestDto request);

    void delete(UUID id);

    BrewingEquipment uploadFile(UUID id, EquipmentFileType fileType, FileUpload upload);

    FileDownload downloadFile(UUID id, EquipmentFileType fileType);

    BrewingEquipment deleteFile(UUID id, EquipmentFileType fileType);
}
