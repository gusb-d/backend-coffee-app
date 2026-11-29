package com.example.backend.common.storage.model;

import org.springframework.core.io.Resource;

public record FileDownload(Resource resource, StoredFile metadata) {
}
