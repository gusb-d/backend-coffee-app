package com.example.backend.services.impl;

import com.example.backend.dtos.BrewingEquipmentRequestDto;
import com.example.backend.exceptions.ResourceNotFoundException;
import com.example.backend.exceptions.ValidationException;
import com.example.backend.files.FileTypeDetector;
import com.example.backend.files.FileUpload;
import com.example.backend.files.TransactionCallbacks;
import com.example.backend.mappers.BrewingEquipmentMapper;
import com.example.backend.models.BrewingEquipment;
import com.example.backend.models.EquipmentFileType;
import com.example.backend.models.EquipmentStatus;
import com.example.backend.models.FileDownload;
import com.example.backend.models.StoredFile;
import com.example.backend.repositories.BrewingEquipmentRepository;
import com.example.backend.security.CurrentUserProvider;
import com.example.backend.services.BrewingEquipmentService;
import com.example.backend.services.StorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.example.backend.repositories.specifications.BrewingEquipmentSpecifications.belongsTo;
import static com.example.backend.repositories.specifications.BrewingEquipmentSpecifications.hasStatus;
import static com.example.backend.repositories.specifications.BrewingEquipmentSpecifications.matchesSearch;

@Service
@RequiredArgsConstructor
public class BrewingEquipmentServiceImpl implements BrewingEquipmentService {

    private static final int MAX_FILE_NAME_LENGTH = 150;

    private final BrewingEquipmentRepository brewingEquipmentRepository;
    private final BrewingEquipmentMapper brewingEquipmentMapper;
    private final StorageService storageService;
    private final CurrentUserProvider currentUserProvider;

    @Override
    @Transactional(readOnly = true)
    public Page<BrewingEquipment> findAll(EquipmentStatus status, String search, Pageable pageable) {
        UUID userId = currentUserProvider.getUserId();
        return brewingEquipmentRepository.findAll(
                belongsTo(userId).and(hasStatus(status)).and(matchesSearch(search)), pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public BrewingEquipment findById(UUID id) {
        return brewingEquipmentRepository.findByIdAndUserId(id, currentUserProvider.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Equipment not found"));
    }

    @Override
    @Transactional
    public BrewingEquipment create(BrewingEquipmentRequestDto request) {
        BrewingEquipment equipment = new BrewingEquipment();
        equipment.setUserId(currentUserProvider.getUserId());
        brewingEquipmentMapper.updateEntity(equipment, request);
        return brewingEquipmentRepository.save(equipment);
    }

    @Override
    @Transactional
    public BrewingEquipment update(UUID id, BrewingEquipmentRequestDto request) {
        BrewingEquipment equipment = findById(id);
        brewingEquipmentMapper.updateEntity(equipment, request);
        return equipment;
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        BrewingEquipment equipment = findById(id);
        brewingEquipmentRepository.delete(equipment);

        // Files are removed only if the row was really deleted
        Arrays.stream(EquipmentFileType.values())
                .map(equipment::getFile)
                .filter(Objects::nonNull)
                .map(StoredFile::getKey)
                .filter(Objects::nonNull)
                .forEach(key -> TransactionCallbacks.afterCommit(() -> storageService.delete(key)));
    }

    @Override
    @Transactional
    public BrewingEquipment uploadFile(UUID id, EquipmentFileType fileType, FileUpload upload) {
        BrewingEquipment equipment = findById(id);
        String contentType = validateUpload(fileType, upload);

        String key = "equipment/%s/%s-%s.%s".formatted(
                id, fileType.getPath(), UUID.randomUUID(), FileTypeDetector.extensionOf(contentType));
        storageService.store(key, upload.content());
        TransactionCallbacks.afterRollback(() -> storageService.delete(key));

        StoredFile previousFile = equipment.getFile(fileType);
        equipment.setFile(fileType, new StoredFile(
                key, contentType, sanitizeFileName(upload.originalFileName(), fileType, contentType),
                (long) upload.content().length));

        if (previousFile != null && previousFile.getKey() != null) {
            TransactionCallbacks.afterCommit(() -> storageService.delete(previousFile.getKey()));
        }
        return equipment;
    }

    @Override
    @Transactional(readOnly = true)
    public FileDownload downloadFile(UUID id, EquipmentFileType fileType) {
        StoredFile file = requireFile(findById(id), fileType);
        return new FileDownload(storageService.load(file.getKey()), file);
    }

    @Override
    @Transactional
    public BrewingEquipment deleteFile(UUID id, EquipmentFileType fileType) {
        BrewingEquipment equipment = findById(id);
        StoredFile file = requireFile(equipment, fileType);
        equipment.setFile(fileType, null);
        TransactionCallbacks.afterCommit(() -> storageService.delete(file.getKey()));
        return equipment;
    }

    /** Returns the real content type detected from the file bytes. */
    private static String validateUpload(EquipmentFileType fileType, FileUpload upload) {
        if (upload.isEmpty()) {
            throw new ValidationException("Validation failed", Map.of("file", "File is empty"));
        }
        return FileTypeDetector.detect(upload.content())
                .filter(fileType.getAllowedContentTypes()::contains)
                .orElseThrow(() -> new ValidationException("Validation failed", Map.of(
                        "file", "Unsupported file type. Allowed: " + fileType.getAllowedContentTypes().stream()
                                .sorted()
                                .collect(Collectors.joining(", ")))));
    }

    private static StoredFile requireFile(BrewingEquipment equipment, EquipmentFileType fileType) {
        StoredFile file = equipment.getFile(fileType);
        if (file == null || file.getKey() == null) {
            throw new ResourceNotFoundException("Equipment has no " + fileType.getPath() + " file");
        }
        return file;
    }

    /** Keeps only the last path segment and safe characters of the client's file name. */
    private static String sanitizeFileName(String originalFileName, EquipmentFileType fileType, String contentType) {
        String defaultName = fileType.getPath() + "." + FileTypeDetector.extensionOf(contentType);
        if (originalFileName == null || originalFileName.isBlank()) {
            return defaultName;
        }
        String baseName = originalFileName.replace('\\', '/');
        baseName = baseName.substring(baseName.lastIndexOf('/') + 1)
                .replaceAll("[^A-Za-z0-9._ -]", "_")
                .trim();
        if (baseName.isEmpty() || baseName.chars().allMatch(character -> character == '.')) {
            return defaultName;
        }
        return baseName.length() > MAX_FILE_NAME_LENGTH ? baseName.substring(0, MAX_FILE_NAME_LENGTH) : baseName;
    }
}
