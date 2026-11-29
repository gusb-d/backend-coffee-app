package com.example.backend.services;

import com.example.backend.dtos.BrewMethodRequestDto;
import com.example.backend.files.FileUpload;
import com.example.backend.models.BrewMethod;
import com.example.backend.models.BrewMethodFileType;
import com.example.backend.models.BrewMethodStatus;
import com.example.backend.models.FileDownload;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface BrewMethodService {

    Page<BrewMethod> findAll(BrewMethodStatus status, String search, Pageable pageable);

    /** @throws com.example.backend.exceptions.ResourceNotFoundException when it does not exist */
    BrewMethod findById(UUID id);

    BrewMethod create(BrewMethodRequestDto request);

    BrewMethod update(UUID id, BrewMethodRequestDto request);

    void delete(UUID id);

    BrewMethod uploadFile(UUID id, BrewMethodFileType fileType, FileUpload upload);

    FileDownload downloadFile(UUID id, BrewMethodFileType fileType);

    BrewMethod deleteFile(UUID id, BrewMethodFileType fileType);
}
