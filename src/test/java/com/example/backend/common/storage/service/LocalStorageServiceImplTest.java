package com.example.backend.common.storage.service;

import com.example.backend.common.exception.ResourceNotFoundException;
import com.example.backend.common.exception.ValidationException;
import com.example.backend.common.storage.config.StorageProperties;
import com.example.backend.common.storage.service.impl.LocalStorageServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LocalStorageServiceImplTest {

    @TempDir
    Path tempDir;

    private StorageService storageService;

    @BeforeEach
    void setUp() {
        storageService = new LocalStorageServiceImpl(new StorageProperties(tempDir.toString()));
    }

    @Test
    void shouldStoreLoadAndDeleteFile() throws Exception {
        byte[] content = "hello".getBytes(StandardCharsets.UTF_8);

        storageService.store("uploads/123/image.png", content);
        assertThat(storageService.load("uploads/123/image.png").getContentAsByteArray()).isEqualTo(content);

        storageService.delete("uploads/123/image.png");
        assertThatThrownBy(() -> storageService.load("uploads/123/image.png"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void shouldRejectPathTraversal() {
        assertThatThrownBy(() -> storageService.store("../outside.txt", new byte[]{1}))
                .isInstanceOf(ValidationException.class);
    }
}
