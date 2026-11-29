package com.example.backend.models;

import org.springframework.core.io.Resource;

public record FileDownload(Resource resource, StoredFile metadata) {
}
