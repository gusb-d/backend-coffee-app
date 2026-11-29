package com.example.backend.services.impl;

import com.example.backend.dtos.BrewMethodRequestDto;
import com.example.backend.exceptions.ResourceNotFoundException;
import com.example.backend.exceptions.ValidationException;
import com.example.backend.files.FileTypeDetector;
import com.example.backend.files.FileUpload;
import com.example.backend.files.TransactionCallbacks;
import com.example.backend.mappers.BrewMethodMapper;
import com.example.backend.models.BrewMethod;
import com.example.backend.models.BrewMethodFileType;
import com.example.backend.models.BrewMethodStatus;
import com.example.backend.models.FileDownload;
import com.example.backend.models.StoredFile;
import com.example.backend.repositories.BrewMethodRepository;
import com.example.backend.services.BrewMethodService;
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

import static com.example.backend.repositories.specifications.BrewMethodSpecifications.hasStatus;
import static com.example.backend.repositories.specifications.BrewMethodSpecifications.matchesSearch;

@Service
@RequiredArgsConstructor
public class BrewMethodServiceImpl implements BrewMethodService {

    private static final int MAX_FILE_NAME_LENGTH = 150;

    private final BrewMethodRepository brewMethodRepository;
    private final BrewMethodMapper brewMethodMapper;
    private final StorageService storageService;

    @Override
    @Transactional(readOnly = true)
    public Page<BrewMethod> findAll(BrewMethodStatus status, String search, Pageable pageable) {
        return brewMethodRepository.findAll(hasStatus(status).and(matchesSearch(search)), pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public BrewMethod findById(UUID id) {
        return brewMethodRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Brew method not found"));
    }

    @Override
    @Transactional
    public BrewMethod create(BrewMethodRequestDto request) {
        BrewMethod brewMethod = new BrewMethod();
        brewMethodMapper.updateEntity(brewMethod, request);
        return brewMethodRepository.save(brewMethod);
    }

    @Override
    @Transactional
    public BrewMethod update(UUID id, BrewMethodRequestDto request) {
        BrewMethod brewMethod = findById(id);
        brewMethodMapper.updateEntity(brewMethod, request);
        return brewMethod;
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        BrewMethod brewMethod = findById(id);
        brewMethodRepository.delete(brewMethod);

        // Files are removed only if the row was really deleted
        Arrays.stream(BrewMethodFileType.values())
                .map(brewMethod::getFile)
                .filter(Objects::nonNull)
                .map(StoredFile::getKey)
                .filter(Objects::nonNull)
                .forEach(key -> TransactionCallbacks.afterCommit(() -> storageService.delete(key)));
    }

    @Override
    @Transactional
    public BrewMethod uploadFile(UUID id, BrewMethodFileType fileType, FileUpload upload) {
        BrewMethod brewMethod = findById(id);
        String contentType = validateUpload(fileType, upload);

        String key = "brew-methods/%s/%s-%s.%s".formatted(
                id, fileType.getPath(), UUID.randomUUID(), FileTypeDetector.extensionOf(contentType));
        storageService.store(key, upload.content());
        TransactionCallbacks.afterRollback(() -> storageService.delete(key));

        StoredFile previousFile = brewMethod.getFile(fileType);
        brewMethod.setFile(fileType, new StoredFile(
                key, contentType, sanitizeFileName(upload.originalFileName(), fileType, contentType),
                (long) upload.content().length));

        if (previousFile != null && previousFile.getKey() != null) {
            TransactionCallbacks.afterCommit(() -> storageService.delete(previousFile.getKey()));
        }
        return brewMethod;
    }

    @Override
    @Transactional(readOnly = true)
    public FileDownload downloadFile(UUID id, BrewMethodFileType fileType) {
        StoredFile file = requireFile(findById(id), fileType);
        return new FileDownload(storageService.load(file.getKey()), file);
    }

    @Override
    @Transactional
    public BrewMethod deleteFile(UUID id, BrewMethodFileType fileType) {
        BrewMethod brewMethod = findById(id);
        StoredFile file = requireFile(brewMethod, fileType);
        brewMethod.setFile(fileType, null);
        TransactionCallbacks.afterCommit(() -> storageService.delete(file.getKey()));
        return brewMethod;
    }

    /** Returns the real content type detected from the file bytes. */
    private static String validateUpload(BrewMethodFileType fileType, FileUpload upload) {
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

    private static StoredFile requireFile(BrewMethod brewMethod, BrewMethodFileType fileType) {
        StoredFile file = brewMethod.getFile(fileType);
        if (file == null || file.getKey() == null) {
            throw new ResourceNotFoundException("Brew method has no " + fileType.getPath() + " file");
        }
        return file;
    }

    /** Keeps only the last path segment and safe characters of the client's file name. */
    private static String sanitizeFileName(String originalFileName, BrewMethodFileType fileType, String contentType) {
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
