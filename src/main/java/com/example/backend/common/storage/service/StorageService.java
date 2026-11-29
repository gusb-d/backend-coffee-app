package com.example.backend.common.storage.service;

import org.springframework.core.io.Resource;

/**
 * Stores binary files outside the database. The local implementation can be replaced
 * by an S3/MinIO one without touching the rest of the code.
 */
public interface StorageService {

    void store(String key, byte[] content);

    /** @throws com.example.backend.common.exception.ResourceNotFoundException when the file does not exist */
    Resource load(String key);

    void delete(String key);
}
