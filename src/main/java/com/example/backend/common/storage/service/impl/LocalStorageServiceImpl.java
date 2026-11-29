package com.example.backend.common.storage.service.impl;

import com.example.backend.common.exception.ResourceNotFoundException;
import com.example.backend.common.exception.ValidationException;
import com.example.backend.common.storage.config.StorageProperties;
import com.example.backend.common.storage.service.StorageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Saves files in a local directory (a Docker volume in containers). */
@Slf4j
@Service
public class LocalStorageServiceImpl implements StorageService {

    private final Path rootLocation;

    public LocalStorageServiceImpl(StorageProperties storageProperties) {
        this.rootLocation = Path.of(storageProperties.localPath()).toAbsolutePath().normalize();
        try {
            Files.createDirectories(rootLocation);
        } catch (IOException exception) {
            throw new UncheckedIOException("Could not create storage directory " + rootLocation, exception);
        }
        log.info("Local file storage at {}", rootLocation);
    }

    @Override
    public void store(String key, byte[] content) {
        Path target = resolve(key);
        try {
            Files.createDirectories(target.getParent());
            Files.write(target, content);
        } catch (IOException exception) {
            throw new UncheckedIOException("Could not store file " + key, exception);
        }
    }

    @Override
    public Resource load(String key) {
        Path file = resolve(key);
        if (!Files.isRegularFile(file) || !Files.isReadable(file)) {
            throw new ResourceNotFoundException("File not found");
        }
        return new FileSystemResource(file);
    }

    @Override
    public void delete(String key) {
        try {
            Files.deleteIfExists(resolve(key));
        } catch (IOException exception) {
            // A leftover file is not worth failing the request
            log.warn("Could not delete file {}: {}", key, exception.getMessage());
        }
    }

    /** Prevents path traversal: the resolved path must stay inside the storage root. */
    private Path resolve(String key) {
        Path resolved = rootLocation.resolve(key).normalize();
        if (!resolved.startsWith(rootLocation) || resolved.equals(rootLocation)) {
            throw new ValidationException("Invalid file key");
        }
        return resolved;
    }
}
